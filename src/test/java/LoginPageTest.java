import POM.LoginPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.*;
import utils.ExcelFileManager;
import utils.JsonFileManager;

public class LoginPageTest {
    ExcelFileManager excelFileManager = new ExcelFileManager("src/main/resources/Data/TestExcel.xlsx");
    JsonFileManager jsonFileManager = new JsonFileManager("src/main/resources/Data/data.json");
    LoginPage loginPage;
    WebDriver driver;

    ConfigLoader configLoader = new ConfigLoader("src/main/resources/Data/Config.properties");


    @BeforeTest
    public void setUpChrome() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-password-generation");
        options.addArguments("--disable-save-password-bubble");
        options.addArguments("--disable-features=PasswordLeakDetection,PasswordManagerOnboarding");
        options.addArguments("--incognito");
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.get(configLoader.getValue("URL"));
        loginPage = new LoginPage(driver);
    }

    @AfterTest
    public void tearDown() {
        driver.quit();
    }

    @AfterMethod
    public void tearDownTest() {
        driver.get(configLoader.getValue("URL"));
    }

    @DataProvider(name = "Wrong Credentials")
    public Object[][] getData() {
        excelFileManager.moveToSheet("Wrong Credentials");
        return excelFileManager.convertToDataProvider();
    }

    @Test(priority = 4)
    public void verifyLoginOperation() {
        loginPage.login(jsonFileManager.getValue("username"), jsonFileManager.getValue("password"));
        Assert.assertTrue(driver.findElement(By.className("product_label")).getText().contains("Products"));
    }

    @Test(priority = 1, dataProvider = "Wrong Credentials")
    public void loginWithWrongCredentials(String user, String pass) {
        excelFileManager.moveToSheet("Wrong Credentials");
        loginPage.login(user, pass);
        Assert.assertTrue(driver.findElement(loginPage.credentialsError).getText().contains("Username and password do not match any user in this service"));
    }

    @Test(priority = 0)
    public void verifyLoginButton() {
        loginPage.clickLoginButton();
        Assert.assertTrue(driver.findElement(By.xpath("//h3[@data-test='error']")).getText().contains("Username is required"));
    }

    @Test(priority = 2)
    public void verifyLoginOfLockedOutUser() {
        loginPage.login(jsonFileManager.getValue("locked out user"), jsonFileManager.getValue("password"));
        Assert.assertTrue(driver.findElement(By.xpath("//h3[@data-test='error']")).getText().contains("user has been locked out"));
    }

    @Test(priority = 3)
    public void verifyPasswordFieldRetainsValueAfterNavigationBack() {
        loginPage.login(jsonFileManager.getValue("username"), jsonFileManager.getValue("password"));
        Assert.assertTrue(driver.findElement(By.className("product_label")).getText().contains("Products"));
        driver.navigate().back();
        String passwordValue = driver.findElement(loginPage.passwordField).getAttribute("value");
        Assert.assertTrue(passwordValue == null || passwordValue.isEmpty(), "Password field should be empty after navigating back");
    }


}
