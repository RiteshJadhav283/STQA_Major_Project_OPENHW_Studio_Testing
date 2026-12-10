describe(
  "OpenHW Studio — Circuit Project Tests",
  { testIsolation: true },
  () => {
    const canvas = "main[data-tour-id='tour-canvas']";
    const components = `${canvas} [id^='comp-master-']`;
    const searchInput = "input[placeholder='Search...']";
    const paletteButton =
      "button[aria-label='Open components']";

    const localProjectsButton =
      "header[data-sim-toolbar] " +
      "button[title='View and manage your saved projects']";

    let credentials;

    // Read credentials once for this test suite.
    before(() => {
      cy.env(["email", "password", "expectedName"]).then((values) => {
        if (
          !values.email ||
          !values.password ||
          values.email === "YOUR_TEST_EMAIL" ||
          values.password === "YOUR_TEST_PASSWORD"
        ) {
          throw new Error(
            "Enter your test credentials in cypress.env.json."
          );
        }

        if (!values.expectedName) {
          throw new Error(
            "Set expectedName in cypress.env.json."
          );
        }

        credentials = values;
      });
    });

    beforeEach(() => {
      // Handle the optional welcome tour for each test.
      cy.on("window:before:load", (win) => {
        const observer = new win.MutationObserver(() => {
          const skip = win.document.querySelector(
            ".tour-tooltip button.skip"
          );

          if (skip && skip.getBoundingClientRect().width > 0) {
            skip.click();
            observer.disconnect();
          }
        });

        observer.observe(win.document, {
          childList: true,
          subtree: true,
        });
      });
    });

    function login() {
      cy.intercept("GET", "**/version.json*")
        .as("versionCheck");

      cy.intercept("POST", "**/api/user/signin")
        .as("signIn");

      cy.visit("/classroom/signin");
      cy.wait("@versionCheck");
      cy.reload();

      cy.contains("button.hardware-role-btn", /^Student$/)
        .should("be.visible")
        .click();

      cy.get(".hardware-input--email")
        .should("be.visible")
        .clear({ log: false });

      cy.get(".hardware-input--email")
        .type(credentials.email, {
          log: false,
          parseSpecialCharSequences: false,
        });

      cy.get(".hardware-input--password")
        .should("be.visible")
        .clear({ log: false });

      cy.get(".hardware-input--password")
        .type(credentials.password, {
          log: false,
          parseSpecialCharSequences: false,
        });

      cy.get(".hardware-submit-btn")
        .should("be.enabled")
        .click();

      cy.wait("@signIn")
        .its("response.statusCode")
        .should("eq", 200);

      cy.location("pathname")
        .should("eq", "/student/dashboard");
    }

    function verifyLogin() {
      cy.get(".student-db-profile-card__title")
        .should("be.visible")
        .and("have.text", credentials.expectedName);

      cy.contains(".student-db-sidebar button", /^Sign Out$/)
        .should("be.visible");
    }

    function openSimulator() {
      cy.get(".student-db-sidebar__sim-btn").click();

      cy.location("pathname")
        .should("include", "/simulator");

      cy.get(canvas).should("be.visible");
    }

    function openFileMenu() {
      cy.get("button[data-tour-id='menu-file']").click();
    }

    function openSavedProjectsDrawer() {
      cy.contains("aside", "CREATE NEW PROJECT").then(($aside) => {
        if ($aside.css("pointer-events") === "none") {
          cy.get(localProjectsButton).click();
        }
      });

      cy.contains("aside", "CREATE NEW PROJECT")
        .should("have.css", "pointer-events", "auto")
        .and("have.css", "opacity", "1");
    }

    function createBlankCircuit() {
      openSavedProjectsDrawer();

      cy.contains("aside button", /^CREATE NEW PROJECT$/)
        .should("be.visible")
        .click();

      cy.get("header[data-sim-toolbar] span[title='Untitled']")
        .should("be.visible");

      cy.get(components).should("have.length", 0);
    }

    function openComponentPalette() {
      // Preserve your working palette-opening logic.
      cy.get(paletteButton).then(($button) => {
        if ($button.attr("aria-expanded") !== "true") {
          cy.wrap($button).click();
        }
      });

      cy.get(paletteButton).then(($button) => {
        if ($button.attr("aria-expanded") !== "true") {
          cy.wrap($button).click();
        }
      });

      cy.get(paletteButton)
        .should("have.attr", "aria-expanded", "true");

      cy.get(searchInput)
        .should("be.visible")
        .and("have.css", "pointer-events", "auto");
    }

    function addComponent(name, type, expectedCount) {
      openComponentPalette();

      cy.get(searchInput).clear();
      cy.get(searchInput).type(name);

      cy.get(`[data-tour-type='${type}'][title='${name}']`)
        .should("be.visible")
        .click();

      cy.get(components)
        .should("have.length", expectedCount);
    }

    function verifyCircuit() {
      cy.get(components).should(($components) => {
        expect(
          $components.length,
          "component count"
        ).to.equal(2);

        const labels = [...$components].map(
          (element) => element.textContent.trim()
        );

        expect(
          labels.some((label) => label === "LED"),
          "LED exists on the canvas"
        ).to.equal(true);

        expect(
          labels.some((label) => label.includes("Resistor")),
          "Resistor exists on the canvas"
        ).to.equal(true);
      });

      cy.get(`${canvas} [id^='comp-master-led_']`)
        .should("have.length", 1);

      cy.get(`${canvas} [id^='comp-master-led_']`)
        .find("svg")
        .first()
        .should("be.visible");
    }

    function saveProject(projectName) {
      openFileMenu();

      cy.contains(
        "button.canvas-menu-item span",
        /^Save$/
      ).click();

      const nameField =
        ".sim-dialog-panel input[placeholder='Project name...']";

      cy.get(nameField)
        .should("be.visible")
        .clear();

      cy.get(nameField)
        .type(projectName)
        .should("have.value", projectName);

      cy.contains(".sim-dialog-panel button", /^Save$/)
        .click();

      cy.get(".sim-dialog-panel").should("not.exist");

      verifyProjectName(projectName);
    }

    function verifyProjectName(projectName) {
      cy.get(
        `header[data-sim-toolbar] span[title='${projectName}']`
      )
        .should("be.visible")
        .and("have.text", projectName);
    }

    function openSavedProject(projectName) {
      openSavedProjectsDrawer();

      cy.contains("aside span.font-semibold", projectName)
        .scrollIntoView()
        .should("be.visible")
        .click();

      verifyProjectName(projectName);
    }

    function prepareCircuit() {
      login();
      verifyLogin();
      openSimulator();
      createBlankCircuit();

      addComponent("LED", "openhw-led", 1);
      addComponent("Resistor", "openhw-resistor", 2);

      verifyCircuit();
    }

    // TEST 1
    it("logs in successfully with valid Student credentials", () => {
      login();
      verifyLogin();

      cy.screenshot("Cypress-TC01-login-passed");
    });

    // TEST 2
    it("adds an LED and a resistor to a blank circuit", () => {
      prepareCircuit();

      cy.screenshot("Cypress-TC02-add-components-passed");
    });

    // TEST 3
    it("saves a circuit and reopens it with its components", () => {
      const projectName = `STQA_Cypress_Save_${Date.now()}`;

      prepareCircuit();
      saveProject(projectName);

      // Leave the circuit before reopening it.
      createBlankCircuit();

      openSavedProject(projectName);
      verifyCircuit();

      cy.screenshot("Cypress-TC03-save-reopen-passed");
    });

    // TEST 4 — Complete end-to-end flow
    it("preserves the saved circuit after leaving, reloading and reopening", () => {
      const projectName = `STQA_Cypress_Flow_${Date.now()}`;

      prepareCircuit();
      saveProject(projectName);

      // Confirm that the saved entry exists.
      openSavedProject(projectName);
      verifyCircuit();

      createBlankCircuit();

      cy.intercept("GET", "**/api/projects*")
        .as("getProjects");

      cy.reload();

      cy.get(canvas).should("be.visible");
      cy.wait("@getProjects");

      openSavedProject(projectName);
      verifyCircuit();

      cy.screenshot("Cypress-TC04-complete-flow-passed");

      cy.log(
        `PASS: ${projectName} reopened with LED and Resistor.`
      );
    });
  }
);