// Charge du plan qualité (EQ-11) : 50 utilisateurs, 1 minute de montée puis 5 minutes.
//   docker compose exec -T base psql -U uv -d uv < tests/charge.sql
//   npm run charge                    (k6 dans Docker, ou : k6 run tests/charge.js)
// Pour un essai rapide : k6 run -e DUREE=30s -e MONTEE=10s tests/charge.js
import http from 'k6/http';
import { check, group, sleep } from 'k6';
import { Counter } from 'k6/metrics';

const BASE = __ENV.UV_ADRESSE || 'http://localhost:8080';
const reservees = new Counter('seances_reservees');
const refusees = new Counter('reservations_refusees');

export const options = {
  noCookiesReset: true, // sinon k6 oublie la session après chaque tour, et ne mesure que la page de connexion
  scenarios: {
    charge: {
      executor: 'ramping-vus', startVUs: 0, gracefulRampDown: '10s',
      stages: [{ duration: __ENV.MONTEE || '1m', target: 50 }, { duration: __ENV.DUREE || '5m', target: 50 }],
    },
  },
  thresholds: {
    http_req_duration: ['p(95)<2000'],
    'http_req_duration{page:catalogue}': ['p(95)<2000'],
    'http_req_duration{page:accueil}': ['p(95)<2000'],
    'http_req_duration{page:creneaux}': ['p(95)<2000'],
    'http_req_duration{page:reservation}': ['p(95)<2000'],
    'http_req_duration{page:examen}': ['p(95)<2000'],
    http_req_failed: ['rate<0.01'],
    checks: ['rate>0.99'],
  },
  summaryTrendStats: ['avg', 'med', 'p(90)', 'p(95)', 'max'],
};

const hasard = (n) => Math.floor(Math.random() * n);
const au = (liste) => liste[hasard(liste.length)];
const jeton = (page) => page.html().find('input[name=_csrf]').first().attr('value');
const lire = (chemin, page) => {
  const reponse = http.get(BASE + chemin, { tags: { page, name: page } });
  check(reponse, {
    'page rendue': (r) => r.status === 200 && r.body.includes('</html>'),
    'session gardée': (r) => page === 'connexion' || !r.url.endsWith('/connexion'),
  });
  return reponse;
};
const envoyer = (chemin, champs, page) => http.post(BASE + chemin, champs, { tags: { page, name: page } });

let connecte = false;
let cours = [];

function connexion() {
  const page = lire('/connexion', 'connexion');
  const suite = envoyer('/connexion', { email: `etudiant${__VU}@charge.bj`, motDePasse: 'demo-ifri-2027', _csrf: jeton(page) }, 'connexion');
  connecte = check(suite, { 'connexion réussie': (r) => r.url.endsWith('/accueil') });
  cours = lire('/parcours', 'accueil').html().find('a[href^="/cours/"]').toArray().map((a) => a.attr('href'));
}

function reserver() {
  const page = lire(`${au(cours)}/creneaux`, 'creneaux');
  const libres = page.html().find('.creneau').not('[disabled]').toArray();
  if (libres.length === 0) return;
  const choisi = au(libres);
  const suite = envoyer('/reservations', {
    _csrf: jeton(page), cours: page.html().find('input[name=cours]').attr('value'),
    plage: choisi.attr('data-plage'), debut: choisi.attr('data-debut'),
  }, 'reservation');
  check(suite, { 'réservation traitée': (r) => r.status === 200 });
  (suite.body.includes('Séance réservée') ? reservees : refusees).add(1);
}

function examen() {
  const page = lire(`${au(cours)}/examen`, 'examen');
  if (!page.body.includes('Commencer l’examen')) return;
  const epreuve = envoyer(page.url.replace(BASE, ''), { _csrf: jeton(page) }, 'examen');
  const reponses = { _csrf: jeton(epreuve) };
  epreuve.html().find('input[type=radio]').toArray().forEach((r) => { if (Math.random() < 0.4) reponses[r.attr('name')] = r.attr('value'); });
  check(envoyer(epreuve.url.replace(BASE, ''), reponses, 'examen'), { 'note affichée': (r) => r.body.includes(' points sur 10') });
}

export default function () {
  if (!connecte) connexion();
  const tirage = Math.random();
  if (tirage < 0.5) group('catalogue', () => lire(au(['/', `/?domaine=${1 + hasard(5)}`, '/?q=cours%200', `/cursus/${1 + hasard(20)}`, `/cours/${1 + hasard(100)}`]), 'catalogue'));
  else if (tirage < 0.7) group('accueil', () => lire('/accueil', 'accueil'));
  else if (tirage < 0.85) group('créneaux', () => lire(`${au(cours)}/creneaux`, 'creneaux'));
  else if (tirage < 0.95) group('réservation', reserver);
  else group('examen', examen);
  sleep(0.5 + Math.random());
}
