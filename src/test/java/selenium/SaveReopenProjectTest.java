package selenium;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class SaveReopenProjectTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private final By canvas = By.cssSelector(
            "main[data-tour-id='tour-canvas']"
    );

    private final By allComponents = By.cssSelector(
            "main[data-tour-id='tour-canvas'] [id^='comp-master-']"
    );

    private final By canvasLeds = By.cssSelector(
            "main[data-tour-id='tour-canvas'] [id^='comp-master-led_']"
    );

    @Test
    public void saveAndReopenCircuitProject() {

        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        String projectName =
                "STQA_Save_Test_" + System.currentTimeMillis();

        try {
            // Step 1: Open the simulator
            driver.manage().window().setSize(
                    new Dimension(1440, 900)
            );

            driver.get("https://openhw-studio.fossee.in/simulator");

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(canvas)
            );

            // Step 2: Create a blank circuit
            createBlankCircuit();

            // Step 3: Open the component panel if needed
            By searchInput = By.cssSelector(
                    "input[placeholder='Search...']"
            );

            boolean searchVisible = driver.findElements(searchInput)
                    .stream()
                    .anyMatch(WebElement::isDisplayed);

            if (!searchVisible) {
                click(By.cssSelector(
                        "button[aria-label='Open components']"
                ));
            }

            // Step 4: Search for LED
            WebElement search = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            searchInput
                    )
            );

            search.clear();
            search.sendKeys("LED");

            // Step 5: Add one LED to the canvas
            click(By.cssSelector(
                    "[data-tour-type='openhw-led'][title='LED']"
            ));

            wait.until(
                    ExpectedConditions.numberOfElementsToBe(
                            canvasLeds, 1
                    )
            );

            Assert.assertEquals(
                    driver.findElements(allComponents).size(),
                    1,
                    "The circuit should contain exactly one LED."
            );

            // Step 6: Open File → Save
            fileAction("Save");

            By nameField = By.cssSelector(
                    ".sim-dialog-panel input[placeholder='Project name...']"
            );

            WebElement input = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            nameField
                    )
            );

            // Step 7: Enter a unique project name
            input.clear();
            input.sendKeys(projectName);

            Assert.assertEquals(
                    input.getDomProperty("value"),
                    projectName,
                    "The project name was not entered correctly."
            );

            // Step 8: Confirm Save
            click(By.xpath(
                    "//div[contains(@class,'sim-dialog-panel')]"
                            + "//button[normalize-space(.)='Save']"
            ));

            wait.until(
                    ExpectedConditions.invisibilityOfElementLocated(
                            nameField
                    )
            );

            waitForProjectTitle(projectName);

            // Step 9: Verify the project appears in the local list
            openSavedProject(projectName);
            waitForProjectTitle(projectName);

            System.out.println("Saved project: " + projectName);

            // Step 10: Switch to a blank circuit
            createBlankCircuit();

            // Step 11: Reload the simulator
            driver.navigate().refresh();

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(canvas)
            );

            // Step 12: Reopen the saved project using Local
            openSavedProject(projectName);

            // Step 13: Verify the reopened project name
            WebElement title = waitForProjectTitle(projectName);

            Assert.assertEquals(
                    title.getText().trim(),
                    projectName,
                    "The wrong project was reopened."
            );

            // Step 14: Verify the saved LED was restored
            wait.until(
                    ExpectedConditions.numberOfElementsToBe(
                            canvasLeds, 1
                    )
            );

            WebElement restoredLed = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            canvasLeds
                    )
            );

            Assert.assertEquals(
                    restoredLed.getText().trim(),
                    "LED",
                    "The saved LED was not restored."
            );

            Assert.assertEquals(
                    driver.findElements(allComponents).size(),
                    1,
                    "The reopened circuit should contain exactly one component."
            );

            System.out.println(
                    "PASS: Saved and reopened " + projectName
                            + " with its LED intact."
            );

        } finally {
            driver.quit();
        }
    }

    // Open File and choose a menu action
    private void fileAction(String action) {

        click(By.cssSelector(
                "button[data-tour-id='menu-file']"
        ));

        click(By.xpath(
                "//button[contains(@class,'canvas-menu-item')]"
                        + "[span[normalize-space(.)='" + action + "']]"
        ));
    }

    // Open the local project library and select the saved project
    private void openSavedProject(String projectName) {

        click(By.cssSelector(
                "header[data-sim-toolbar] "
                        + "button[title='View and manage your saved projects']"
        ));

        click(By.xpath(
                "//aside//span[contains(@class,'font-semibold')]"
                        + "[normalize-space(.)='" + projectName + "']"
        ));
    }

    // Wait for the expected project title
    private WebElement waitForProjectTitle(String projectName) {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(
                                "header[data-sim-toolbar] span[title='"
                                        + projectName + "']"
                        )
                )
        );
    }

    // Create an empty circuit
    private void createBlankCircuit() {

        click(By.cssSelector(
                "button[data-tour-id='menu-file']"
        ));

        click(By.xpath(
                "//header//button[normalize-space(.)='New']"
        ));

        // Accept the new-circuit confirmation if shown
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.alertIsPresent())
                    .accept();

        } catch (TimeoutException ignored) {
            // No confirmation appeared.
        }

        waitForProjectTitle("Untitled");

        wait.until(
                ExpectedConditions.numberOfElementsToBe(
                        allComponents, 0
                )
        );
    }

    // Dismiss the welcome tour when necessary, then click
    private void click(By locator) {

        By tour = By.cssSelector(".tour-tooltip");

        By skipTour = By.cssSelector(
                ".tour-tooltip button.skip"
        );

        wait.withMessage("Could not click element: " + locator)
                .ignoring(StaleElementReferenceException.class)
                .until(browser -> {

                    boolean tourVisible = browser.findElements(tour)
                            .stream()
                            .anyMatch(WebElement::isDisplayed);

                    if (tourVisible) {

                        WebElement skip = ExpectedConditions
                                .elementToBeClickable(skipTour)
                                .apply(browser);

                        if (skip != null) {
                            skip.click();
                        }

                        return false;
                    }

                    WebElement target = ExpectedConditions
                            .elementToBeClickable(locator)
                            .apply(browser);

                    if (target == null) {
                        return false;
                    }

                    try {
                        target.click();
                        return true;

                    } catch (ElementClickInterceptedException exception) {

                        boolean tourAppeared =
                                browser.findElements(tour)
                                        .stream()
                                        .anyMatch(WebElement::isDisplayed);

                        if (tourAppeared) {
                            return false;
                        }

                        throw exception;
                    }
                });
    }
}