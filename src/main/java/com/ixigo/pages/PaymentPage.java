package com.ixigo.pages;

import com.ixigo.utils.ElementUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PaymentPage {
    private WebDriver driver;
    private ElementUtil elementUtil;
    private static final Logger logger = LogManager.getLogger(PaymentPage.class);

    // Dummy Locators
    private By paymentMethodsHeader = By.xpath("//h2[contains(text(),'Payment Options')]");

    public PaymentPage(WebDriver driver) {
        this.driver = driver;
        elementUtil = new ElementUtil(driver);
    }

    public boolean isPaymentPageDisplayed() {
        logger.info("Handling possible popup before checking Payment page");
        elementUtil.handlePopupIfExists(By.id("closeButton"), 5);
        
        logger.info("Verifying if the user has reached the payment page");
        return elementUtil.isElementDisplayed(paymentMethodsHeader, 20);
    }
}
