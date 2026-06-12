package com.automation.browser;

import com.automation.config.ConfigLoader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class Edge implements IBrowser {

    private static final Logger logger = LoggerFactory.getLogger(Edge.class);

    @Override
    public WebDriver getDriver() {
        EdgeOptions options = new EdgeOptions();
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

            logger.info("EXECUTANDO LOCALMENTE (EDGE) [OS: {}]", getOsName());
            try {
                WebDriverManager.edgedriver().setup();
            } catch (Exception wdmEx) {
                logger.warn("WebDriverManager nao conseguiu baixar EdgeDriver ({})", wdmEx.getMessage());
                String driverPath = getDriverPathByOS("msedgedriver");
                if (!driverPath.equals("msedgedriver")) {
                    logger.info("Usando driver local: {}", driverPath);
                    System.setProperty("webdriver.edge.driver", driverPath);
                } else {
                    logger.warn("driver.path nao configurado, tentando driver do PATH do sistema");
                }
            }
            EdgeDriver driver = new EdgeDriver(options);
            logger.info("Versão do Browser: {}", driver.getCapabilities().getBrowserVersion());
            return driver;

        } catch (Exception e) {
            logger.error("Erro ao inicializar EdgeDriver: {}", e.getMessage());
            throw new RuntimeException("Falha ao iniciar EdgeDriver", e);
        }
    }

    private void configureDownload(EdgeOptions options) {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", ConfigLoader.getDownloadPath());
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true);
        options.setExperimentalOption("prefs", prefs);
    }
}
