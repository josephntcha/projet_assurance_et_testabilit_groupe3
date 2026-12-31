const { writeFileSync } = require('node:fs');
const { AxeBuilder } = require('@axe-core/playwright');
const { test, expect, unique, connecter, nouvelEtudiant, ouvrirCours, pdf } = require('./outils');

const LARGEURS = [390, 768, 1280];
/** Les 20 écrans des maquettes, plus la liste des cours, avec la personne qui les voit. */
const ECRANS = {
  visiteur: ['/', '/?q=stat', '/cursus/1', '/cours/3', '/connexion?erreur', '/connexion?indisponible', '/inscription', '/inscription?role=ENSEIGNANT', '/mot-de-passe/oubli', '/mot-de-passe/nouveau?jeton=x'],
  awa: ['/accueil', '/parcours?q=projet', '/orientation/1', '/cours/3/examen', '/tentatives/1', '/cours/3/creneaux', '/seances', '/cursus/1', '/cours/3'],
  koffi: ['/seances', '/enseignant/cours', '/enseignant/cours/3', '/enseignant/cours/3/questions', '/enseignant/cours/4/questions?orientation=true', '/disponibilites'],
  boniface: ['/enseignant/demande'],
  admin: ['/admin/demandes', '/admin/catalogue?cursus=1'],
};
/** Mots anglais courants d'une interface : aucun ne doit paraître à l'écran. */
const ANGLAIS = /\b(submit|cancel|save|delete|login|logout|password|search|error|welcome|next|previous|loading|required)\b/i;

for (const [personne, adresses] of Object.entries(ECRANS)) {
  test(`CT-85, CT-86 : écrans de ${personne} sans défilement horizontal, en français, sans erreur axe`, async ({ page }) => {
    test.setTimeout(120_000);
    if (personne !== 'visiteur') await connecter(page, personne);
    for (const adresse of adresses) {
      await page.goto(adresse);
      await expect(page.locator('h1'), `un seul titre principal sur ${adresse}`).toHaveCount(1);
      expect(await page.locator('html').getAttribute('lang')).toBe('fr');
      expect(await page.locator('body').innerText(), adresse).not.toMatch(ANGLAIS);
      for (const largeur of LARGEURS) {
        await page.setViewportSize({ width: largeur, height: 900 });
        const deborde = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);
        expect(deborde, `${adresse} à ${largeur} px`).toBeLessThanOrEqual(0);
        if (largeur !== 768) {
          const { violations } = await new AxeBuilder({ page }).withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa', 'wcag22aa']).analyze();
          expect(violations.map((v) => `${v.id} : ${v.nodes.map((n) => n.target).join(', ')}`), `${adresse} à ${largeur} px`).toEqual([]);
        }
      }
    }
  });
}

/** Ouvre une page dans une session à part et vérifie son texte. */
async function lit(browser, personne, adresse, textes, avant) {
  const page = await (await browser.newContext()).newPage();
  if (personne) await connecter(page, personne);
  if (avant) await avant(page);
  await page.goto(adresse);
  for (const texte of textes) await expect(page.getByRole('main'), `${personne} ${adresse}`).toContainText(texte);
  await page.context().close();
}

test('CT-87 : chaque refus d’accès donne sa cause et l’action possible', async ({ browser }) => {
  test.setTimeout(90_000);
  await lit(browser, null, '/mot-de-passe/nouveau?jeton=x', ['Ce lien ne fonctionne plus. Demandez-en un nouveau.', 'Demander un nouveau lien']);
  await lit(browser, 'didier', '/cours/1/examen', ['Vous avez utilisé vos 3 tentatives', /L’examen rouvre le (1er|\d+) \S+ à \d+ h \d\d/]);
  await lit(browser, 'clarisse', '/enseignant/cours', ['Votre demande est à l’étude.', 'Vous pourrez publier dès qu’elle sera acceptée.']);
  await lit(browser, 'mariam', '/seances', ['Vous n’avez pas de séance prévue. Ouvrez un cours pour réserver avec son enseignant.']);
  await lit(browser, 'mariam', '/parcours', ['Votre parcours est vide. Ajoutez un cours du catalogue, ou passez un QCM d’orientation.']);
  await lit(browser, 'mariam', '/cours/3', ['Inscrivez-vous à ce cours pour ouvrir ses ressources.', 'Prérequis manquant : Statistiques 1', 'Vous pouvez quand même ajouter ce cours.']);
  await lit(browser, 'awa', '/cours/3/examen', ['Si vous quittez l’examen sans le terminer, cette tentative vaut 0 point.']);
  await lit(browser, 'mariam', '/ressources/1', ['Inscrivez-vous à ce cours pour ouvrir ses ressources.']);
});

test('CT-87 : une plage qui en chevauche une autre est refusée, et la saisie reste', async ({ page }) => {
  await connecter(page, 'koffi');
  await page.goto('/disponibilites');
  await page.getByLabel('Jour', { exact: true }).selectOption('WEDNESDAY');
  await page.getByLabel('De', { exact: true }).fill('09:00');
  await page.getByLabel('À', { exact: true }).fill('11:00');
  await expect(page.getByText('4 créneaux seront créés chaque semaine')).toBeVisible();
  await page.getByRole('button', { name: 'Publier la plage' }).click();
  await expect(page.getByRole('alert')).toContainText('Cette plage en chevauche une autre.');
  await expect(page.getByRole('alert')).toContainText('Vous êtes déjà disponible le mercredi de 8 h 00 à 10 h 00.');
  await expect(page.getByLabel('De', { exact: true })).toHaveValue('09:00');
});

test('CT-87 : un score trop bas bloque la réservation avec la date du retour à 50', async ({ page }) => {
  await connecter(page, 'sena');
  await page.goto('/cours/1/creneaux');
  await page.locator('.creneau:enabled').first().click();
  await page.getByRole('button', { name: 'Confirmer la réservation' }).click();
  await expect(page.getByRole('alert')).toContainText('Votre score est de 2 points. Il faut au moins 12 points pour réserver.');
  await expect(page.getByRole('alert')).toContainText(/Il revient à 50 le (1er|\d+) \S+/);
});

test('CT-87 : créneau déjà pris, seconde séance, salle fermée et cours retiré', async ({ page, browser, request }) => {
  test.setTimeout(90_000);
  const autre = await (await browser.newContext()).newPage();
  for (const [p, prenom] of [[page, 'Awa'], [autre, 'Didier']]) {
    await nouvelEtudiant(p, request, prenom);
    await ouvrirCours(p, 'Python');
    await p.getByRole('button', { name: 'Ajouter à mon parcours' }).click();
    await ouvrirCours(p, 'Python');
    await p.getByRole('link', { name: 'Réserver une séance' }).click();
    for (let i = 0; i < 3; i++) await p.getByRole('link', { name: 'Semaine suivante' }).click();
  }
  // Les deux pages montrent le même créneau libre ; la seconde confirme trop tard
  const nom = await page.locator('.creneau:enabled').nth(Math.floor(Math.random() * 8)).getAttribute('aria-label');
  for (const p of [page, autre]) await p.getByRole('button', { name: nom, exact: true }).click();
  await page.getByRole('button', { name: 'Confirmer la réservation' }).click();
  await expect(page.getByRole('heading', { name: 'Séance réservée' })).toBeVisible();
  await autre.getByRole('button', { name: 'Confirmer la réservation' }).click();
  await expect(autre.getByRole('alert')).toContainText('Ce créneau vient d’être réservé. Choisissez-en un autre.');

  await page.getByRole('link', { name: 'Revenir aux créneaux' }).click();
  await page.locator('.creneau:enabled').first().click();
  await page.getByRole('button', { name: 'Confirmer la réservation' }).click();
  await expect(page.getByRole('alert')).toContainText('Vous avez déjà une séance à venir pour ce cours.');

  await page.goto('/seances');
  const annulation = await page.getByRole('link', { name: /Annuler la séance/ }).getAttribute('href');
  await page.goto(`/seances/${annulation.match(/\d+/)[0]}/salle`);
  await expect(page.getByText(/La salle ouvre à \d+ h \d\d\./)).toBeVisible();
  await expect(page.getByRole('button', { name: /Ouvre à/ })).toBeDisabled();

  await page.goto('/parcours');
  await page.getByRole('button', { name: 'Retirer Python' }).click();
  await expect(page.getByRole('status')).toContainText('reste prévue. Vous pouvez l’annuler dans Tutorat.');
  await page.goto(annulation);
  await page.getByRole('button', { name: 'Annuler la séance' }).click();
  await expect(page.getByRole('status')).toContainText('Séance annulée');
});

test('CT-87 : la visio qui ne répond pas laisse la réservation intacte', async ({ page }) => {
  await connecter(page, 'boris');
  await page.route('**/js/video-simulee.js', (route) => route.abort());
  await page.goto('/seances');
  await page.getByRole('link', { name: /Rejoindre la séance/ }).first().click();
  await page.getByRole('button', { name: 'Entrer dans la salle' }).click();
  await expect(page.getByRole('alert')).toContainText('La visio ne répond pas.');
  await expect(page.getByRole('alert')).toContainText('Votre réservation est conservée. Réessayez dans une minute.');
});

/** Les pages ne montrent pas toutes un créneau pris : celle-ci en a toujours un. */
test('CT-86 : une semaine avec un créneau pris est sans erreur axe', async ({ page, request }, essai) => {
  await nouvelEtudiant(page, request, 'Awa');
  await ouvrirCours(page, 'Python');
  await page.getByRole('button', { name: 'Ajouter à mon parcours' }).click();
  await ouvrirCours(page, 'Python');
  await page.getByRole('link', { name: 'Réserver une séance' }).click();
  // Une semaine par navigateur : ils ne se prennent pas le même créneau
  for (let i = 0; i < (essai.project.name === 'chrome' ? 5 : 6); i++) await page.getByRole('link', { name: 'Semaine suivante' }).click();
  const semaine = page.url();
  await page.locator('.creneau:enabled').first().click();
  const choisi = await page.locator('[aria-pressed=true]').getAttribute('data-debut');
  await page.getByRole('button', { name: 'Confirmer la réservation' }).click();
  await expect(page.getByRole('heading', { name: 'Séance réservée' })).toBeVisible();
  await page.goto(semaine);
  await expect(page.locator(`.creneau[data-debut="${choisi}"]`)).toBeDisabled();
  const { violations } = await new AxeBuilder({ page }).withTags(['wcag2a', 'wcag21a', 'wcag2aa', 'wcag21aa', 'wcag22aa']).analyze();
  expect(violations.map((v) => `${v.id} : ${v.nodes.map((n) => n.target).join(', ')}`)).toEqual([]);
});

const LOURD = { ...pdf('master.pdf'), buffer: Buffer.concat([pdf('x').buffer, Buffer.alloc(11 * 1024 * 1024)]) };

async function demandeEnseignant(page, fichier) {
  await page.goto('/inscription?role=ENSEIGNANT');
  await page.getByLabel('Prénom').fill('Paul');
  await page.getByLabel('Nom', { exact: true }).fill('Aho');
  await page.getByLabel('Email').fill(`${unique('paul')}@exemple.bj`);
  await page.getByLabel('Mot de passe', { exact: true }).fill('une phrase assez longue');
  await page.getByLabel('Diplômes et certifications').setInputFiles(fichier);
  await page.getByRole('button', { name: 'Envoyer ma demande' }).click();
}

test('CT-87 : un PDF de plus de 10 Mo est refusé avant l’envoi, et la saisie reste', async ({ page }) => {
  await demandeEnseignant(page, LOURD);
  expect(await page.getByLabel('Diplômes et certifications').evaluate((champ) => champ.validationMessage)).toContain('10 Mo au maximum');
  await expect(page.getByLabel('Prénom')).toHaveValue('Paul');
  await page.getByLabel('Diplômes et certifications').setInputFiles(pdf('master.pdf'));
  await page.getByRole('button', { name: 'Envoyer ma demande' }).click();
  await expect(page.getByRole('status')).toContainText('Ouvrez votre boîte email');
});

test('CT-87 : sans JavaScript, le serveur dit aussi que le fichier est trop lourd', async ({ browser }) => {
  const page = await (await browser.newContext({ javaScriptEnabled: false })).newPage();
  await demandeEnseignant(page, LOURD);
  await expect(page.getByRole('alert')).toContainText('Cet envoi est trop lourd.');
  await expect(page.getByRole('alert')).toContainText('10 Mo au maximum chacun, et 40 Mo au maximum ensemble');
  await page.context().close();
});

/** Écrit un PDF de cette taille dans le dossier de l'essai, et rend son chemin. */
function gros(essai, nom, mo) {
  const chemin = essai.outputPath(nom);
  writeFileSync(chemin, Buffer.concat([Buffer.from('%PDF-1.4\n'), Buffer.alloc(mo * 1024 * 1024, 32)]));
  return chemin;
}

test('CT-87 : un PDF trop lourd ne bloque plus l’inscription après un retour à « Étudiant »', async ({ page }) => {
  await demandeEnseignant(page, LOURD);
  await page.getByRole('radio', { name: /Étudiant/ }).check();
  await page.getByRole('button', { name: 'Créer mon compte' }).click();
  await expect(page.getByRole('status')).toContainText('Ouvrez votre boîte email');
});

test('CT-87 : un PDF trop lourd dans une section repliée la rouvre pour montrer le message', async ({ page }) => {
  await connecter(page, 'koffi');
  await page.goto('/enseignant/cours/3');
  await page.getByText('Ajouter un PDF').click();
  await page.getByLabel('Fichier PDF').setInputFiles(LOURD);
  await page.getByText('Ajouter un PDF').click();
  await expect(page.getByLabel('Fichier PDF')).toBeHidden();
  await page.getByRole('button', { name: 'Enregistrer', exact: true }).click();
  await expect(page.getByLabel('Fichier PDF')).toBeVisible();
  await expect(page.getByLabel('Fichier PDF')).toBeFocused();
});

test('CT-87 : plus de 40 Mo ensemble est refusé avant l’envoi', async ({ page }, essai) => {
  await demandeEnseignant(page, ['a', 'b', 'c', 'd', 'e'].map((nom) => gros(essai, `${nom}.pdf`, 9)));
  expect(await page.getByLabel('Diplômes et certifications').evaluate((champ) => champ.validationMessage)).toContain('40 Mo au maximum');
  await expect(page.getByLabel('Prénom')).toHaveValue('Paul');
  await page.getByLabel('Diplômes et certifications').setInputFiles(['a', 'b', 'c', 'd'].map((nom) => gros(essai, `${nom}.pdf`, 9)));
  await page.getByRole('button', { name: 'Envoyer ma demande' }).click();
  await expect(page.getByRole('status')).toContainText('Ouvrez votre boîte email');
});

test('CT-87 : sans JavaScript, un envoi de 45 Mo reçoit une page claire et pas une coupure', async ({ browser }, essai) => {
  const page = await (await browser.newContext({ javaScriptEnabled: false })).newPage();
  await demandeEnseignant(page, ['a', 'b', 'c', 'd', 'e'].map((nom) => gros(essai, `${nom}.pdf`, 9)));
  await expect(page.getByRole('alert')).toContainText('Cet envoi est trop lourd.', { timeout: 20_000 });
  await page.context().close();
});

test('CT-86 : revenir à une question déjà répondue place le focus sur la réponse cochée', async ({ page }) => {
  await connecter(page, 'mariam');
  await page.goto('/orientation/1');
  const choix = page.locator('fieldset.question:visible input');
  await choix.nth(1).check();
  await page.getByRole('button', { name: 'Question suivante' }).click();
  await page.getByRole('button', { name: 'Question précédente' }).click();
  await expect(choix.nth(1)).toBeFocused();
});

test('CT-47 : un créneau cliqué avant l’arrivée du script est quand même choisi', async ({ page }) => {
  await connecter(page, 'sena');
  let laisser;
  const attente = new Promise((resolve) => { laisser = resolve; });
  await page.route('**/js/uv.js*', async (route) => { await attente; await route.continue(); });
  await page.goto('/cours/1/creneaux', { waitUntil: 'commit' });
  await page.locator('.creneau:enabled').first().click();
  laisser();
  await expect(page.getByRole('button', { name: 'Confirmer la réservation' })).toBeEnabled();
  await expect(page.locator('.creneau').and(page.locator('[aria-pressed=true]'))).toHaveCount(1);
});

test('EF-14 : dix réponses au maximum, puis le bouton d’ajout disparaît', async ({ page }) => {
  await connecter(page, 'koffi');
  await page.goto('/enseignant/cours/3/questions');
  const ajouter = page.getByRole('button', { name: 'Ajouter une réponse' });
  for (let i = 3; i < 10; i++) await ajouter.click();
  await expect(page.getByRole('textbox', { name: 'Réponse 10' })).toBeVisible();
  await expect(ajouter).toBeHidden();
});
