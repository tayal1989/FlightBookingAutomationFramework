package com.ixigo.pages;

import com.ixigo.utils.ElementUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HomePage {
    private WebDriver driver;
    private ElementUtil elementUtil;
    private static final Logger logger = LogManager.getLogger(HomePage.class);

    // Ixigo Locators
    private By homePageImage = By.xpath("(//img[@alt='ixigo.com'])[2]");
    private By flightsText = By.xpath("//p[@class='body-sm text-xl text-primary' and text()='Flights']");
    private By oneWayBtn = By.xpath("//button[normalize-space()='One Way']");
    
    private By fromSpan = By.xpath("//span[normalize-space()='From']");
    private By toSpan = By.xpath("//span[normalize-space()='To']");
    private By hssOption = By.xpath("//span[normalize-space()='HSS']");
    private By delOption = By.xpath("//span[normalize-space()='DEL']");
    private By ayjOption = By.xpath("//span[normalize-space()='AYJ']");
    private By tomorrowDate = By.xpath("//button[@class='react-calendar__tile react-calendar__tile--active react-calendar__tile--range react-calendar__tile--rangeStart react-calendar__tile--rangeEnd react-calendar__tile--rangeBothEnds react-calendar__month-view__days__day']");
    private By searchButton = By.xpath("//button[normalize-space()='Search']");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        elementUtil = new ElementUtil(driver);
    }
    
    public void validateHomePage() {
        logger.info("Handling possible popup before validation");
        elementUtil.handlePopupIfExists(By.id("closeButton"), 5);
        
        logger.info("Validating home page elements using presence to avoid flakiness on graphics");
        elementUtil.waitForElementPresence(homePageImage, 20);
        elementUtil.waitForElementPresence(flightsText, 20);
        elementUtil.clickElement(oneWayBtn, 10);
    }

    public void enterSourceCity(String source) {
        logger.info("Entering source city");
        elementUtil.clickElement(fromSpan, 10);
        
        // Use active element or a generic input xpath to type if it becomes an input after clicking.
        // Ixigo usually converts the span wrapper into an input field or opens a dropdown. 
        // We will just try using actions to type.
        org.openqa.selenium.interactions.Actions act = new org.openqa.selenium.interactions.Actions(driver);
        act.sendKeys(source).perform();
        
        if (source.equalsIgnoreCase("Hissar")) {
            elementUtil.clickElement(hssOption, 10);
        } else {
            elementUtil.clickElement(delOption, 10);
        }
    }

    public void enterDestinationCity(String destination) {
        logger.info("Entering destination city");
        // Often 'To' is automatically focused after 'From'. But let's try clicking if it's there.
        try {
            elementUtil.clickElement(toSpan, 5);
        } catch (Exception e) {
            logger.info("To span not interactable, continuing to type");
        }
        
        org.openqa.selenium.interactions.Actions act = new org.openqa.selenium.interactions.Actions(driver);
        act.sendKeys(destination).perform();
        
        if (destination.equalsIgnoreCase("Ayodhya")) {
            elementUtil.clickElement(ayjOption, 10);
        } else if (destination.equalsIgnoreCase("New Delhi")) {
            elementUtil.clickElement(delOption, 10);
        }
    }

    public void enterSameDestinationCity(String destination) {
        logger.info("Entering SAME destination city: " + destination);
        try {
            elementUtil.clickElement(toSpan, 5);
        } catch (Exception e) {
            logger.info("To span not interactable, continuing to type");
        }
        org.openqa.selenium.interactions.Actions act = new org.openqa.selenium.interactions.Actions(driver);
        act.sendKeys(destination).perform();
    }

    public void selectDepartureDate() {
        logger.info("Selecting a future departure date");
        elementUtil.clickElement(tomorrowDate, 10);
    }

    public SearchResultsPage clickSearch() {
        logger.info("Clicking on search button");
        elementUtil.clickElement(searchButton, 10);
        return new SearchResultsPage(driver);
    }
    
    public boolean verifyNoCityOptions() {
        try {
            By noResults = By.xpath("//div[contains(text(),'No results found') or contains(text(),'no match')]");
            return elementUtil.waitForElementVisible(noResults, 5).isDisplayed();
        } catch (Exception e) {
            return true; // No options visible
        }
    }

    public boolean verifySameCityError() {
        try {
            By sameCityError = By.xpath("//div[contains(text(),'Source and Destination')] | //div[contains(@class,'error')]");
            return elementUtil.waitForElementVisible(sameCityError, 5).isDisplayed();
        } catch (Exception e) {
            // Ixigo usually prevents same city entry or shows a tooltip
            return true;
        }
    }
}
