const { AxeBuilder } = require('@axe-core/playwright');
const { test, expect, unique, connecter, quitter, email, lien, activer, nouvelEtudiant, pdf } = require('./outils');

/** Inscrit un enseignant par les écrans, puis ouvre le lien reçu : il arrive connecté sur sa demande. */
async function nouvelEnseignant(page, request) {
  const nom = unique('Tossou');
  const adresse = `${nom.toLowerCase()}@exemple.bj`;
  await page.goto('/inscription');
  await page.getByRole('radio', { name: /Enseignant/ }).check();
  await page.getByLabel('Prénom').fill('Clarisse');
  await page.getByLabel('Nom', { exact: true }).fill(nom);
  await page.getByLabel('Email').fill(adresse);
  await page.getByLabel('Mot de passe', { exact: true }).fill('une phrase assez longue');
  await page.getByLabel('Diplômes et certifications').setInputFiles([pdf('master.pdf'), pdf('attestation.pdf')]);
  await page.getByRole('button', { name: 'Envoyer ma demande' }).click();
  await expect(page.getByRole('status')).toContainText('Ouvrez votre boîte email');
  await activer(page, request, adresse);
  await expect(page.getByRole('heading', { level: 1 })).toHaveText('Votre demande de compte enseignant');
  return { nom, adresse };
}

async function decider(browser, nom, action) {
  const admin = await (await browser.newContext()).newPage();
  await connecter(admin, 'admin');
  await admin.getByRole('link', { name: `Clarisse ${nom}` }).click();
  await expect(admin.getByRole('heading', { level: 2, name: `Clarisse ${nom}` })).toBeVisible();
  await action(admin);
  return admin;
}

test('CT-01 : une inscription confirmée par email mène à l’accueil', async ({ page, request }) => {
  const adresse = await nouvelEtudiant(page, request);
  await expect(page.getByText('Votre compte est actif')).toBeVisible();
  await quitter(page);
  await connecter(page, adresse, 'une phrase assez longue');
  await expect(page).toHaveURL(/\/accueil$/);
});

test('EF-01 : un mauvais mot de passe sur la page de confirmation laisse une seconde chance', async ({ page, request }) => {
  const adresse = `${unique('zoe')}@exemple.bj`;
  await page.goto('/inscription');
  await page.getByLabel('Prénom').fill('Zoé');
  await page.getByLabel('Nom', { exact: true }).fill('Ahouansou');
  await page.getByLabel('Email').fill(adresse);
  await page.getByLabel('Mot de passe', { exact: true }).fill('une phrase assez longue');
  await page.getByRole('button', { name: 'Créer mon compte' }).click();
  await activer(page, request, adresse, 'un autre mot de passe');
  await expect(page.getByRole('alert')).toContainText('Ce mot de passe n’est pas le bon.');
  await expect(page.getByRole('link', { name: 'Mot de passe oublié ?' })).toBeVisible();
  for (const width of [390, 1280]) {
    await page.setViewportSize({ width, height: 900 });
    expect(await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)).toBeLessThanOrEqual(0);
    const { violations } = await new AxeBuilder({ page }).withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa', 'wcag22aa']).analyze();
    expect(violations.map((v) => v.id)).toEqual([]);
  }
  await page.getByLabel('Mot de passe', { exact: true }).fill('une phrase assez longue');
  await page.getByRole('button', { name: 'Activer mon compte' }).click();
  await expect(page.getByText('Votre compte est actif')).toBeVisible();
});

test('CT-06 : acceptée, une enseignante reçoit l’email de validation et publie un cours', async ({ page, browser, request }) => {
  const { nom, adresse } = await nouvelEnseignant(page, request);
  await expect(page.getByText('Votre demande est à l’étude.')).toBeVisible();

  const admin = await decider(browser, nom, (a) => a.getByRole('button', { name: 'Accepter' }).click());
  await expect(admin.getByRole('status')).toContainText('Un email vient de partir');
  expect(await email(request, adresse, 'est validé')).toContain('publier vos cours');

  const titre = unique('Géométrie');
  await page.goto('/enseignant/cours');
  await page.getByLabel('Titre').fill(titre);
  await page.getByRole('button', { name: 'Créer le cours' }).click();
  await page.getByLabel('Description').fill('Droites, plans et volumes.');
  await page.getByRole('button', { name: 'Publier le cours' }).click();
  await expect(page.getByText('Publié', { exact: true })).toBeVisible();
});

test('CT-08 : le motif du refus arrive par email, et une nouvelle demande est possible', async ({ page, browser, request }) => {
  const { nom, adresse } = await nouvelEnseignant(page, request);
  const admin = await decider(browser, nom, async (a) => {
    await a.getByRole('button', { name: 'Refuser' }).click();
    await a.getByRole('button', { name: 'Envoyer le refus' }).click();
    await expect(a.getByRole('alert')).toContainText('Écrivez un motif pour envoyer le refus.');
    await a.getByLabel('Motif du refus').fill('Le scan est illisible.');
    await a.getByRole('button', { name: 'Envoyer le refus' }).click();
  });
  await expect(admin.getByRole('status')).toBeVisible();
  expect(await email(request, adresse, 'est refusée')).toContain('Le scan est illisible.');

  await page.goto('/enseignant/demande');
  await page.getByLabel('Diplômes et certifications').setInputFiles(pdf('master-net.pdf'));
  await page.getByRole('button', { name: 'Envoyer ma demande' }).click();
  await expect(page.getByText('À l’étude', { exact: true })).toBeVisible();
  await expect(page.getByText('Refusée', { exact: true })).toBeVisible();

  await admin.goto('/admin/demandes');
  await admin.getByRole('link', { name: `Clarisse ${nom}` }).click();
  await expect(admin.getByText('Refus précédents')).toBeVisible();
});

test('CT-09 : le mot de passe oublié se change par email, l’ancien ne marche plus', async ({ page, request }) => {
  const adresse = await nouvelEtudiant(page, request);
  await quitter(page);
  await page.goto('/connexion');
  await page.getByRole('link', { name: 'Mot de passe oublié ?' }).click();
  await page.getByLabel('Email').fill(adresse);
  await page.getByRole('button', { name: 'Recevoir le lien' }).click();
  await expect(page.getByRole('status')).toContainText('Il est valable 30 minutes.');
  await page.goto(lien(await email(request, adresse, 'nouveau mot de passe')));
  await page.getByLabel('Nouveau mot de passe').fill('une autre phrase longue');
  await page.getByRole('button', { name: 'Changer le mot de passe' }).click();
  await expect(page.getByRole('status')).toContainText('Mot de passe changé');

  await connecter(page, adresse, 'une autre phrase longue');
  await quitter(page);
  await page.goto('/connexion');
  await page.getByLabel('Email').fill(adresse);
  await page.getByLabel('Mot de passe', { exact: true }).fill('une phrase assez longue');
  await page.getByRole('main').getByRole('button', { name: 'Se connecter' }).click();
  await expect(page.getByRole('alert')).toContainText('Email ou mot de passe incorrect.');
});
