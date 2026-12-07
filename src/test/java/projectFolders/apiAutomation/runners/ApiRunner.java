package projectFolders.apiAutomation.runners;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

/**
 * Runs the API tests only. No browser is started: the UI hooks are not part of this glue.
 */
@RunWith(Cucumber.class)
@CucumberOptions(
        plugin = {"pretty",
                "json:target/cucumber-api.json",
                "html:target/cucumber-api-report",
                "rerun:target/failed-api.txt"},
        features = "src/test/resources/projectResources/apiResources/apiFeatures",
        glue = "projectFolders/apiAutomation/step_definitions",
        tags = "@api and not @wip"
)
public class ApiRunner {
}
