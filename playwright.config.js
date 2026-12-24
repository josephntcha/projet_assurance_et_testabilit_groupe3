// Tests B du plan qualité. L'application doit tourner avec les données de démonstration fraîchement chargées :
//   docker compose up -d --build && docker compose run --rm app demo --effacer && npx playwright test
const { defineConfig, devices } = require('@playwright/test');

module.exports = defineConfig({
  testDir: 'tests/e2e',
  outputDir: 'tests/e2e/test-results',
  fullyParallel: true,
  workers: 3,
  timeout: 45_000,
  reporter: [['list'], ['html', { outputFolder: 'tests/e2e/playwright-report', open: 'never' }], ['json', { outputFile: 'tests/resultats/playwright.json' }]],
  use: {
    baseURL: process.env.UV_ADRESSE || 'http://localhost:8080',
    locale: 'fr-FR',
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure',
  },
  projects: [
    { name: 'chrome', use: { ...devices['Desktop Chrome'] } },
    { name: 'firefox', use: { ...devices['Desktop Firefox'] } },
  ],
});
