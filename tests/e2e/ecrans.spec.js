const { AxeBuilder } = require('@axe-core/playwright');
const { test, expect, connecter, nouvelEtudiant, ouvrirCours } = require('./outils');

const LARGEURS = [390, 768, 1280];
/** Les 20 écrans des maquettes, plus la liste des cours, avec la personne qui les voit. */
const ECRANS = {
  visiteur: ['/', '/?q=stat', '/cursus/1', '/cours/3', '/connexion?erreur', '/inscription', '/inscription?role=ENSEIGNANT', '/mot-de-passe/oubli', '/mot-de-passe/nouveau?jeton=x'],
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
  await lit(browser, 'didier', '/cours/1/examen', ['Vous avez utilisé vos 3 tentatives', /L’examen rouvre le \d+ \S+ à \d+ h \d\d/]);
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
  await expect(page.getByRole('alert')).toContainText(/Il revient à 50 le \d+/);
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
