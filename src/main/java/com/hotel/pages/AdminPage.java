package com.hotel.pages;

import com.hotel.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** Admin login (/admin) and the rooms administration (/admin/rooms) with the create-room form. */
public class AdminPage extends BasePage {

    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN = By.id("doLogin");
    private static final By ROOM_ROWS = By.cssSelector("[data-testid='roomlisting']");
    private static final By NAV_LINKS = By.cssSelector("nav a, .navbar a");
    private static final By LOGOUT = By.xpath("//button[normalize-space()='Logout']");
    private static final By ROOM_NAME = By.id("roomName");
    private static final By ROOM_TYPE = By.id("type");
    private static final By ROOM_ACCESSIBLE = By.id("accessible");
    private static final By ROOM_PRICE = By.id("roomPrice");
    private static final By CREATE = By.id("createRoom");

    public AdminPage(WebDriver driver) {
        super(driver);
    }

    public AdminPage openLogin() {
        driver.get(ConfigReader.baseUrl() + "/admin");
        waitForVisible(LOGIN);
        return this;
    }

    /** Waits for the login form after arriving at /admin through a link rather than openLogin(). */
    public AdminPage waitForLogin() {
        waitForVisible(LOGIN);
        return this;
    }

    public boolean isLoginDisplayed() {
        return !driver.findElements(LOGIN).isEmpty() && driver.findElement(LOGIN).isDisplayed();
    }

    /** Submits the login form; the caller decides whether to expect the rooms page or the login page. */
    public AdminPage login(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN);
        return this;
    }

    public AdminPage loginExpectingRooms(String username, String password) {
        login(username, password);
        return waitForRooms();
    }

    public AdminPage waitForRooms() {
        wait.until(ExpectedConditions.urlContains("/admin/rooms"));
        waitForVisible(ROOM_NAME);
        waitForAll(ROOM_ROWS); // the room list loads asynchronously
        return this;
    }

    public boolean isOnRooms() {
        return driver.getCurrentUrl().contains("/admin/rooms") && isVisible(ROOM_NAME);
    }

    public int roomCount() {
        return driver.findElements(ROOM_ROWS).size();
    }

    /** Each administered room as its row text, e.g. "101 Single true 100 TV, WiFi, Safe". */
    public List<String> roomRows() {
        return driver.findElements(ROOM_ROWS).stream().map(e -> e.getText().replaceAll("\\s+", " ").trim()).toList();
    }

    public List<String> navLinks() {
        return driver.findElements(NAV_LINKS).stream().map(e -> e.getText().trim()).filter(t -> !t.isEmpty()).toList();
    }

    /** Fills the create-room form and submits it; the new row appears when the API call completes. */
    public AdminPage createRoom(String number, String type, boolean accessible, int price, List<String> features) {
        type(ROOM_NAME, number);
        new Select(waitForVisible(ROOM_TYPE)).selectByVisibleText(type);
        new Select(waitForVisible(ROOM_ACCESSIBLE)).selectByVisibleText(String.valueOf(accessible));
        type(ROOM_PRICE, String.valueOf(price));
        for (String feature : features) {
            WebElement box = driver.findElement(By.id(feature.toLowerCase() + "Checkbox"));
            if (!box.isSelected()) {
                box.click();
            }
        }
        int before = roomCount();
        click(CREATE);
        waitUntil(d -> roomCount() > before);
        return this;
    }

    /** Logout sends the administrator to the public front page (room cards), not back to the login form. */
    public HomePage logout() {
        click(LOGOUT);
        return new HomePage(driver).waitForLoad();
    }

    private boolean isVisible(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }
}
