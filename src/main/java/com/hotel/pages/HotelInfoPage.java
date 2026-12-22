package com.hotel.pages;

import com.hotel.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.Map;

/** Front-page location and footer, the contact form's thank-you, and the admin Branding, Report and Messages pages. */
public class HotelInfoPage extends BasePage {

    private static final By LOCATION = By.id("location");
    private static final By LOCATION_HEADINGS = By.cssSelector("#location h2, #location h3, #location h4, #location h5");
    private static final By FOOTER_LINKS = By.cssSelector("footer a");
    private static final By ROOM_TYPE = By.id("type");
    private static final By REPORT_LABEL = By.cssSelector(".rbc-toolbar-label");
    private static final By REPORT_NEXT = By.xpath("//button[normalize-space()='Next']");
    private static final By MESSAGE_ROWS = By.cssSelector("[id^='message'].detail");
    private static final Map<String, String> ADMIN_PATHS = Map.of(
            "Rooms", "/admin/rooms", "Report", "/admin/report", "Branding", "/admin/branding", "Messages", "/admin/message");

    public HotelInfoPage(WebDriver driver) {
        super(driver);
    }

    public HotelInfoPage openFrontPage() {
        driver.get(ConfigReader.baseUrl() + "/");
        waitForVisible(LOCATION);
        return this;
    }

    public List<String> locationHeadings() {
        scrollIntoView(waitForVisible(LOCATION));
        return waitForAll(LOCATION_HEADINGS).stream().map(e -> e.getText().trim()).toList();
    }

    public String locationText() {
        WebElement section = waitForVisible(LOCATION);
        scrollIntoView(section);
        return section.getText();
    }

    public List<String> footerLinks() {
        scrollIntoView(waitForVisible(By.tagName("footer")));
        return waitForAll(FOOTER_LINKS).stream().map(e -> e.getText().trim()).toList();
    }

    /** Opens an admin page by its menu name; the admin must already be logged in. */
    public HotelInfoPage openAdminPage(String name) {
        String path = ADMIN_PATHS.get(name);
        if (path == null) {
            throw new IllegalArgumentException("Unknown admin page: " + name);
        }
        driver.get(ConfigReader.baseUrl() + path);
        waitUntil(ExpectedConditions.urlContains(path));
        return this;
    }

    /** The value of a Branding page field, waiting for the form to be filled from the API. */
    public String brandingValue(String id) {
        By field = By.id(id);
        waitUntil(d -> !d.findElement(field).getDomProperty("value").isBlank());
        return driver.findElement(field).getDomProperty("value").trim();
    }

    public List<String> roomTypes() {
        return new Select(waitForVisible(ROOM_TYPE)).getOptions().stream().map(o -> o.getText().trim()).toList();
    }

    public String reportMonth() {
        return text(REPORT_LABEL);
    }

    public HotelInfoPage nextReportMonth() {
        String before = reportMonth();
        click(REPORT_NEXT);
        waitUntil(d -> !d.findElement(REPORT_LABEL).getText().trim().equals(before));
        return this;
    }

    /** Fills and sends the front-page contact form, then waits for the thank-you. */
    public HotelInfoPage sendContactMessage(String name, String email, String phone, String subject, String message) {
        WebElement nameField = waitForVisible(By.id("name"));
        scrollIntoView(nameField);
        type(By.id("name"), name);
        type(By.id("email"), email);
        type(By.id("phone"), phone);
        type(By.id("subject"), subject);
        type(By.id("description"), message);
        // A JavaScript click, as on the existing contact form: the room cards' carousel can sit over the button.
        WebElement submit = waitForVisible(By.xpath("//button[normalize-space()='Submit']"));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", submit);
        waitUntil(d -> d.findElement(By.tagName("body")).getText().contains("Thanks for getting in touch"));
        return this;
    }

    public List<String> inboxRows() {
        return waitForAll(MESSAGE_ROWS).stream().map(e -> e.getText().replaceAll("\\s+", " ").trim()).toList();
    }
}
