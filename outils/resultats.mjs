// Écrit la table des résultats du plan qualité (6.2) à partir des rapports de tests.
// Usage : ./mvnw verify ; npx playwright test ; node outils/resultats.mjs
// Un cas manuel se remplit dans documentation/qualite/cas.json, champ « manuel ».
import { existsSync, readdirSync, readFileSync, statSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';

const QUALITE = 'documentation/qualite';
const PLAYWRIGHT = 'tests/resultats/playwright.json';
const cas = JSON.parse(readFileSync(join(QUALITE, 'cas.json'), 'utf8'));
const version = readFileSync('pom.xml', 'utf8').match(/<artifactId>uv<\/artifactId>\s*<version>([^<]+)/)?.[1] ?? '?';
const lisible = (texte) => texte.replace(/&quot;/g, '"').replace(/&apos;|&#39;/g, "'").replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&amp;/g, '&');

const essais = []; // { nom, reussi, date, preuve }
for (const dossier of ['target/surefire-reports', 'target/failsafe-reports']) {
	if (!existsSync(dossier)) continue;
	for (const fichier of readdirSync(dossier).filter((f) => /^TEST-.*\.xml$/.test(f))) {
		const xml = readFileSync(join(dossier, fichier), 'utf8');
		const date = statSync(join(dossier, fichier)).mtime;
		for (const [, attributs, suite] of xml.matchAll(/<testcase ([^>]*?)(\/>|>.*?<\/testcase>)/gs)) {
			essais.push({ nom: lisible(attributs.match(/(?:^| )name="([^"]*)"/)[1]), reussi: !/<(failure|error|skipped)/.test(suite), date,
				preuve: fichier.replace(/^TEST-.*\.(\w+)\.xml$/, '$1') });
		}
	}
}
const navigateurs = new Set();
if (existsSync(PLAYWRIGHT)) {
	const visiter = (suite) => {
		for (const spec of suite.specs ?? []) {
			for (const test of spec.tests) {
				navigateurs.add(test.projectName);
				essais.push({ nom: spec.title, reussi: test.status === 'expected', date: new Date(test.results.at(-1).startTime),
					preuve: `${spec.file.split('/').pop()} (${test.projectName})` });
			}
		}
		(suite.suites ?? []).forEach(visiter);
	};
	JSON.parse(readFileSync(PLAYWRIGHT, 'utf8')).suites.forEach(visiter);
}

const du = (e) => (e.nom.split(' : ')[0].match(/(CT|EF|RG|ENF|EQ)-\d+/g) ?? []);
const jour = (date) => date.toLocaleDateString('fr-FR');
const lignes = cas.map((c) => {
	const siens = essais.filter((e) => du(e).includes(c.cas));
	if (siens.length === 0) {
		return { ...c, date: '', resultat: 'Aucun test lancé', verdict: 'Non exécuté', preuve: '', ...c.manuel };
	}
	const rates = siens.filter((e) => !e.reussi);
	return { ...c, date: jour(siens.at(-1).date), resultat: [...new Set((rates.length ? rates : siens).map((e) => e.nom.replace(/^[^:]* : /, '')))].join(' ; '),
		verdict: rates.length ? 'Échoué' : 'Réussi', preuve: [...new Set(siens.map((e) => e.preuve))].join(', ') };
});

const VERDICTS = ['Réussi', 'Échoué', 'Bloqué', 'Non exécuté'];
const compte = (liste, verdict) => liste.filter((l) => l.verdict === verdict).length;
let sortie = `# Table des résultats\n\nGénérée par \`node outils/resultats.mjs\`, version ${version}. ${essais.length} essais automatisés lancés, ${essais.filter((e) => !e.reussi).length} en échec.`
	+ ` Navigateurs : ${[...navigateurs].join(', ') || 'aucun'}.\n\n## Bilan par priorité\n\n| Priorité | Cas | ${VERDICTS.join(' | ')} |\n|---|---|---|---|---|---|\n`;
for (const p of [1, 2, 3]) {
	const liste = lignes.filter((l) => l.priorite === p);
	sortie += `| ${p} | ${liste.length} | ${VERDICTS.map((v) => compte(liste, v)).join(' | ')} |\n`;
}
sortie += `| **Total** | **${lignes.length}** | ${VERDICTS.map((v) => `**${compte(lignes, v)}**`).join(' | ')} |\n`;

// EQ-01 : une exigence est couverte si un cas réussi, ou un test qui porte son numéro, la vérifie.
const plage = (prefixe, n) => Array.from({ length: n }, (_, i) => `${prefixe}-${String(i + 1).padStart(2, '0')}`);
const exigences = [...plage('EF', 23), ...plage('RG', 39)];
const couvertes = new Set([...lignes.filter((l) => l.verdict === 'Réussi').flatMap((l) => l.exigences), ...essais.filter((e) => e.reussi).flatMap(du)]);
const oubliees = exigences.filter((e) => !couvertes.has(e));
sortie += `\n## Exigences couvertes (EQ-01)\n\n${exigences.length - oubliees.length} exigences EF et RG sur ${exigences.length} ont au moins un test réussi.`
	+ `${oubliees.length ? ` Sans test réussi : ${oubliees.join(', ')}.` : ''}\n`;
// Règles ajoutées pendant la réalisation, absentes du cahier : le groupe doit encore les valider.
const ajoutees = ['RG-40', 'RG-41', 'RG-42'];
sortie += `\nCe total ne contient pas les règles ajoutées ${ajoutees.join(', ')}, à valider par le groupe. ${ajoutees.filter((e) => couvertes.has(e)).length} sur ${ajoutees.length} ont au moins un test réussi.\n`;
const propre = (t) => t.replace(/\|/g, '\\|').replace(/</g, '&lt;');
sortie += '\n## Les 89 cas\n\n| Cas | P. | Exigence | Niv. | Date | Résultat obtenu | Verdict | Preuve |\n|---|---|---|---|---|---|---|---|\n'
	+ lignes.map((l) => `| ${l.cas} | ${l.priorite} | ${l.exigences.join(', ')} | ${l.niveau} | ${l.date} | ${propre(l.resultat)} | ${l.verdict} | ${l.preuve} |`).join('\n') + '\n';
writeFileSync(join(QUALITE, 'table-des-resultats.md'), sortie);
console.log(sortie.split('\n## Les 89 cas')[0]);
