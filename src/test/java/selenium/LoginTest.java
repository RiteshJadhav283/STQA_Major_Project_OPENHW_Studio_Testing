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

public class LoginTest {

    @Test
    public void successfulLogin() {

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

            // Step 5: Enter email
            wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector(".hardware-input--email")
                    )
            ).sendKeys("ritesh6798@gmail.com");

            // Step 6: Enter password
            wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector(".hardware-input--password")
                    )
            ).sendKeys("Qwerty@123");

            // Step 7: Submit the login form
            wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector(".hardware-submit-btn")
                    )
            ).click();

            // Step 8: Wait for the expected profile name
            By profileName = By.cssSelector(
                    ".student-db-sidebar .student-db-profile-card__title"
            );

            wait.until(
                    ExpectedConditions.textToBePresentInElementLocated(
                            profileName,
                            "Ritesh Jadhav"
                    )
            );

            // Step 9: Verify the correct account is logged in
            Assert.assertEquals(
                    driver.findElement(profileName).getText().trim(),
                    "Ritesh Jadhav",
                    "The logged-in profile name did not match."
            );

            // Step 10: Verify Sign Out is visible
            var signOutButton = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath(
                                    "//aside[contains(@class,'student-db-sidebar')]"
                                            + "//button[normalize-space(.)='Sign Out']"
                            )
                    )
            );

            Assert.assertTrue(
                    signOutButton.isDisplayed(),
                    "Sign Out should be visible after login."
            );

            System.out.println(
                    "PASS: Successfully logged in as Ritesh Jadhav."
            );

        } finally {
            // Close Chrome even if the test fails
            driver.quit();
        }
    }
}