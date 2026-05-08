package pages;

import core.BaseTest;
import core.DriverManager;
import core.TestUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;


public class LoginTest extends BaseTest {

    private static final Logger log = LogManager.getLogger(LoginTest.class);

    @Test(priority = 1, groups = {"smoke"}, description = "Test successful login")
    public void testLogin() {
        long threadId = Thread.currentThread().getId();
        log.info("[Thread-{}] Starting testLogin...", threadId);


        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.login(config.getProperty("standardUser"), config.getProperty("password"));


        try {
            Thread.sleep(2000);
            log.info("[Thread-{}] Login completed for user: {}", threadId, config.getProperty("standardUser"));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("[Thread-{}] Thread interrupted", threadId, e);
        }
    }


    @Test(priority = 2, description = "Test failed login scenario using HARD ASSERTIONS")
    public void testFailedLogin() {
        long threadId = Thread.currentThread().getId();
        log.info("[Thread-{}] Starting testFailedLogin with HARD ASSERTIONS...", threadId);


        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.login(config.getProperty("failedUser"), config.getProperty("password"));


        String actualError = loginPage.getFailedLoginErrorMessage();
        String expectedError = config.getProperty("errorMessage");


        log.info("[Thread-{}] Actual error message: {}", threadId, actualError);
        log.info("[Thread-{}] Expected error message: {}", threadId, expectedError);


        try {
            Assert.assertTrue(actualError.contains(expectedError),
                    "HARD ASSERT: Error message should contain expected text");
            log.info("[Thread-{}] ✓ HARD ASSERT PASSED: Error message validation", threadId);


            Assert.assertFalse(actualError.isEmpty(),
                    "HARD ASSERT: Error message should not be empty");
            log.info("[Thread-{}] ✓ HARD ASSERT PASSED: Error message is not empty", threadId);


            String currentUrl = DriverManager.getDriver().getCurrentUrl();
            Assert.assertTrue(currentUrl.contains("saucedemo.com"),
                    "HARD ASSERT: Should remain on login page");
            log.info("[Thread-{}] ✓ HARD ASSERT PASSED: Still on login page", threadId);


            Assert.assertFalse(currentUrl.contains("inventory"),
                    "HARD ASSERT: Should NOT navigate to inventory page");
            log.info("[Thread-{}] ✓ HARD ASSERT PASSED: Not on inventory page", threadId);


            log.info("[Thread-{}] ✓ ALL HARD ASSERTIONS PASSED", threadId);
        } catch (AssertionError e) {
            log.error("[Thread-{}] ✗ HARD ASSERTION FAILED: {}", threadId, e.getMessage());
            throw e;
        }
    }


    @DataProvider(name = "loginCredentials", parallel = true)
    public Object[][] loginCredentials() {
        return TestUtils.getTestData("src/test/resources/data/login-test-data.xlsx", "Sheet1");
    }


    @Test(priority = 3, dataProvider = "loginCredentials",
            description = "Data-driven login test using SOFT ASSERTIONS")
    public void testDataDriven(String username, String password, String expectedResult) {
        long threadId = Thread.currentThread().getId();
        log.info("[Thread-{}] === Starting Data-Driven Login Test with SOFT ASSERTIONS ===", threadId);
        log.info("[Thread-{}] Username: {}", threadId, username);
        log.info("[Thread-{}] Password: {}", threadId, password);
        log.info("[Thread-{}] Expected Result: {}", threadId, expectedResult);


        SoftAssert softAssert = new SoftAssert();
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.login(username, password);


        if ("success".equalsIgnoreCase(expectedResult)) {
            log.info("[Thread-{}] Expected: Successful login", threadId);
            try {
                Thread.sleep(2000);
                String currentUrl = DriverManager.getDriver().getCurrentUrl();
                log.info("[Thread-{}] Current URL: {}", threadId, currentUrl);


                softAssert.assertTrue(currentUrl.contains("inventory"),
                        "SOFT ASSERT 1: Should navigate to inventory page after successful login");
                log.info("[Thread-{}] ✓ SOFT ASSERT 1 checked: URL contains 'inventory'", threadId);


                softAssert.assertFalse(currentUrl.contains("/login"),
                        "SOFT ASSERT 2: Should not be on login page");
                log.info("[Thread-{}] ✓ SOFT ASSERT 2 checked: Not on login page", threadId);


                String pageTitle = DriverManager.getDriver().getTitle();
                softAssert.assertTrue(pageTitle.contains("Swag Labs"),
                        "SOFT ASSERT 3: Page title should contain 'Swag Labs'");
                log.info("[Thread-{}] ✓ SOFT ASSERT 3 checked: Page title correct", threadId);


                softAssert.assertAll();
                log.info("[Thread-{}] ✓ ALL SOFT ASSERTIONS PASSED for successful login", threadId);

                DriverManager.getDriver().get(config.getProperty("baseUrl"));
                log.info("[Thread-{}] Session cleared, navigated back to login page", threadId);
            } catch (AssertionError e) {
                log.error("[Thread-{}] ✗ SOFT ASSERTIONS FAILED: {}", threadId, e.getMessage());
                log.error("[Thread-{}] Current URL: {}", threadId, DriverManager.getDriver().getCurrentUrl());
                throw e;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("[Thread-{}] Thread was interrupted", threadId, e);
            }
        } else if ("failure".equalsIgnoreCase(expectedResult)) {
            log.info("[Thread-{}] Expected: Failed login with error message", threadId);
            try {
                String actualError = loginPage.getFailedLoginErrorMessage();
                log.info("[Thread-{}] Actual error message: {}", threadId, actualError);


                softAssert.assertFalse(actualError.isEmpty(),
                        "SOFT ASSERT 1: Error message should be displayed for failed login");
                log.info("[Thread-{}] ✓ SOFT ASSERT 1 checked: Error message not empty", threadId);


                String currentUrl = DriverManager.getDriver().getCurrentUrl();
                softAssert.assertFalse(currentUrl.contains("inventory"),
                        "SOFT ASSERT 2: Should not navigate to inventory on failed login");
                log.info("[Thread-{}] ✓ SOFT ASSERT 2 checked: Still on login page", threadId);


                softAssert.assertTrue(actualError.length() > 10,
                        "SOFT ASSERT 3: Error message should be meaningful (length > 10)");
                log.info("[Thread-{}] ✓ SOFT ASSERT 3 checked: Error message is meaningful", threadId);


                softAssert.assertAll();
                log.info("[Thread-{}] ✓ ALL SOFT ASSERTIONS PASSED for failed login", threadId);
            } catch (AssertionError e) {
                log.error("[Thread-{}] ✗ SOFT ASSERTIONS FAILED: {}", threadId, e.getMessage());
                log.error("[Thread-{}] Current URL: {}", threadId, DriverManager.getDriver().getCurrentUrl());
                throw e;
            }
        }


        log.info("[Thread-{}] === Test Completed for user: {} ===\n", threadId, username);
    }
}