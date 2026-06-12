package com.automation.browser;

import com.automation.config.ConfigLoader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;

public class Firefox implements IBrowser {

    private static final Logger logger = LoggerFactory.getLogger(Firefox.class);

    @Override
    public WebDriver getDriver() {
        FirefoxOptions options = new FirefoxOptions();
        options.setAcceptInsecureCerts(true);

        if (ConfigLoader.isHeadless()) {
            options.addArguments("--headless");
            logger.info("Modo headless ativado");
        }

        try {
            String hubUrl = ConfigLoader.getSeleniumHubUrl();
            if (ConfigLoader.useDocker() && hubUrl != null && !hubUrl.isEmpty()) {
                logger.info("EXECUTANDO NO DOCKER (GRID) - {}", hubUrl);
                return new RemoteWebDriver(new URL(hubUrl), options);
            }

            logger.info("EXECUTANDO LOCALMENTE (FIREFOX) [OS: {}]", getOsName());
            try {
                WebDriverManager.firefoxdriver().setup();
            } catch (Exception wdmEx) {
                logger.warn("WebDriverManager nao conseguiu baixar FirefoxDriver ({}), usando driver do PATH", wdmEx.getMessage());
            }
            FirefoxDriver driver = new FirefoxDriver(options);
            logger.info("Versão do Browser: {}", driver.getCapabilities().getBrowserVersion());
            return driver;

        } catch (Exception e) {
            logger.error("Erro ao inicializar FirefoxDriver: {}", e.getMessage());
            throw new RuntimeException("Falha ao iniciar FirefoxDriver", e);
        }
    }
}
