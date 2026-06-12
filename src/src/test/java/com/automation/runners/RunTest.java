package com.automation.runners;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

import static io.cucumber.junit.CucumberOptions.SnippetType.CAMELCASE;

@RunWith(Cucumber.class)
@CucumberOptions(
        snippets = CAMELCASE,
        publish = false,
        stepNotifications = false,
        useFileNameCompatibleName = false,
        features = "./src/test/resources/features",
        glue = {"com.automation.hooks", "com.automation.steps"},
        tags = "@login",
        plugin = {
                "pretty",
                "junit:test-results/junit-report.xml",
                "html:test-results/cucumber-report.html",
                "json:test-results/cucumber-report.json",
                "com.automation.utils.PdfMoverPlugin"
        }
)
public class RunTest {
    static {
        System.setProperty("cucumber.execution.parallel.enabled", "true");
        System.setProperty("cucumber.execution.parallel.config.fixed.parallelism", "4");
    }
}
