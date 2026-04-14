package com.ixigo.pages;

import com.ixigo.utils.ElementUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SearchResultsPage {
    private WebDriver driver;
    private ElementUtil elementUtil;
    private static final Logger logger = LogManager.getLogger(SearchResultsPage.class);

    // Ixigo Locators
    private By delText = By.xpath("(//p[contains(text(),'DEL')])[2]");
    private By ayjText = By.xpath("(//p[contains(text(),'AYJ')])[2]");
    private By firstFlightBookBtn = By.xpath("(//button[contains(text(),'Book')])[1]");

    public SearchResultsPage(WebDriver driver) {
        this.driver = driver;
        elementUtil = new ElementUtil(driver);
    }

    public boolean isResultsDisplayed() {
        logger.info("Handling possible popup before checking search results");
        elementUtil.handlePopupIfExists(By.id("closeButton"), 5);
        
        logger.info("Checking if search results are loaded properly and validations match");
        boolean isDelDisplayed = elementUtil.isElementDisplayed(delText, 25);
        boolean isAyjDisplayed = elementUtil.isElementDisplayed(ayjText, 25);
        return isDelDisplayed && isAyjDisplayed;
    }

    public BookingPage selectFirstFlight() {
        logger.info("Selecting the first flight from search results by clicking Book");
        elementUtil.clickElement(firstFlightBookBtn, 15);
        return new BookingPage(driver);
    }
}
