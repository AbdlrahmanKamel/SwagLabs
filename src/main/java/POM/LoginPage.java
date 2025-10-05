package POM;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;

public class LoginPage {

    public final By loginButton = By.id("login-button");
    public final By credentialsError = By.xpath("//h3[@data-test='error']");
    private final WebDriver driver;
    private final By userNameField = By.id("user-name");
    public final By passwordField = By.id("password");


    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void login(String username, String password) {
        driver.findElement(userNameField).sendKeys(username);
        driver.findElement(passwordField).sendKeys(password, Keys.ENTER);
    }

    public void clickLoginButton() {
        driver.findElement(loginButton).click();
    }


}
