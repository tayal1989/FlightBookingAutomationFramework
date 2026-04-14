package com.ixigo.hooks;

import com.ixigo.factory.DriverFactory;
import com.ixigo.utils.ConfigReader;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ApplicationHooks {

    private DriverFactory driverFactory;
    private WebDriver driver;
    private ConfigReader configReader;
    Properties prop;
    private static final Logger logger = LogManager.getLogger(ApplicationHooks.class);

    @Before(order = 0)
    public void getProperty() {
        configReader = new ConfigReader();
        prop = configReader.init_prop();
    }

    @Before(order = 1)
    public void launchBrowser() {
        String browserName;
        // Check for maven property first, else use config file
        if(System.getProperty("browser") != null) {
            browserName = System.getProperty("browser");
        } else {
            browserName = prop.getProperty("browser");
        }
        
        driverFactory = new DriverFactory();
        driver = driverFactory.init_driver(browserName);
        logger.info("Browser initialized logic complete in Hooks.");
    }

    @After(order = 0)
    public void quitBrowser() {
        DriverFactory.quitDriver();
        logger.info("Browser quit after scenario execution.");
    }

    @After(order = 1)
    public void tearDown(Scenario scenario) {
        if (scenario.isFailed()) {
            logger.error("Scenario " + scenario.getName() + " failed! Taking screenshot.");
            String screenshotName = scenario.getName().replaceAll(" ", "_");
            byte[] sourcePath = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(sourcePath, "image/png", screenshotName);
        }
    }
}
