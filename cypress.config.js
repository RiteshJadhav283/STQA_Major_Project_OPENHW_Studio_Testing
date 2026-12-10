const { defineConfig } = require("cypress");

module.exports = defineConfig({
  viewportWidth: 1440,
  viewportHeight: 900,

  defaultCommandTimeout: 30000,
  pageLoadTimeout: 120000,

  screenshotOnRunFailure: true,

  e2e: {
    baseUrl: "https://openhw-studio.fossee.in",
    specPattern: "cypress/e2e/**/*.cy.js",
    supportFile: "cypress/support/e2e.js",
  },
});