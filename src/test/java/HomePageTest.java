import POM.HomePage;
import POM.LoginPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.*;
import utils.JsonFileManager;

import java.util.Arrays;
import java.util.List;

public class HomePageTest {

    LoginPage loginPage;
    HomePage homePage;
    WebDriver driver;
    JsonFileManager jsonFileManager;
    ConfigLoader configLoader = new ConfigLoader("src/main/resources/Data/Config.properties");

    @BeforeTest
    public void setUpLogin() {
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
        homePage = new HomePage(driver);
        jsonFileManager = new JsonFileManager("src/main/resources/Data/data.json");
        loginPage.login(jsonFileManager.getValue("username"), jsonFileManager.getValue("password"));
        Assert.assertTrue(driver.findElement(By.className("product_label")).getText().contains("Products"));
    }

    @AfterTest
    public void tearDown() {
        driver.quit();
    }

    @BeforeMethod
    public void clearCartBeforeEachTest() {
        driver.get("https://www.saucedemo.com/v1/cart.html");
        List<WebElement> removeButtons = driver.findElements(By.xpath("//button[normalize-space()='REMOVE']"));
        for (WebElement btn : removeButtons) {
            btn.click();
        }
        driver.get("https://www.saucedemo.com/v1/inventory.html");
    }

    @DataProvider(name = "cartItemsList")
    public Object[][] provideCartItemsList() {
        return new Object[][]{{new String[]{"Sauce Labs Backpack", "Sauce Labs Onesie"}}, {new String[]{"Sauce Labs Bike Light"}}};
    }

    @Test(dataProvider = "cartItemsList")
    public void verifyCartItemsMatchAddedItems(String[] itemsToAdd) {

        for (String item : itemsToAdd) {
            homePage.addItemToCart(item);
        }

        homePage.viewCart();

        List<String> cartItems = homePage.getAllCartItemNames();
        List<String> expectedItems = Arrays.asList(itemsToAdd);

        Assert.assertEqualsNoOrder(cartItems.toArray(), expectedItems.toArray(), "Items in the cart do not match the ones added.");
    }

    @Test(dataProvider = "cartItemsList")
    public void verifyItemsRemovalFromCartReflectsOnHome(String[] itemsToAdd) {

        for (String item : itemsToAdd) {
            homePage.addItemToCart(item);
        }

        homePage.viewCart();

        for (String item : itemsToAdd) {
            homePage.removeItemFromCart(item);
        }

        homePage.goBackToHome();
        for (String item : itemsToAdd) {
            Assert.assertTrue(homePage.isAddButtonVisibleForItem(item), "Item '" + item + "' should be available to add again on the home page.");
        }
    }


}
