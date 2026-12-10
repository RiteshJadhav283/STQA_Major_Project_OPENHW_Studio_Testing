package selenium;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class InvalidLoginTest {

    @Test
    public void rejectInvalidCredentials() {

        WebDriver driver = new ChromeDriver();

        try {
            driver.get("https://openhw-studio.fossee.in/");

            WebDriverWait wait =
                    new WebDriverWait(driver, Duration.ofSeconds(15));

            // Step 1: Close the beta banner
            By dismissButton = By.xpath(
                    "//button[@aria-label='Dismiss beta notice' "
                            + "or normalize-space(.)='Dismiss beta notice']"
            );

            wait.ignoring(StaleElementReferenceException.class)
                    .until(browser -> {

                        var button = ExpectedConditions
                                .elementToBeClickable(dismissButton)
                                .apply(browser);

                        if (button == null) {
                            return false;
                        }

                        button.click();
                        return true;
                    });

            wait.until(
                    ExpectedConditions.invisibilityOfElementLocated(
                            dismissButton
                    )
            );

            // Step 2: Click Log In
            wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath(
                                    "//nav[contains(@class,'public-navbar')]"
                                            + "//button[normalize-space(.)='Log In']"
                            )
                    )
            ).click();

            // Step 3: Click Classroom Login
            wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("a[href='/classroom/signin']")
                    )
            ).click();

            // Step 4: Select Student
            wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath(
                                    "//button[contains(@class,'hardware-role-btn')]"
                                            + "[normalize-space(.)='Student']"
                            )
                    )
            ).click();

            // Step 5: Enter your valid test account email
            wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector(".hardware-input--email")
                    )
            ).sendKeys("ritesh6798@gmail.com");

            // Step 6: Enter a deliberately incorrect password
            wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector(".hardware-input--password")
                    )
            ).sendKeys("PleaseFullMarks");

            // Step 7: Submit
            wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector(".hardware-submit-btn")
                    )
            ).click();

            // Step 8: Wait for the rejection message
            By errorMessage = By.cssSelector(
                    ".hardware-form .auth-form__error"
            );

            wait.until(
                    ExpectedConditions.textToBePresentInElementLocated(
                            errorMessage,
                            "Invalid email or password."
                    )
            );

            // Step 9: Verify the exact error message
            Assert.assertEquals(
                    driver.findElement(errorMessage).getText().trim(),
                    "Invalid email or password.",
                    "The expected login rejection message was not shown."
            );

            // Step 10: Verify the login form remains visible
            Assert.assertTrue(
                    driver.findElement(
                            By.cssSelector(".hardware-input--password")
                    ).isDisplayed(),
                    "The login form should remain visible after rejection."
            );

            // Step 11: Verify the student dashboard is not visible
            Assert.assertTrue(
                    driver.findElements(
                            By.cssSelector(".student-db-sidebar")
                    ).stream().noneMatch(element -> element.isDisplayed()),
                    "The student dashboard must not be visible after rejection."
            );

            System.out.println(
                    "PASS: Invalid credentials were rejected."
            );

        } finally {
            driver.quit();
        }
    }
}