// Gestes communs aux tests : se connecter, lire un email dans Mailpit, créer un étudiant neuf.
const { test, expect } = require('@playwright/test');

const MOT_DE_PASSE = 'demo-ifri-2027';
const MAILPIT = process.env.UV_MAILPIT || 'http://localhost:8025';
/** Un nom différent à chaque test : les tests tournent ensemble, sous deux navigateurs, sans se gêner. */
const unique = (base) => `${base}-${Date.now().toString(36)}${Math.floor(Math.random() * 1e6).toString(36)}`;

async function connecter(page, email, motDePasse = MOT_DE_PASSE) {
  await page.goto('/connexion');
  await page.getByLabel('Email').fill(email.includes('@') ? email : `${email}@exemple.bj`);
  await page.getByLabel('Mot de passe', { exact: true }).fill(motDePasse);
  await page.getByRole('main').getByRole('button', { name: 'Se connecter' }).click();
  await page.waitForURL((adresse) => !adresse.pathname.startsWith('/connexion'));
}

async function quitter(page) {
  await page.getByRole('button', { name: /Quitter/ }).click();
  await page.waitForURL('/');
}

/** Attend l'email dont le sujet contient ce texte, puis rend son contenu. */
async function email(request, destinataire, sujet) {
  let message;
  await expect.poll(async () => {
    const reponse = await request.get(`${MAILPIT}/api/v1/search`, { params: { query: `to:"${destinataire}"` } });
    message = (await reponse.json()).messages.find((m) => m.Subject.includes(sujet));
    return Boolean(message);
  }, { message: `email « ${sujet} » pour ${destinataire}`, timeout: 15_000 }).toBe(true);
  return (await (await request.get(`${MAILPIT}/api/v1/message/${message.ID}`)).json()).Text;
}

/** Le chemin du premier lien de l'email. L'adresse du serveur est retirée : le test garde la sienne. */
const lien = (texte) => { const u = new URL(texte.match(/https?:\/\/\S+/)[0]); return u.pathname + u.search; };

/** Ouvre le lien de confirmation, puis saisit le mot de passe choisi à l'inscription. */
async function activer(page, request, adresse, motDePasse = 'une phrase assez longue') {
  await page.goto(lien(await email(request, adresse, 'Confirmez votre compte')));
  await page.getByLabel('Mot de passe', { exact: true }).fill(motDePasse);
  await page.getByRole('button', { name: 'Activer mon compte' }).click();
}

/** Crée un étudiant par les écrans, confirme son email, et le laisse connecté. */
async function nouvelEtudiant(page, request, prenom = 'Zoé', motDePasse = 'une phrase assez longue') {
  const adresse = `${unique('zoe')}@exemple.bj`;
  await page.goto('/inscription');
  await page.getByLabel('Prénom').fill(prenom);
  await page.getByLabel('Nom', { exact: true }).fill('Ahouansou');
  await page.getByLabel('Email').fill(adresse);
  await page.getByLabel('Mot de passe', { exact: true }).fill(motDePasse);
  await page.getByRole('button', { name: 'Créer mon compte' }).click();
  await expect(page.getByRole('status')).toContainText('Ouvrez votre boîte email');
  await activer(page, request, adresse, motDePasse);
  await expect(page.getByRole('heading', { level: 1 })).toHaveText(`Bonjour ${prenom}`);
  return adresse;
}

/** Inscrit un enseignant par les écrans, confirme son email, et le laisse sur la page où il dépose ses diplômes. */
async function nouvelEnseignant(page, request) {
  const nom = unique('Tossou');
  const adresse = `${nom.toLowerCase()}@exemple.bj`;
  await page.goto('/inscription');
  await page.getByRole('radio', { name: /Enseignant/ }).check();
  await page.getByLabel('Prénom').fill('Clarisse');
  await page.getByLabel('Nom', { exact: true }).fill(nom);
  await page.getByLabel('Email').fill(adresse);
  await page.getByLabel('Mot de passe', { exact: true }).fill('une phrase assez longue');
  await page.getByRole('button', { name: 'Créer mon compte' }).click();
  await expect(page.getByRole('status')).toContainText('Il vous restera à déposer vos diplômes.');
  await activer(page, request, adresse);
  await expect(page).toHaveURL(/\/enseignant\/demande$/);
  await expect(page.getByText('Il reste une étape : déposez vos diplômes')).toBeVisible();
  return { nom, adresse };
}

/** Choisit ces fichiers sur la page de la demande, puis l'envoie. */
async function deposer(page, fichiers) {
  await page.getByLabel('Diplômes et certifications').setInputFiles(fichiers);
  await page.getByRole('button', { name: 'Envoyer ma demande' }).click();
}

/** Ouvre la fiche d'un cours depuis la recherche du catalogue. */
async function ouvrirCours(page, titre) {
  await page.goto(`/?q=${encodeURIComponent(titre)}`);
  await page.getByRole('region', { name: /trouvé/ }).getByRole('link', { name: titre, exact: true }).click();
  await expect(page.getByRole('heading', { level: 1 })).toHaveText(titre);
}

/** Un PDF minuscule mais valable. */
const pdf = (nom) => ({ name: nom, mimeType: 'application/pdf', buffer: Buffer.from('%PDF-1.4\n1 0 obj<<>>endobj\ntrailer<<>>\n%%EOF') });

module.exports = { test, expect, MOT_DE_PASSE, unique, connecter, quitter, email, lien, activer, nouvelEtudiant, nouvelEnseignant, deposer, ouvrirCours, pdf };
