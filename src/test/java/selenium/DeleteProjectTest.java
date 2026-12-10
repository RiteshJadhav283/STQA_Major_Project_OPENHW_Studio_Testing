package selenium;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class DeleteProjectTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private final By canvas = By.cssSelector(
            "main[data-tour-id='tour-canvas']"
    );

    private final By localProjectsButton = By.cssSelector(
            "header[data-sim-toolbar] "
                    + "button[title='View and manage your saved projects']"
    );

    @Test
    public void deleteSavedCircuitProject() {

        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        String projectName =
                "STQA_Delete_Test_" + System.currentTimeMillis();

        By projectEntry = By.xpath(
                "//aside//span[contains(@class,'font-semibold')]"
                        + "[normalize-space(.)='" + projectName + "']"
        );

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

            // Step 4: Search for and add an LED
            WebElement search = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            searchInput
                    )
            );

            search.clear();
            search.sendKeys("LED");

            click(By.cssSelector(
                    "[data-tour-type='openhw-led'][title='LED']"
            ));

            wait.until(
                    ExpectedConditions.numberOfElementsToBe(
                            By.cssSelector(
                                    "main[data-tour-id='tour-canvas'] "
                                            + "[id^='comp-master-led_']"
                            ),
                            1
                    )
            );

            // Step 5: Save a temporary project
            openFileMenu();

            click(By.xpath(
                    "//button[contains(@class,'canvas-menu-item')]"
                            + "[span[normalize-space(.)='Save']]"
            ));

            By nameField = By.cssSelector(
                    ".sim-dialog-panel input[placeholder='Project name...']"
            );

            WebElement input = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            nameField
                    )
            );

            input.clear();
            input.sendKeys(projectName);

            Assert.assertEquals(
                    input.getDomProperty("value"),
                    projectName,
                    "The project name was not entered correctly."
            );

            click(By.xpath(
                    "//div[contains(@class,'sim-dialog-panel')]"
                            + "//button[normalize-space(.)='Save']"
            ));

            wait.until(
                    ExpectedConditions.invisibilityOfElementLocated(
                            nameField
                    )
            );

            // Step 6: Open the local project list
            click(localProjectsButton);

            WebElement savedProject = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            projectEntry
                    )
            );

            Assert.assertEquals(
                    savedProject.getText().trim(),
                    projectName,
                    "The temporary project was not saved."
            );

            // Step 7: Right-click this exact test project
            new Actions(driver)
                    .contextClick(savedProject)
                    .perform();

            // Step 8: Select Delete Project
            click(By.xpath(
                    "//button[contains(@class,'canvas-menu-item')]"
                            + "[normalize-space(.)='Delete Project']"
            ));

            // Step 9: Verify and accept the confirmation alert
            Alert deleteAlert = wait.until(
                    ExpectedConditions.alertIsPresent()
            );

            Assert.assertEquals(
                    deleteAlert.getText(),
                    "Delete this project? This cannot be undone.",
                    "Unexpected deletion confirmation."
            );

            deleteAlert.accept();

            // Step 10: Verify the project entry was removed
            wait.until(
                    ExpectedConditions.numberOfElementsToBe(
                            projectEntry, 0
                    )
            );

            Assert.assertTrue(
                    driver.findElements(projectEntry).isEmpty(),
                    "The deleted project still appears in the list."
            );

            // Step 11: Reload and reopen the local project list
            driver.navigate().refresh();

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(canvas)
            );

            click(localProjectsButton);

            // Wait for the project list to finish displaying content
            By savedEntries = By.xpath(
                    "//aside//span[contains(@class,'font-semibold')]"
            );

            By emptyList = By.xpath(
                    "//aside//*[normalize-space(.)='No Projects Found']"
            );

            wait.until(browser -> {

                boolean hasSavedEntries =
                        browser.findElements(savedEntries)
                                .stream()
                                .anyMatch(WebElement::isDisplayed);

                boolean showsEmptyList =
                        browser.findElements(emptyList)
                                .stream()
                                .anyMatch(WebElement::isDisplayed);

                return hasSavedEntries || showsEmptyList;
            });

            // Step 12: Verify deletion persisted after reload
            Assert.assertTrue(
                    driver.findElements(projectEntry).isEmpty(),
                    "The deleted project returned after reloading."
            );

            System.out.println(
                    "PASS: Deleted " + projectName
                            + " and verified it stayed deleted after reload."
            );

        } finally {
            driver.quit();
        }
    }

    private void openFileMenu() {
        click(By.cssSelector(
                "button[data-tour-id='menu-file']"
        ));
    }

    private void createBlankCircuit() {

        openFileMenu();

        click(By.xpath(
                "//header//button[normalize-space(.)='New']"
        ));

        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.alertIsPresent())
                    .accept();

        } catch (TimeoutException ignored) {
            // No confirmation appeared.
        }

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(
                                "header[data-sim-toolbar] "
                                        + "span[title='Untitled']"
                        )
                )
        );

        wait.until(
                ExpectedConditions.numberOfElementsToBe(
                        By.cssSelector(
                                "main[data-tour-id='tour-canvas'] "
                                        + "[id^='comp-master-']"
                        ),
                        0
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