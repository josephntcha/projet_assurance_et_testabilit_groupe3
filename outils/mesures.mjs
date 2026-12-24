// Mesure la qualité du code : ck pour les classes, JaCoCo pour la couverture et la complexité des méthodes.
// Usage : ./mvnw verify, puis node outils/mesures.mjs [fichier de sortie .md]
import { execFileSync } from 'node:child_process';
import { existsSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { homedir } from 'node:os';
import { join, resolve } from 'node:path';

const CK = join(homedir(), '.m2/repository/com/github/mauricioaniche/ck/0.7.0/ck-0.7.0-jar-with-dependencies.jar');
const JACOCO = 'target/site/jacoco/jacoco.xml';
// Seuils du cahier des charges, 5.2 : cible, puis limite au-delà de laquelle la classe doit être remaniée.
const SEUILS = { wmc: [10, 20], dit: [2, 4], noc: [3, 6], cbo: [5, 10], rfc: [20, 40], lcom: [0, 1] };

if (!existsSync(CK)) {
	const maven = process.platform === 'win32' ? 'mvnw.cmd' : './mvnw';
	execFileSync(maven, ['-q', 'dependency:get', '-Dartifact=com.github.mauricioaniche:ck:0.7.0:jar:jar-with-dependencies'],
		{ stdio: 'inherit', shell: process.platform === 'win32' });
}
const dossier = resolve('target/ck');
mkdirSync(dossier, { recursive: true });
execFileSync('java', ['-jar', CK, resolve('src/main/java'), 'false', '0', 'false', dossier + '/'], { stdio: ['ignore', 'ignore', 'ignore'] });

const [entete, ...lignes] = readFileSync(join(dossier, 'class.csv'), 'utf8').trim().split('\n').map((l) => l.split(','));
const classes = lignes.map((l) => Object.fromEntries(entete.map((nom, i) => [nom, l[i]]))).filter((c) => c.type === 'class');
const contenu = (c) => readFileSync(c.file, 'utf8');
const services = classes.filter((c) => contenu(c).includes('@ServiceMetier') && !c.class.endsWith('ServiceMetier'));
const nomCourt = (c) => c.class.split('.').pop();

const signe = (mesure, valeur) => valeur <= SEUILS[mesure][0] ? '' : valeur <= SEUILS[mesure][1] ? ' (moyen)' : ' (élevé)';
const case_ = (c, mesure) => c[mesure] + signe(mesure, Number(c[mesure]));

let sortie = '# Métriques du code\n\nÉcrites par `node outils/mesures.mjs`. Lecture et justifications : [mesures.md](mesures.md).\n\n## Services métier (ck 0.7.0)\n\n| Service | WMC | DIT | NOC | CBO | RFC | LCOM | LCOM* |\n|---|---|---|---|---|---|---|---|\n';
for (const c of services.sort((a, b) => nomCourt(a).localeCompare(nomCourt(b)))) {
	sortie += `| ${nomCourt(c)} | ${['wmc', 'dit', 'noc', 'cbo', 'rfc', 'lcom'].map((m) => case_(c, m)).join(' | ')} | ${Number(c['lcom*']).toFixed(2)} |\n`;
}
for (const m of Object.keys(SEUILS)) {
	const valeurs = services.map((c) => Number(c[m]));
	sortie += `\n- ${m.toUpperCase()} : maximum ${Math.max(...valeurs)}, ${valeurs.filter((v) => v <= SEUILS[m][0]).length} services sur ${valeurs.length} dans la cible,`
		+ ` ${valeurs.filter((v) => v > SEUILS[m][1]).length} à remanier`;
}

if (existsSync(JACOCO)) {
	const xml = readFileSync(JACOCO, 'utf8');
	const compteurs = {};
	const services_ = {};
	const complexes = [];
	const noms = new Set(services.map(nomCourt));
	for (const [, classe, corps] of xml.matchAll(/<class name="([^"]+)"[^>]*[^/]>(.*?)<\/class>/gs)) {
		const nom = classe.split('/').pop();
		for (const [, methode, interieur] of corps.matchAll(/<method name="([^"]+)"[^>]*[^/]>(.*?)<\/method>/gs)) {
			const [, rate, couvert] = interieur.match(/type="COMPLEXITY" missed="(\d+)" covered="(\d+)"/);
			complexes.push([Number(rate) + Number(couvert), nom + '.' + methode]);
		}
		const [, rate, couvert] = corps.replace(/<method.*<\/method>/s, '').match(/type="LINE" missed="(\d+)" covered="(\d+)"/) ?? [0, 0, 0];
		for (const cible of noms.has(nom) ? [compteurs, services_] : [compteurs]) {
			cible.rate = (cible.rate ?? 0) + Number(rate);
			cible.couvert = (cible.couvert ?? 0) + Number(couvert);
		}
	}
	const pourcent = (c) => (100 * c.couvert / (c.couvert + c.rate)).toFixed(1) + ' %';
	complexes.sort((a, b) => b[0] - a[0]);
	sortie += `\n\n## Couverture et complexité (JaCoCo)\n\n- Lignes couvertes, services métier : ${pourcent(services_)}\n- Lignes couvertes, tout le code : ${pourcent(compteurs)}\n`
		+ `- McCabe le plus élevé : ${complexes.slice(0, 3).map(([v, m]) => `${v} (${m})`).join(', ')}\n`
		+ `- Méthodes au-dessus de 10 : ${complexes.filter(([v]) => v > 10).length} sur ${complexes.length}\n`;
}
if (process.argv[2]) {
	writeFileSync(process.argv[2], sortie);
} else {
	console.log(sortie);
}
