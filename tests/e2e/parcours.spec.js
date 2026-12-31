const { test, expect, unique, connecter, email, nouvelEtudiant, ouvrirCours, pdf } = require('./outils');

/** Koffi publie un cours neuf, avec un examen de 2, 2, 3 et 3 points. Rend son titre. */
async function coursNeuf(browser, { examen = false, titre = unique('Probabilités') } = {}) {
  const koffi = await (await browser.newContext()).newPage();
  await connecter(koffi, 'koffi');
  await koffi.goto('/enseignant/cours');
  await koffi.getByLabel('Titre').fill(titre);
  await koffi.getByRole('button', { name: 'Créer le cours' }).click();
  await koffi.getByLabel('Description').fill('Le hasard, mesuré.');
  await koffi.getByLabel('Titre d’un cours').fill('Statistiques 1');
  await koffi.getByRole('button', { name: 'Ajouter un prérequis' }).click();
  await expect(koffi.getByRole('button', { name: 'Retirer le prérequis Statistiques 1' })).toBeVisible();
  await koffi.getByText('Ajouter un PDF').click();
  await koffi.getByLabel('Fichier PDF').setInputFiles(pdf('chapitre 1.pdf'));
  await koffi.getByRole('button', { name: 'Ajouter ce PDF' }).click();
  await expect(koffi.getByRole('link', { name: 'chapitre 1' })).toBeVisible();
  await koffi.getByRole('button', { name: 'Publier le cours' }).click();
  await expect(koffi.getByText('Publié', { exact: true })).toBeVisible();
  if (examen) {
    await koffi.getByRole('link', { name: 'Examen final' }).click();
    for (const [rang, points] of [2, 2, 3, 3].entries()) {
      await koffi.getByLabel('Énoncé').fill(`Question ${rang + 1}`);
      await koffi.getByRole('textbox', { name: 'Réponse 1' }).fill('Juste');
      await koffi.getByRole('textbox', { name: 'Réponse 2' }).fill('Fausse');
      await koffi.getByRole('radio', { name: 'La réponse 1 est la bonne' }).check();
      await koffi.getByLabel('Points').fill(String(points));
      await koffi.getByRole('button', { name: 'Enregistrer la question' }).click();
      await expect(koffi.getByRole('link', { name: `${rang + 1}. Question ${rang + 1}` })).toBeVisible();
    }
    await expect(koffi.getByText('10 points', { exact: true })).toBeVisible();
  }
  return { koffi, titre };
}

test('CT-13 : un cours publié est visible tout de suite par un visiteur', async ({ page, browser }) => {
  const { titre } = await coursNeuf(browser);
  await ouvrirCours(page, titre);
  await expect(page.getByRole('link', { name: 'Statistiques 1' })).toBeVisible();
  await expect(page.getByText('chapitre 1')).toBeVisible();
});

test('CT-18 : un visiteur lit le catalogue, puis « Réserver » l’envoie à la connexion', async ({ page }) => {
  await page.goto('/');
  await page.getByRole('navigation', { name: 'Domaines' }).getByRole('link', { name: 'Mathématiques' }).click();
  await page.getByRole('link', { name: 'Analyse de données', exact: true }).last().click();
  await page.getByRole('link', { name: 'Statistiques 2' }).click();
  await page.getByRole('link', { name: 'Réserver une séance' }).click();
  await expect(page).toHaveURL(/\/connexion/);
  await expect(page.getByRole('heading', { level: 1 })).toHaveText('Se connecter');
});

test('CT-21 : commencer un cursus de 5 cours ouvre leurs ressources', async ({ page, request }) => {
  await nouvelEtudiant(page, request, 'Mariam');
  await page.goto('/');
  await page.getByRole('link', { name: 'Analyse de données, 5 cours' }).click();
  await page.getByRole('button', { name: 'Commencer ce cursus' }).click();
  await expect(page.getByText('0 cours validé sur 5').first()).toBeVisible();
  for (const cours of ['Statistiques 1', 'Python', 'Statistiques 2', 'Visualisation', 'Projet d’analyse']) {
    await ouvrirCours(page, cours);
    const adresse = await page.getByRole('link', { name: /^Support de cours/ }).getAttribute('href');
    const ressource = await page.request.get(adresse);
    expect(ressource.status()).toBe(200);
    expect(ressource.headers()['content-type']).toContain('application/pdf');
  }
});

test('CT-28 : l’examen écrit par Koffi donne 80 % pour 8 points sur 10', async ({ page, browser, request }) => {
  test.setTimeout(90_000);
  const { titre } = await coursNeuf(browser, { examen: true });
  await nouvelEtudiant(page, request, 'Awa');
  await ouvrirCours(page, titre);
  await page.getByRole('button', { name: 'Ajouter quand même' }).click();
  await ouvrirCours(page, titre);
  await page.getByRole('link', { name: 'Passer l’examen' }).click();
  await page.getByRole('button', { name: 'Commencer l’examen' }).click();
  // La question 2, à 2 points, reste sans réponse : la page prévient avant d'envoyer
  for (let rang = 1; rang <= 4; rang++) {
    await expect(page.getByText(`Question ${rang} sur 4`)).toBeVisible();
    if (rang !== 2) await page.getByRole('radio', { name: 'Juste' }).check();
    if (rang < 4) await page.getByRole('button', { name: 'Question suivante' }).click();
  }
  await page.getByRole('button', { name: 'Terminer l’examen' }).click();
  await expect(page.getByRole('alert')).toContainText('1 question sans réponse');
  await page.getByRole('button', { name: 'Terminer l’examen' }).click();
  await expect(page.getByText('80 %')).toBeVisible();
  await expect(page.getByRole('heading', { name: 'Cours validé' })).toBeVisible();
});

test('CT-82 : une balise script dans un titre s’affiche comme du texte', async ({ page, browser }) => {
  const titre = `<script>window.pirate=1</script>${unique('x')}`;
  await coursNeuf(browser, { titre });
  await page.goto(`/?q=${encodeURIComponent(titre)}`);
  await page.getByRole('link', { name: titre }).first().click();
  await expect(page.getByRole('heading', { level: 1 })).toHaveText(titre);
  expect(await page.evaluate(() => window.pirate)).toBeUndefined();
});


test('CT-47 : réserver demande 4 clics au plus, et chacun reçoit un email', async ({ page, request }, essai) => {
  const adresse = await nouvelEtudiant(page, request, 'Awa');
  await ouvrirCours(page, 'Statistiques 2');
  await page.getByRole('button', { name: 'Ajouter quand même' }).click();
  await ouvrirCours(page, 'Statistiques 2');

  let clics = 0;
  const cliquer = async (cible) => { clics++; await cible.click(); };
  await cliquer(page.getByRole('link', { name: 'Réserver une séance' }));
  const libres = page.locator('.creneau:enabled');
  // Les deux navigateurs tournent ensemble : chacun prend un bout différent de la semaine
  await cliquer(essai.project.name === 'chrome' ? libres.first() : libres.last());
  await expect(page.getByRole('button', { name: 'Confirmer la réservation' })).toBeEnabled();
  await cliquer(page.getByRole('button', { name: 'Confirmer la réservation' }));
  await expect(page.getByRole('heading', { name: 'Séance réservée' })).toBeVisible();
  expect(clics).toBeLessThanOrEqual(4);
  essai.annotations.push({ type: 'EQ-10', description: `${clics} clics` });

  expect(await email(request, adresse, 'Séance réservée')).toContain('Koffi Dossou');
  expect(await email(request, 'koffi@exemple.bj', 'Nouvelle séance')).toContain('a réservé une séance avec vous');
});

test('CT-66 : la liste des séances de Koffi affiche le score des étudiants', async ({ page }) => {
  await connecter(page, 'koffi');
  await expect(page.getByRole('heading', { level: 1 })).toHaveText('Vos séances');
  const didier = page.getByRole('listitem').filter({ hasText: 'Didier Hounkpè' }).first();
  await expect(didier).toContainText('Score 14 sur 50');
});

test('EF-22 : la salle simulée s’ouvre avec micro, caméra, chat et partage d’écran', async ({ page }) => {
  await connecter(page, 'boris');
  await page.goto('/seances');
  await page.getByRole('link', { name: /Rejoindre la séance/ }).first().click();
  await page.getByRole('button', { name: 'Entrer dans la salle' }).click();
  await expect(page.getByText('Salle simulée')).toBeVisible();
  await expect(page.getByRole('button', { name: 'Micro : oui' })).toBeVisible();
  await page.getByRole('button', { name: 'Caméra : non' }).click();
  await expect(page.getByRole('button', { name: 'Caméra : oui' })).toBeVisible();
  await page.getByRole('button', { name: 'Chat : non' }).click();
  await page.getByLabel('Votre message').fill('Bonjour <b>Rachelle</b>');
  await page.keyboard.press('Enter');
  await expect(page.getByText('Vous : Bonjour <b>Rachelle</b>')).toBeVisible();
});

test('CT-86 : la réservation aboutit au clavier seul', async ({ page, request }) => {
  await nouvelEtudiant(page, request, 'Awa');
  await ouvrirCours(page, 'HTML et CSS');
  await page.getByRole('button', { name: 'Ajouter à mon parcours' }).focus();
  await page.keyboard.press('Enter');
  await expect(page.getByRole('status')).toContainText('est ajouté à votre parcours');
  await ouvrirCours(page, 'HTML et CSS');

  /** Avance avec la touche Tab jusqu'à l'élément voulu, comme une personne sans souris. */
  const allerA = async (cible) => {
    for (let i = 0; i < 60; i++) {
      await page.keyboard.press('Tab');
      if (await cible.evaluate((element) => element === document.activeElement)) return;
    }
    throw new Error('élément hors d’atteinte au clavier');
  };
  await page.keyboard.press('Tab');
  await expect(page.getByRole('link', { name: 'Aller au contenu' })).toBeFocused();
  await page.keyboard.press('Enter');
  await allerA(page.getByRole('link', { name: 'Réserver une séance' }));
  await page.keyboard.press('Enter');
  await expect(page.getByRole('heading', { level: 1 })).toHaveText('Réserver une séance');
  // Les autres tests réservent en même temps : on choisit parmi les créneaux vraiment libres
  const libres = page.locator('.creneau:enabled');
  const creneau = libres.nth(Math.floor(Math.random() * Math.min(4, await libres.count())));
  await allerA(creneau);
  expect(await creneau.evaluate((element) => getComputedStyle(element).outlineStyle), 'le focus se voit').not.toBe('none');
  await page.keyboard.press('Space');
  await expect(creneau).toHaveAttribute('aria-pressed', 'true');
  await allerA(page.getByRole('button', { name: 'Confirmer la réservation' }));
  await page.keyboard.press('Enter');
  await expect(page.getByRole('heading', { name: 'Séance réservée' })).toBeVisible();
});
