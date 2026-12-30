# Hotel Reservation UI Automation (Selenium + Java, Cucumber BDD)

Selenium 4 / Cucumber-JVM / TestNG framework for the public Restful Booker Platform demo, the
"Shady Meadows B&B" hotel booking site:
[automationintesting.online](https://automationintesting.online/). Covers the room listing, the
room booking page (calendar, price summary, guest details, confirmation, validation), the contact
form and the admin area (login, room list, creating a room, logout).

The admin account (admin / password) is the platform's published demo login and is kept in
`config.properties` (`demo.username`, `demo.password`, overridable by `DEMO_USERNAME` /
`DEMO_PASSWORD`). It is not a secret.

Scenarios are written in Gherkin under `src/test/resources/features`. Step definitions drive Page
Objects, and a per-scenario `ScenarioContext` (injected by PicoContainer) carries state, including
the stay dates chosen for the booking. Every scenario starts a fresh browser.

A matching Playwright + C# (Reqnroll BDD) framework lives in the separate `reservation-playwright-dotnet` repository.

Notes:

- The demo is shared and resets regularly; other people create rooms and bookings at the same time.
  Scenarios therefore book the first listed room for a stay 120 to 270 days ahead (the offset moves
  with the clock), create rooms with a unique number, and never assume particular room names.
- Admin Logout sends the administrator to the public front page, not back to the login form.
- The contact form's Submit button sits at the bottom of a long page under a fixed navbar, so it is
  clicked through JavaScript.

## Features and scenarios (35)

| Feature (tag) | Scenario |
|---|---|
| rooms (`@rooms`) | The home page lists rooms with a nightly price and a booking link |
| rooms | The Book now link carries check-in and check-out dates |
| booking (`@booking`) | The booking page shows the room, the calendar and the price summary |
| booking | Reserving with guest details confirms the booking for the chosen dates |
| booking | Reserving without guest details shows validation errors |
| booking | Cancelling the reservation form returns to the calendar |
| contact (`@contact`) | Submitting the contact form thanks the sender |
| contact | Submitting an empty contact form shows validation errors |
| admin (`@admin`) | Admin login opens the rooms administration |
| admin | Admin login with a wrong password stays on the login page |
| admin | Creating a room adds it to the list |
| admin | Logging out returns to the front page |
| frontpage (`@frontpage`) | The page is branded with the hotel name |
| frontpage | The navigation bar links to every section and the admin area |
| frontpage | Every room card shows its type, description, features and a nightly price in pounds |
| frontpage | The default availability search is a one-night stay from today |
| frontpage | Checking availability for the default dates keeps every room bookable |
| frontpage | The Admin link opens the admin login |
| hotel-info (`@hotelinfo`) | The location section lists the hotel's contact details and directions |
| hotel-info | The footer links to every section and the admin panel |
| hotel-info | The front page shows the contact details set on the branding page |
| hotel-info | The room form offers five room types |
| hotel-info | The report calendar opens on the current month and moves a month at a time |
| hotel-info | A message sent from the front page reaches the admin inbox |
| validation (`@validation`) | A contact phone number that is too short is rejected |
| validation | A contact phone number that is too long is rejected |
| validation | A contact subject that is too short is rejected |
| validation | A contact message that is too short is rejected |
| validation | A contact e-mail that is not an address is rejected |
| validation | A contact message without a name is rejected |
| validation | A guest first name that is too short is rejected |
| validation | A guest last name that is too short is rejected |
| validation | A guest phone number that is too short is rejected |
| validation | A guest e-mail that is not an address is rejected |
| validation | A reservation without an e-mail and phone number is rejected |

## Running

Requirements: JDK 17 or newer, Maven 3.9, Chrome (default), Edge or Firefox.
Selenium Manager downloads the matching driver automatically.

```powershell
mvn test
```

Run one feature by tag:

```powershell
mvn test "-Dcucumber.filter.tags=@booking"
```

| Property | Env var | Default |
|---|---|---|
| `browser` | `BROWSER` | `chrome` (`edge`, `firefox`) |
| `headless` | `HEADLESS` | `true` |
| `base.url` | `BASE_URL` | `https://automationintesting.online` |
| `demo.username` / `demo.password` | `DEMO_USERNAME` / `DEMO_PASSWORD` | the published admin login |
| `cucumber.filter.tags` | | all scenarios |

Reports: `target/cucumber-reports/cucumber.html` (failed scenarios include a screenshot) and
`target/cucumber-reports/cucumber.json`.

## Continuous integration

`.github/workflows/ui-tests.yml` runs the suite headless on Chrome for every push and pull request to `main` and uploads the Cucumber report.

## Layout

```
pom.xml
src/main/java/com/hotel/
  config/ConfigReader.java          settings with property/env overrides
  driver/DriverFactory.java         thread-safe WebDriver per scenario
  pages/                            BasePage, HomePage, BookingPage, AdminPage
src/test/java/com/hotel/bdd/
  runners/TestRunner.java           Cucumber + TestNG entry point, report plugins
  hooks/Hooks.java                  browser per scenario, screenshot on failure
  context/ScenarioContext.java      state shared between steps (pages, stay dates, new room)
  steps/                            GuestSteps, AdminSteps, FrontPageSteps
src/test/resources/
  features/                         rooms, booking, contact, admin, frontpage
  config.properties
```
