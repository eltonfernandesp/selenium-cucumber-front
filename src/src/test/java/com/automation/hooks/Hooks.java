package com.automation.hooks;

import com.automation.config.ConfigLoader;
import com.automation.utils.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import model.Platform;
import report.Report;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.StaleElementReferenceException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collection;

import static com.automation.utils.Utils.takeScreenshot;

public class Hooks {

    private static final Logger logger = LoggerFactory.getLogger(Hooks.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final String REGEX_STRING = "[^a-zA-Z]+";

    private LocalDateTime startTime;
    private boolean reportInitialized = false;

    @Before
    public void setUp(Scenario scenario) {
        startTime = LocalDateTime.now();
        reportInitialized = false;
        logger.info("╔══════════════════════════════════════════════╗");
        logger.info("║  INICIANDO CENÁRIO                           ║");
        logger.info("╠══════════════════════════════════════════════╣");
        logger.info("║  Scenario : {}", pad(scenario.getName(), 33) + "║");
        logger.info("║  Tags     : {}", pad(scenario.getSourceTagNames().toString(), 33) + "║");
        logger.info("║  Inicio   : {}", pad(startTime.format(FORMATTER), 33) + "║");
        logger.info("╚══════════════════════════════════════════════╝");

        DriverFactory.initDriver(ConfigLoader.getBrowser(), ConfigLoader.isHeadless());
        DriverFactory.getDriver().get(ConfigLoader.getBaseUrl());
        Report.init(Platform.WEB);
        reportInitialized = true;
    }

    @AfterStep
    public void screenshot(Scenario scenario) throws IOException {
        if (!reportInitialized) return;

        String status = sanitize(scenario.getStatus().name());
        String name   = sanitize(scenario.getName());

        try {
            if (isDriverActive()) {
                Collection<String> tags = scenario.getSourceTagNames();
                takeScreenshot(String.join(", ", tags));
            } else {
                logger.warn("Driver inativo ao tentar screenshot no @AfterStep");
            }
        } catch (Exception e) {
            logger.warn("Erro ao capturar screenshot: {}", e.getMessage());
        }

        Report.generatePDF(status, name, true);
    }

    @After
    public void tearDown(Scenario scenario) throws IOException {
        String status = sanitize(scenario.getStatus().name());
        String name   = sanitize(scenario.getName());

        try {
            if (scenario.isFailed() && isDriverActive()) {
                Collection<String> tags = scenario.getSourceTagNames();
                takeScreenshot(String.join(", ", tags));
            }
            if (reportInitialized) {
                Report.generatePDF(status, name, true);
            }
        } catch (Exception e) {
            logger.error("Erro ao gerar relatorio: {}", e.getMessage());
        } finally {
            DriverFactory.quitDriver();
            reportInitialized = false;
        }

        LocalDateTime endTime = LocalDateTime.now();
        long duracaoSegundos = ChronoUnit.SECONDS.between(startTime, endTime);
        String statusLabel = scenario.isFailed() ? "FALHOU" : "PASSOU";
        logger.info("╔══════════════════════════════════════════════╗");
        logger.info("║  FINALIZANDO CENÁRIO                         ║");
        logger.info("╠══════════════════════════════════════════════╣");
        logger.info("║  Scenario : {}", pad(scenario.getName(), 33) + "║");
        logger.info("║  Status   : {}", pad(statusLabel, 33) + "║");
        logger.info("║  Fim      : {}", pad(endTime.format(FORMATTER), 33) + "║");
        logger.info("║  Duracao  : {}", pad(duracaoSegundos + "s", 33) + "║");
        logger.info("╚══════════════════════════════════════════════╝");
    }

    private String pad(String text, int length) {
        if (text == null) text = "";
        if (text.length() >= length) return text.substring(0, length);
        return String.format("%-" + length + "s", text);
    }

    private boolean isDriverActive() {
        try {
            return DriverFactory.getDriver() != null
                    && DriverFactory.getDriver().getWindowHandles().size() > 0;
        } catch (NoSuchWindowException | StaleElementReferenceException e) {
            logger.debug("Janela do driver não acessível: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            logger.warn("Erro inesperado ao verificar estado do driver: {}", e.getMessage());
            return false;
        }
    }

    private String sanitize(String value) {
        return value != null ? value.replaceAll(REGEX_STRING, "") : "";
    }
}
