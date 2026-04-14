package com.ixigo.factory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DriverFactory {

    private static final Logger logger = LogManager.getLogger(DriverFactory.class);
    
    // ThreadLocal driver to ensure thread safety during parallel execution
    private static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    /**
     * Initializes the threadlocal driver based on the browser specified
     * @param browser
     * @return WebDriver instance
     */
    public WebDriver init_driver(String browser) {
        logger.info("Initializing browser: " + browser);

        if (browser.equalsIgnoreCase("chrome")) {
            tlDriver.set(new ChromeDriver());
        } else if (browser.equalsIgnoreCase("firefox")) {
            tlDriver.set(new FirefoxDriver());
        } else if (browser.equalsIgnoreCase("safari")) {
            tlDriver.set(new SafariDriver());
        } else if (browser.equalsIgnoreCase("edge")) {
            tlDriver.set(new EdgeDriver());
        } else {
            logger.error("Please pass the correct browser value: " + browser);
            throw new IllegalArgumentException("Unsupported browser: " + browser);
        }

        getDriver().manage().deleteAllCookies();
        getDriver().manage().window().maximize();
        logger.info("Browser initialized successfully.");
        return getDriver();
    }

    /**
     * Get thread-local webdriver instance
     * @return WebDriver
     */
    public static synchronized WebDriver getDriver() {
        return tlDriver.get();
    }

    /**
     * Quit driver and remove from threadlocal
     */
    public static void quitDriver() {
        if (getDriver() != null) {
            getDriver().quit();
            tlDriver.remove();
        }
    }
}
