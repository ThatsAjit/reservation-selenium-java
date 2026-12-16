package com.hotel.pages;

import com.hotel.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.Map;

/** Shady Meadows B&B front page: room cards, availability check and the contact form. */
public class HomePage extends BasePage {

    private static final By ROOM_CARDS = By.cssSelector(".room-card");
    private static final By HERO_HEADING = By.cssSelector("h1");
    private static final By NAV_BRAND = By.cssSelector("a.navbar-brand");
    private static final By NAV_LINKS = By.cssSelector("nav a.nav-link");
    private static final By CHECK_AVAILABILITY = By.xpath("//button[normalize-space()='Check Availability']");
    private static final By CARD_TYPE = By.cssSelector(".card-title");
    private static final By CARD_DESCRIPTION = By.cssSelector("p.card-text");
    private static final By CARD_FEATURES = By.cssSelector(".badge");
    private static final By CARD_PRICE = By.cssSelector(".card-footer .fw-bold");
    private static final By BOOK_NOW = By.xpath(".//a[normalize-space()='Book now']");
    private static final By CONTACT_NAME = By.id("name");
    private static final By CONTACT_EMAIL = By.id("email");
    private static final By CONTACT_PHONE = By.id("phone");
    private static final By CONTACT_SUBJECT = By.id("subject");
    private static final By CONTACT_MESSAGE = By.id("description");
    private static final By CONTACT_SUBMIT = By.xpath("//button[normalize-space()='Submit']");
    private static final By CONTACT_ERRORS = By.cssSelector("#contact .alert-danger, .alert-danger");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(ConfigReader.baseUrl() + "/");
        return waitForLoad();
    }

    public HomePage waitForLoad() {
        waitForAll(ROOM_CARDS);
        return this;
    }

    public boolean isDisplayed() {
        return !driver.findElements(ROOM_CARDS).isEmpty();
    }

    public List<WebElement> roomCards() {
        return driver.findElements(ROOM_CARDS);
    }

    public int roomCount() {
        return roomCards().size();
    }

    /** True when the card shows a "per night" price and a Book now link. */
    public boolean cardHasPriceAndLink(WebElement card) {
        return card.getText().contains("per night") && !card.findElements(BOOK_NOW).isEmpty();
    }

    public List<String> bookNowLinks() {
        return roomCards().stream().map(c -> c.findElement(BOOK_NOW).getAttribute("href")).toList();
    }

    /** The room id from the first card's Book now link, e.g. 3 from /reservation/3?checkin=... */
    public String firstRoomId() {
        String href = bookNowLinks().get(0);
        return href.replaceAll(".*/reservation/(\\d+).*", "$1");
    }

    public BookingPage openBooking(String roomId, String checkin, String checkout) {
        driver.get(ConfigReader.baseUrl() + "/reservation/" + roomId + "?checkin=" + checkin + "&checkout=" + checkout);
        return new BookingPage(driver).waitForLoad();
    }

    /** Keys: name, e-mail, phone, subject, message. Only the keys present are filled. */
    public HomePage fillContactForm(Map<String, String> form) {
        if (form.containsKey("name")) {
            type(CONTACT_NAME, form.get("name"));
        }
        if (form.containsKey("e-mail")) {
            type(CONTACT_EMAIL, form.get("e-mail"));
        }
        if (form.containsKey("phone")) {
            type(CONTACT_PHONE, form.get("phone"));
        }
        if (form.containsKey("subject")) {
            type(CONTACT_SUBJECT, form.get("subject"));
        }
        if (form.containsKey("message")) {
            type(CONTACT_MESSAGE, form.get("message"));
        }
        return this;
    }

    /** The button sits at the bottom of a long page under a fixed navbar, so it is clicked through JavaScript. */
    public HomePage submitContactForm() {
        WebElement button = waitForVisible(CONTACT_SUBMIT);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
        return this;
    }

    /** Lines of the red validation box under the contact form. */
    public List<String> contactErrors() {
        waitForVisible(CONTACT_ERRORS);
        return List.of(driver.findElement(CONTACT_ERRORS).getText().split("\\R"));
    }

    public boolean pageContains(String text) {
        return driver.findElement(By.tagName("body")).getText().contains(text);
    }

    public void waitForText(String text) {
        waitUntil(d -> pageContains(text));
    }

    /** The hero heading, "Welcome to <hotel name>". */
    public String heroHeading() {
        return text(HERO_HEADING);
    }

    /** The hotel name in the navigation bar brand link. */
    public String brandName() {
        return driver.findElement(NAV_BRAND).getDomProperty("textContent").trim();
    }

    /** Navigation bar link texts; read through textContent so a collapsed menu still reports them. */
    public List<String> navLinks() {
        return driver.findElements(NAV_LINKS).stream()
                .map(e -> e.getDomProperty("textContent").trim())
                .filter(t -> !t.isEmpty())
                .toList();
    }

    /** Clicks a navigation bar link by its text, through JavaScript because the menu may be collapsed. */
    public void followNavLink(String text) {
        WebElement link = driver.findElements(NAV_LINKS).stream()
                .filter(e -> text.equals(e.getDomProperty("textContent").trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No navigation link " + text + " in " + navLinks()));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
    }

    public String cardType(WebElement card) {
        return card.findElement(CARD_TYPE).getText().trim();
    }

    public String cardDescription(WebElement card) {
        return card.findElement(CARD_DESCRIPTION).getText().trim();
    }

    public int cardFeatureCount(WebElement card) {
        return card.findElements(CARD_FEATURES).size();
    }

    /** The footer price text, e.g. "£100 per night". */
    public String cardPrice(WebElement card) {
        return card.findElement(CARD_PRICE).getText().replaceAll("\\s+", " ").trim();
    }

    /** Re-queries the rooms for the dates in the availability form and waits for the list to render again. */
    public HomePage checkAvailability() {
        // The button sits under the sticky navigation when scrolled, so a native click is intercepted.
        WebElement button = waitForVisible(CHECK_AVAILABILITY);
        scrollIntoView(button);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
        waitForAll(ROOM_CARDS);
        return this;
    }
}
