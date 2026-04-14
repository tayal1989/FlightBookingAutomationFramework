package com.ixigo.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ElementUtil {
    private WebDriver driver;

    public ElementUtil(WebDriver driver) {
        this.driver = driver;
    }

    public WebElement getElement(By locator) {
        return driver.findElement(locator);
    }

    /**
     * Wait for an element to be visible
     */
    public WebElement waitForElementVisible(By locator, int timeoutInSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Wait for an element to be present in DOM (not necessarily visible)
     */
    public WebElement waitForElementPresence(By locator, int timeoutInSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /**
     * Wait for an element to be clickable
     */
    public WebElement waitForElementClickable(By locator, int timeoutInSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Click explicitly waiting for clickability
     */
    public void clickElement(By locator, int timeoutInSeconds) {
        waitForElementClickable(locator, timeoutInSeconds).click();
    }
    
    /**
     * Click using JavascriptExecutor as fallback for dynamic elements
     */
    public void jsClick(By locator) {
        WebElement element = getElement(locator);
        JavascriptExecutor jse = (JavascriptExecutor) driver;
        jse.executeScript("arguments[0].click();", element);
    }

    /**
     * Enter text explicitly waiting for visibility
     */
    public void enterText(By locator, String text, int timeoutInSeconds) {
        WebElement element = waitForElementVisible(locator, timeoutInSeconds);
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Checks if element is displayed with a wait
     */
    public boolean isElementDisplayed(By locator, int timeoutInSeconds) {
        try {
            waitForElementVisible(locator, timeoutInSeconds);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Handle popups by attempting to close them without failing if missing
     */
    public void handlePopupIfExists(By closeLocator, int timeoutInSeconds) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
            try {
                wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt("wiz-iframe-intent"));
            } catch (Exception e) {
                return; // Frame didn't appear within timeout
            }
            
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(closeLocator));
            element.click();
        } catch (Exception e) {
            // Popup not found or not clickable, moving on
        } finally {
            try {
                driver.switchTo().defaultContent();
            } catch (Exception ignore) {}
        }
    }
}
