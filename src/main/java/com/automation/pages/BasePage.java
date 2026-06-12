package com.automation.pages;

import com.automation.config.ConfigLoader;
import com.automation.utils.DriverFactory;
import com.automation.utils.WaitUtils;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.Duration;

public abstract class BasePage {

    // ========== CONSTANTES DE TIMEOUT ==========
    public static final int DEFAULT_TIMEOUT_SECONDS        = ConfigLoader.getDefaultTimeout();
    public static final int SHORT_TIMEOUT_SECONDS          = ConfigLoader.getShortTimeout();
    public static final int LONG_TIMEOUT_SECONDS           = ConfigLoader.getLongTimeout();
    public static final int LOADING_TIMEOUT_SECONDS        = ConfigLoader.getLoadingTimeout();
    public static final int RETRY_WAIT_TIMEOUT_SECONDS     = ConfigLoader.getRetryWaitTimeout();
    public static final int OPTIONAL_FIELD_TIMEOUT_SECONDS = ConfigLoader.getOptionalFieldTimeout();

    // ========== CONSTANTES DE SLEEP (AJAX) ==========
    protected static final int AJAX_SCROLL_SLEEP_MS       = ConfigLoader.getAjaxScrollSleepMs();
    protected static final int AJAX_JS_EXECUTION_SLEEP_MS = ConfigLoader.getAjaxJsSleepMs();
    protected static final int AJAX_COMPLETION_SLEEP_MS   = ConfigLoader.getAjaxCompletionSleepMs();

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    protected WebDriver driver;
    protected WaitUtils wait;

    protected BasePage() {
        this.driver = DriverFactory.getDriver();
        this.wait = new WaitUtils(DEFAULT_TIMEOUT_SECONDS);
        PageFactory.initElements(driver, this);
    }

    protected void waitVisibilityOf(WebElement element) {
        new WebDriverWait(driver, Duration.ofSeconds(SHORT_TIMEOUT_SECONDS))
                .until(ExpectedConditions.visibilityOf(element));
    }

    protected void fillField(WebElement element, String value, String fieldLabel) {
        waitVisibilityOf(element);
        element.sendKeys(value);
        logger.info("{} inserido", fieldLabel);
    }

    protected void clickElement(WebElement element) {
        waitVisibilityOf(element);
        element.click();
        logger.info("Elemento clicado");
    }

    protected void assertVisible(WebElement element, String label) {
        waitVisibilityOf(element);
        if (!element.isDisplayed()) {
            throw new AssertionError(label + " não está visível na tela.");
        }
        logger.info("{} validado como presente e visível", label);
    }
}
