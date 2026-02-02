package runner;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

/**
 * Cucumber Test Runner
 * Configures and runs all Cucumber tests
 */
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "feature",
        glue = {"stepdefinition"},
        plugin = {
                "pretty",
                "html:target/cucumber-html-report",
                "json:target/cucumber.json",
                "junit:target/cucumber-report.xml"
        },
        monochrome = true,
        dryRun = false,
        tags = "@DataDriven"
)
public class TestRunner {
    // Test Runner class
    // Cucumber will automatically pick up step definitions from glue package
    // and feature files from features folder
}
