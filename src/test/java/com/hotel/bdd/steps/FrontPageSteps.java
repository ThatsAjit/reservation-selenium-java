package com.hotel.bdd.steps;

import com.hotel.bdd.context.ScenarioContext;
import com.hotel.pages.AdminPage;
import com.hotel.pages.HomePage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;

import java.time.LocalDate;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/** The front page: branding, navigation bar, room card details and the availability search. */
public class FrontPageSteps {

    private final ScenarioContext ctx;

    public FrontPageSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I click Check Availability")
    public void iClickCheckAvailability() {
        ctx.home().checkAvailability();
    }

    @When("I follow the {string} navigation link")
    public void iFollowTheNavigationLink(String text) {
        ctx.home().followNavLink(text);
    }

    @Then("the page heading welcomes me to {string}")
    public void thePageHeadingWelcomesMeTo(String hotel) {
        assertEquals(ctx.home().heroHeading(), "Welcome to " + hotel, "Hero heading");
    }

    @Then("the navigation brand shows {string}")
    public void theNavigationBrandShows(String hotel) {
        assertEquals(ctx.home().brandName(), hotel, "Navigation brand");
    }

    @Then("the navigation bar offers:")
    public void theNavigationBarOffers(List<String> expected) {
        List<String> links = ctx.home().navLinks();
        for (String link : expected) {
            assertTrue(links.contains(link), link + " in " + links);
        }
    }

    @Then("every room card shows a room type, a description and at least {int} feature(s)")
    public void everyRoomCardShowsTypeDescriptionAndFeatures(int minFeatures) {
        HomePage home = ctx.home();
        for (WebElement card : home.roomCards()) {
            assertFalse(home.cardType(card).isEmpty(), "Room type on card: " + card.getText());
            assertFalse(home.cardDescription(card).isEmpty(), "Description on card: " + home.cardType(card));
            assertTrue(home.cardFeatureCount(card) >= minFeatures, "Features on card " + home.cardType(card) + ": " + home.cardFeatureCount(card));
        }
    }

    @Then("every room card prices the room in pounds per night")
    public void everyRoomCardPricesTheRoomInPoundsPerNight() {
        HomePage home = ctx.home();
        for (WebElement card : home.roomCards()) {
            String price = home.cardPrice(card);
            assertTrue(price.matches("£\\d+ per night"), "Price on card " + home.cardType(card) + ": " + price);
        }
    }

    @Then("every Book now link has check-in today and check-out tomorrow")
    public void everyBookNowLinkHasCheckInTodayAndCheckOutTomorrow() {
        String expected = "?checkin=" + LocalDate.now() + "&checkout=" + LocalDate.now().plusDays(1);
        for (String href : ctx.home().bookNowLinks()) {
            assertTrue(href.endsWith(expected), href + " ends with " + expected);
        }
    }

    @Then("I am on the admin login")
    public void iAmOnTheAdminLogin() {
        AdminPage admin = new AdminPage(ctx.driver());
        ctx.setAdmin(admin);
        assertTrue(admin.waitForLogin().isLoginDisplayed(), "Admin login form is shown");
    }
}
