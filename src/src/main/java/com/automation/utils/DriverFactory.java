package com.automation.utils;

import com.automation.browser.Edge;
import com.automation.browser.Firefox;
import com.automation.browser.GoogleChrome;
import com.automation.browser.IBrowser;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DriverFactory {

    private static final Logger logger = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driver.get();
    }

    public static void initDriver(String browser, boolean headless) {
        IBrowser iBrowser = switch (browser.toLowerCase()) {
            case "firefox" -> new Firefox();
            case "edge"    -> new Edge();
            default        -> new GoogleChrome();
        };
        logger.info("Iniciando browser: {}", browser.toUpperCase());
        driver.set(iBrowser.getDriver(headless));
    }

    public static void quitDriver() {
        if (driver.get() != null) {
            driver.get().quit();
            driver.remove();
        }
    }
}
