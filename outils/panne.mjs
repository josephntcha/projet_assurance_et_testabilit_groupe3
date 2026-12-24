// EQ-07 : 20 réservations, arrêt brutal des conteneurs, relance, puis comptage.
// Usage, sur une pile à part, car charge.sql vide la base :
//   UV_PORT=8090 UV_PORT_EMAIL=8035 docker compose -p uv-charge up -d --build --wait
//   docker compose -p uv-charge exec -T base psql -q -U uv -d uv < tests/charge.sql
//   UV_PORT=8090 UV_PORT_EMAIL=8035 node outils/panne.mjs uv-charge
import { execFileSync } from 'node:child_process';

const ESSAIS = 20;
const projet = process.argv[2];
if (!projet) throw new Error('Donnez le nom de la pile, par exemple : node outils/panne.mjs uv-charge');
const base = `http://localhost:${process.env.UV_PORT ?? 8080}`;
const compose = (...suite) => execFileSync('docker', ['compose', '-p', projet, ...suite], { encoding: 'utf8', stdio: ['ignore', 'pipe', 'ignore'] });
const sql = (requete) => compose('exec', '-T', 'base', 'psql', '-U', 'uv', '-d', 'uv', '-Atc', requete).trim();

/** Un navigateur réduit au strict nécessaire : il garde le cookie de session et suit les redirections. */
function navigateur() {
	let cookie = '';
	return async function aller(chemin, champs) {
		const reponse = await fetch(new URL(chemin, base), { redirect: 'manual', headers: { cookie },
			...(champs && { method: 'POST', body: new URLSearchParams(champs) }) });
		cookie = reponse.headers.getSetCookie().map((c) => c.split(';')[0]).at(-1) ?? cookie;
		const suite = reponse.headers.get('location');
		return suite ? aller(suite) : reponse.text();
	};
}
const jeton = (page) => page.match(/name="_csrf"[^>]*value="([^"]+)"/)[1];

/** Réserve par les pages, comme un étudiant, et rend le numéro de la réservation. */
async function reserver(etudiant) {
	const aller = navigateur();
	await aller('/connexion', { email: `etudiant${etudiant}@charge.bj`, motDePasse: 'demo-ifri-2027', _csrf: jeton(await aller('/connexion')) });
	const dejaPris = Number(sql('SELECT max(id) FROM reservation'));
	for (const [, cours] of (await aller('/parcours')).matchAll(/href="\/cours\/(\d+)"/g)) {
		const page = await aller(`/cours/${cours}/creneaux`);
		const libre = [...page.matchAll(/<button[^>]*class="[^"]*creneau[^>]*>/g)].map(([b]) => b).find((b) => !/\bdisabled\b/.test(b));
		if (!libre) continue;
		const suite = await aller('/reservations', { _csrf: jeton(page), cours, plage: libre.match(/data-plage="([^"]+)"/)[1], debut: libre.match(/data-debut="([^"]+)"/)[1] });
		if (suite.includes('Séance réservée')) return Number(sql(`SELECT max(id) FROM reservation WHERE id > ${dejaPris}`));
	}
	return null;
}

const numeros = [];
for (let etudiant = 1; numeros.length < ESSAIS && etudiant <= 200; etudiant++) {
	const numero = await reserver(etudiant);
	if (numero) numeros.push(numero);
}
if (numeros.length < ESSAIS) throw new Error(`Seulement ${numeros.length} réservations créées`);
console.log(`${ESSAIS} réservations créées : ${numeros.join(', ')}`);
compose('kill');
const arret = Date.now();
compose('up', '-d', '--wait');
const retrouvees = Number(sql(`SELECT count(*) FROM reservation WHERE annulee_le IS NULL AND id IN (${numeros.join(',')})`));
console.log(`Arrêt brutal, relance en ${Math.round((Date.now() - arret) / 1000)} s : ${retrouvees} réservations retrouvées, ${ESSAIS - retrouvees} perdue(s)`);
process.exitCode = retrouvees === ESSAIS ? 0 : 1;
