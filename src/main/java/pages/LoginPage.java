package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import core.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Properties;

public class LoginPage extends BasePage {

    private static final Logger log =
            LogManager.getLogger(LoginPage.class);

    @FindBy(id = "user-name")
    private WebElement usernameInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorAlert;

    public LoginPage(WebDriver driver) {

        super(driver);
    }

    public void login(String username, String password) {

        log.info("Logging in with username: {}", username);

        usernameInput.sendKeys(username);

        log.info("User Berhasil Menginput Username");

        passwordInput.sendKeys(password);

        log.info("User Berhasil Menginput Password");

        loginButton.click();

        log.info("User Mengklik Button");
    }

    public String getFailedLoginErrorMessage() {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(
                ExpectedConditions.visibilityOf(errorAlert)
        );

        return errorAlert.getText().trim();
    }

    public boolean isErrorMessageDisplayed(Properties config) {

        String expectedErrorMessage =
                config.getProperty("errorMessage");

        String actualErrorMessage =
                this.getFailedLoginErrorMessage();

        return actualErrorMessage.contains(expectedErrorMessage);
    }

    // VALIDASI LOGIN BERHASIL
    public boolean isUserLoggedInSuccessfully() {

        return driver.getCurrentUrl()
                .contains("inventory");
    }

    // MENGAMBIL URL SAAT INI
    public String getCurrentUrl() {

        return driver.getCurrentUrl();
    }
}