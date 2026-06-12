package com.automation.browser;

import com.automation.config.ConfigLoader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class GoogleChrome implements IBrowser {

    private static final Logger logger = LoggerFactory.getLogger(GoogleChrome.class);

    @Override
    public WebDriver getDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--remote-allow-origins=*",
                "--disable-notifications",
                "--log-level=3",
                "--disable-popup-blocking",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1920,1080",
                "--disable-software-rasterizer",
                "--proxy-pac-url=http://proxycfg.bradseg.com.br/iea/proxybseg.pac"
        );
        options.setAcceptInsecureCerts(true);

        if (ConfigLoader.isHeadless()) {
            options.addArguments("--headless=new");
            logger.info("Modo headless ativado");
        }

        configureDownload(options);

        try {
            String hubUrl = ConfigLoader.getSeleniumHubUrl();
            if (ConfigLoader.useDocker() && hubUrl != null && !hubUrl.isEmpty()) {
                logger.info("EXECUTANDO NO DOCKER (GRID) - {}", hubUrl);
                return new RemoteWebDriver(new URL(hubUrl), options);
            }

            logger.info("EXECUTANDO LOCALMENTE (CHROME) [OS: {}]", getOsName());
            try {
                WebDriverManager.chromedriver().setup();
            } catch (Exception wdmEx) {
                logger.warn("WebDriverManager nao conseguiu baixar ChromeDriver ({}), usando driver do PATH", wdmEx.getMessage());
            }
            ChromeDriver driver = new ChromeDriver(options);
            logger.info("Versão do Browser: {}", driver.getCapabilities().getBrowserVersion());
            return driver;

        } catch (Exception e) {
            logger.error("Erro ao inicializar ChromeDriver: {}", e.getMessage());
            throw new RuntimeException("Falha ao iniciar ChromeDriver", e);
        }
    }

    private void configureDownload(ChromeOptions options) {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", ConfigLoader.getDownloadPath());
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true);
        options.setExperimentalOption("prefs", prefs);
    }
}
