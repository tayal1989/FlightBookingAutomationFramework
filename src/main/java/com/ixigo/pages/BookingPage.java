package com.ixigo.pages;

import com.ixigo.utils.ElementUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BookingPage {
    private WebDriver driver;
    private ElementUtil elementUtil;
    private static final Logger logger = LogManager.getLogger(BookingPage.class);

    // Locators for review page
    private By cancellationOption = By.xpath("//label[contains(.,'I don')] | //span[contains(.,'I don')] | //div[contains(text(),'I don')]");
    private By continueBtn = By.xpath("//button[contains(text(),'Continue')] | //button[contains(.,'Continue')]");
    private By loginPrompt = By.xpath("//*[contains(text(),'Log in to ixigo')] | //*[contains(text(),'mobile number') or contains(text(),'Mobile Number')]");

    public BookingPage(WebDriver driver) {
        this.driver = driver;
        elementUtil = new ElementUtil(driver);
    }

    public void handleCancellationOptionAndContinue() {
        logger.info("Handling possible popup before traveller details");
        elementUtil.handlePopupIfExists(By.id("closeButton"), 5);
        
        try {
            for(String winHandle : driver.getWindowHandles()){
                driver.switchTo().window(winHandle);
            }
            logger.info("Switched to active window/tab");

            try {
                elementUtil.clickElement(cancellationOption, 15);
                logger.info("Selected: I don't want free cancellation");
            } catch (Exception e) {
                logger.info("No free cancellation option displayed or clickable");
            }
            
            elementUtil.clickElement(continueBtn, 15);
            logger.info("Clicked Continue button on Review Page");
        } catch(Exception e) {
            logger.error("Error clicking continue on booking page: " + e.getMessage());
        }
    }
    
    public boolean verifyLoginPrompt() {
        logger.info("Waiting for Log in to ixigo prompt");
        try {
            return elementUtil.waitForElementVisible(loginPrompt, 20).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
