package com.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConfigLoader {

    private static final Logger logger = LoggerFactory.getLogger(ConfigLoader.class);

    private static final String KEY_DEFAULT_TIMEOUT       = "default.timeout";
    private static final String KEY_SHORT_TIMEOUT         = "short.timeout";
    private static final String KEY_LONG_TIMEOUT          = "long.timeout";
    private static final String KEY_LOADING_TIMEOUT       = "loading.timeout";
    private static final String KEY_RETRY_WAIT_TIMEOUT    = "retry.wait.timeout";
    private static final String KEY_OPTIONAL_FIELD_TIMEOUT= "optional.field.timeout";
    private static final String KEY_AJAX_SCROLL_SLEEP     = "ajax.scroll.sleep.ms";
    private static final String KEY_AJAX_JS_SLEEP         = "ajax.js.execution.sleep.ms";
    private static final String KEY_AJAX_COMPLETION_SLEEP = "ajax.completion.sleep.ms";
    private static final Properties props = new Properties();
    private static final Properties variaveis = new Properties();

    static {
        try (InputStream is = ConfigLoader.class.getClassLoader()
                .getResourceAsStream("config/config.properties")) {
            if (is == null) throw new RuntimeException("config.properties not found");
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }

        try (InputStream is = ConfigLoader.class.getClassLoader()
                .getResourceAsStream("config/variaveis.properties")) {
            if (is == null) throw new RuntimeException("variaveis.properties not found");
            variaveis.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load variaveis.properties", e);
        }
    }

    public static String get(String key) {
        return props.getProperty(key);
    }

    public static String getBaseUrl() {
        String url = get("base.url");
        logger.info("Acessando URL: {}", url);
        return url;
    }

    public static String getBrowser() {
        return props.getProperty("browser", "chrome");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(props.getProperty("headless", "false"));
    }

    public static int getDefaultTimeout() {
        return Integer.parseInt(props.getProperty(KEY_DEFAULT_TIMEOUT));
    }

    public static int getShortTimeout()         { return Integer.parseInt(props.getProperty(KEY_SHORT_TIMEOUT)); }
    public static int getLongTimeout()          { return Integer.parseInt(props.getProperty(KEY_LONG_TIMEOUT)); }
    public static int getLoadingTimeout()       { return Integer.parseInt(props.getProperty(KEY_LOADING_TIMEOUT)); }
    public static int getRetryWaitTimeout()     { return Integer.parseInt(props.getProperty(KEY_RETRY_WAIT_TIMEOUT)); }
    public static int getOptionalFieldTimeout() { return Integer.parseInt(props.getProperty(KEY_OPTIONAL_FIELD_TIMEOUT)); }
    public static int getAjaxScrollSleepMs()    { return Integer.parseInt(props.getProperty(KEY_AJAX_SCROLL_SLEEP)); }
    public static int getAjaxJsSleepMs()        { return Integer.parseInt(props.getProperty(KEY_AJAX_JS_SLEEP)); }
    public static int getAjaxCompletionSleepMs(){ return Integer.parseInt(props.getProperty(KEY_AJAX_COMPLETION_SLEEP)); }

    public static boolean useDocker()          { return Boolean.parseBoolean(props.getProperty("use.docker", "false")); }
    public static String getSeleniumHubUrl()   { return props.getProperty("selenium.hub.url", ""); }
    public static String getDownloadPath()     { return props.getProperty("download.path", "test-results/downloads"); }
    public static String getDriverPath()       { return props.getProperty("driver.path", ""); }
    public static String getProxyPacUrl()      { return props.getProperty("proxy.pac.url", ""); }

    public static String getLoginUserName() {
        return variaveis.getProperty("login.userName");
    }

    public static String getLoginPassword() {
        return variaveis.getProperty("login.password");
    }
}