package selenium;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

public class AddComponentTest {

    @Test
    public void addLedToCircuitCanvas() {

        WebDriver driver = new ChromeDriver();

        try {
            // Step 1: Use a desktop-sized browser window
            driver.manage().window().setSize(
                    new Dimension(1440, 900)
            );

            WebDriverWait wait =
                    new WebDriverWait(driver, Duration.ofSeconds(30));

            // Step 2: Open the simulator directly
            driver.get("https://openhw-studio.fossee.in/simulator");

            By canvas = By.cssSelector(
                    "main[data-tour-id='tour-canvas']"
            );

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(canvas)
            );

            // Step 3: Open the component panel if necessary
            By searchInput = By.cssSelector(
                    "input[placeholder='Search...']"
            );

            boolean searchVisible = driver.findElements(searchInput)
                    .stream()
                    .anyMatch(WebElement::isDisplayed);

            if (!searchVisible) {
                wait.until(
                        ExpectedConditions.elementToBeClickable(
                                By.cssSelector(
                                        "button[aria-label='Open components']"
                                )
                        )
                ).click();
            }

            // Step 4: Search for LED
            WebElement search = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            searchInput
                    )
            );

            search.clear();
            search.sendKeys("LED");

            // This selector identifies the ordinary LED palette card
            By ledCard = By.cssSelector(
                    "[data-tour-type='openhw-led'][title='LED']"
            );

            wait.until(
                    ExpectedConditions.elementToBeClickable(ledCard)
            );

            // Only count LED components inside the circuit canvas
            By canvasLeds = By.cssSelector(
                    "main[data-tour-id='tour-canvas'] "
                            + "[id^='comp-master-led_']"
            );

            // Step 5: Record existing LEDs before adding another
            Set<String> originalIds = new HashSet<>();

            for (WebElement led : driver.findElements(canvasLeds)) {
                originalIds.add(led.getDomAttribute("id"));
            }

            int countBefore = originalIds.size();

            // Step 6: Click the LED card to add it to the canvas
            driver.findElement(ledCard).click();

            // Step 7: Wait for exactly one additional LED
            wait.until(
                    ExpectedConditions.numberOfElementsToBe(
                            canvasLeds,
                            countBefore + 1
                    )
            );

            Assert.assertEquals(
                    driver.findElements(canvasLeds).size(),
                    countBefore + 1,
                    "Exactly one LED should be added to the canvas."
            );

            // Step 8: Identify the newly added LED
            String addedId = driver.findElements(canvasLeds)
                    .stream()
                    .map(element -> element.getDomAttribute("id"))
                    .filter(id -> !originalIds.contains(id))
                    .findFirst()
                    .orElseThrow(
                            () -> new AssertionError(
                                    "No new LED component was found."
                            )
                    );

            // Step 9: Verify the new component is visible
            WebElement addedLed = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.id(addedId)
                    )
            );

            Assert.assertEquals(
                    addedLed.getText().trim(),
                    "LED",
                    "The added component should be an LED."
            );

            System.out.println(
                    "PASS: Added one LED to the circuit canvas."
                            + " Before: " + countBefore
                            + ", After: " + (countBefore + 1)
            );

        } finally {
            driver.quit();
        }
    }
}