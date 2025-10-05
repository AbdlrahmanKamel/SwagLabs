package POM;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

public class HomePage {

    private final WebDriver driver;
    private final By backpackAddToCart = By.xpath("//div[text()='Sauce Labs Backpack']/ancestor::div[@class='inventory_item']//button");
    private final By onesieAddToCart = By.xpath("//div[text()='Sauce Labs Onesie']/ancestor::div[@class='inventory_item']//button");
    private final By viewCart = By.cssSelector("#shopping_cart_container a");
    private final By cartItems = By.className("inventory_item_name");
    private final By backpackRemove = By.xpath("//div[@class='cart_item' and .//div[text()='Sauce Labs Backpack']]//button[text()='Remove']");
    private final By onesieRemove = By.xpath("//div[@class='cart_item' and .//div[text()='Sauce Labs Onesie']]//button[text()='Remove']");

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    public void addItemToCart(String itemName) {
        WebElement addButton = driver.findElement(By.xpath("//div[text()='" + itemName + "']/ancestor::div[@class='inventory_item']//button"));
        addButton.click();
    }

    public void viewCart() {
        driver.findElement(viewCart).click();
    }

    public boolean isAddButtonVisibleForItem(String itemName) {
        WebElement addButton = driver.findElement(By.xpath("//div[text()='" + itemName + "']/ancestor::div[@class='inventory_item']//button"));
        return addButton.getText().equalsIgnoreCase("Add to cart");
    }

    public void removeItemFromCart(String itemName) {
        WebElement removeButton = driver.findElement(By.xpath("//div[text()='" + itemName + "']/ancestor::div[@class='cart_item']//button"));
        removeButton.click();
    }

    public void goBackToHome() {
        driver.findElement(By.partialLinkText("Continue Shopping")).click();
    }


    public List<String> getAllCartItemNames() {
        List<WebElement> items = driver.findElements(cartItems);
        return items.stream().map(WebElement::getText).collect(Collectors.toList());
    }


}
