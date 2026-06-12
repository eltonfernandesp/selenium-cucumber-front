package com.automation.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import report.Report;

public class Utils {

    private static final Logger logger = LoggerFactory.getLogger(Utils.class);

    public static void takeScreenshot(String description) {
        try {
            byte[] screenshot = ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.BYTES);
            Report.add(description, screenshot);
        } catch (Exception e) {
            logger.warn("Erro ao capturar screenshot: {}", e.getMessage());
        }
    }
}
