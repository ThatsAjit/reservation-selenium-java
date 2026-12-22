package com.hotel.bdd.steps;

import com.hotel.bdd.context.ScenarioContext;
import com.hotel.pages.HotelInfoPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Location section, footer, branding consistency, room types, report calendar and the contact-to-inbox round trip. */
public class HotelInfoSteps {

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
    private static final String GUEST = "Portfolio Guest";

    private final ScenarioContext ctx;
    private String subject;

    public HotelInfoSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    private HotelInfoPage info() {
        return new HotelInfoPage(ctx.driver());
    }

    @When("I open the {string} admin page")
    public void iOpenTheAdminPage(String name) {
        info().openAdminPage(name);
    }

    @When("I move the report calendar to the next month")
    public void iMoveTheReportCalendarToTheNextMonth() {
        info().nextReportMonth();
    }

    @When("I send a contact message with a unique subject")
    public void iSendAContactMessageWithAUniqueSubject() {
        subject = "Portfolio check " + System.currentTimeMillis();
        info().sendContactMessage(GUEST, "guest@example.com", "01234567890", subject,
                "Is the Suite available for a quiet weekend in spring?");
    }

    @Then("the location section has the headings:")
    public void theLocationSectionHasTheHeadings(List<String> expected) {
        assertEquals(info().locationHeadings(), expected, "Location headings");
    }

    @Then("the footer links include:")
    public void theFooterLinksInclude(List<String> expected) {
        List<String> links = info().footerLinks();
        assertTrue(links.containsAll(expected), "Footer links " + links);
    }

    @Then("the front page location section shows the branding phone, email and post code")
    public void theFrontPageLocationSectionShowsTheBrandingPhoneEmailAndPostCode() {
        HotelInfoPage info = info();
        List<String> values = List.of(info.brandingValue("contactPhone"), info.brandingValue("contactEmail"), info.brandingValue("postCode"));
        String location = info.openFrontPage().locationText();
        for (String value : values) {
            assertTrue(location.contains(value), "Front page lacks branding value '" + value + "':\n" + location);
        }
    }

    @Then("the room type dropdown offers:")
    public void theRoomTypeDropdownOffers(List<String> expected) {
        assertEquals(info().roomTypes(), expected, "Room types");
    }

    @Then("the report calendar shows the current month")
    public void theReportCalendarShowsTheCurrentMonth() {
        assertEquals(info().reportMonth(), LocalDate.now().format(MONTH), "Report month");
    }

    @Then("the report calendar shows next month")
    public void theReportCalendarShowsNextMonth() {
        assertEquals(info().reportMonth(), LocalDate.now().plusMonths(1).format(MONTH), "Report month");
    }

    @Then("the inbox lists my message with my name and subject")
    public void theInboxListsMyMessageWithMyNameAndSubject() {
        List<String> rows = info().inboxRows();
        assertTrue(rows.stream().anyMatch(r -> r.contains(GUEST) && r.contains(subject)),
                "No inbox row for " + GUEST + " / " + subject + " in " + rows);
    }
}
