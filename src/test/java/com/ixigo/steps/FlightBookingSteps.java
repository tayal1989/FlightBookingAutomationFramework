package com.ixigo.steps;

import com.ixigo.factory.DriverFactory;
import com.ixigo.pages.BookingPage;
import com.ixigo.pages.HomePage;
import com.ixigo.pages.PaymentPage;
import com.ixigo.pages.SearchResultsPage;
import com.ixigo.utils.ConfigReader;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import java.util.Properties;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FlightBookingSteps {

    private HomePage homePage = new HomePage(DriverFactory.getDriver());
    private SearchResultsPage searchResultsPage;
    private BookingPage bookingPage;
    private PaymentPage paymentPage;
    private ConfigReader configReader = new ConfigReader();
    private Properties prop = configReader.init_prop();
    
    private static final Logger logger = LogManager.getLogger(FlightBookingSteps.class);

    @Given("User is on the flight booking home page")
    public void user_is_on_the_flight_booking_home_page() {
        String url = prop.getProperty("url");
        logger.info("Navigating to URL: " + url);
        DriverFactory.getDriver().get(url);
        
        // Additional positive validation to check Title
        String pageTitle = DriverFactory.getDriver().getTitle();
        Assert.assertTrue(pageTitle.toLowerCase().contains("ixigo") || pageTitle.toLowerCase().contains("flight"), "Page title does not contain ixigo!");
        
        homePage.validateHomePage();
    }

    @When("User enters source city {string}")
    public void user_enters_source_city(String source) {
        homePage.enterSourceCity(source);
    }

    @When("User enters destination city {string}")
    public void user_enters_destination_city(String destination) {
        homePage.enterDestinationCity(destination);
    }

    @When("User selects departure date")
    public void user_selects_departure_date() {
        homePage.selectDepartureDate();
    }

    @When("User clicks on search flights button")
    public void user_clicks_on_search_flights_button() {
        searchResultsPage = homePage.clickSearch();
    }

    @Then("User should see search results")
    public void user_should_see_search_results() {
        Assert.assertTrue(searchResultsPage.isResultsDisplayed(), "Search results did not load!");
    }

    @When("User selects a preferred flight")
    public void user_selects_a_preferred_flight() {
        bookingPage = searchResultsPage.selectFirstFlight();
    }

    @When("User proceeds to book the flight")
    public void user_proceeds_to_book_the_flight() {
        logger.info("Proceeding with the booking");
        bookingPage.handleCancellationOptionAndContinue();
    }

    @Then("User should be prompted to login to ixigo with mobile number")
    public void user_should_be_prompted_to_login_to_ixigo_with_mobile_number() {
        boolean isPrompted = bookingPage.verifyLoginPrompt();
        Assert.assertTrue(isPrompted, "Login prompt with mobile number did not appear!");
        logger.info("Successfully verified login to ixigo with mobile number prompt.");
        
        // Take screenshot at the end
        File srcFile = ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.FILE);
        try {
            File destFile = new File("target/login_prompt_verified.png");
            Files.copy(srcFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            logger.info("Screenshot saved successfully to: " + destFile.getAbsolutePath());
        } catch (Exception e) {
            logger.error("Failed to save screenshot", e);
        }
    }

    @Then("No matching city options should be displayed")
    public void no_matching_city_options_should_be_displayed() {
        logger.info("Validating no matching city option error is displayed");
        boolean noOptionDisplayed = homePage.verifyNoCityOptions();
        Assert.assertTrue(noOptionDisplayed, "Invalid city still showed options or did not show error!");
    }

    @When("User enters same destination city {string}")
    public void user_enters_same_destination_city(String string) {
        homePage.enterSameDestinationCity(string);
    }

    @Then("An error or warning indicating same source and destination should be displayed")
    public void an_error_or_warning_indicating_same_source_and_destination_should_be_displayed() {
        logger.info("Verifying error for same source and destination");
        boolean sameCityError = homePage.verifySameCityError();
        Assert.assertTrue(sameCityError, "Same source & destination error not displayed!");
    }
}
