package projectFolders.uiAutomation.step_definitions;

import io.cucumber.java.en.Then;
import org.junit.Assert;
import projectFolders.apiAutomation.clients.MathJsClient;
import projectFolders.uiAutomation.pages.PageInitializer;

/**
 * UI + API: the Google calculator result is checked against the math.js API,
 * which serves as the source of truth.
 */
public class CalculatorVsApiStepDefs extends PageInitializer {

    @Then("the result matches the math.js API result for {string}")
    public void theResultMatchesTheMathJsApiResult(String expression) {
        String uiResult = googleCalculatorPage().getDisplayValue();
        String apiResult = MathJsClient.evaluate(expression);

        // Compared as numbers: the two can format the same value differently
        Assert.assertEquals("Google calculator: " + uiResult + ", math.js: " + apiResult,
                Double.parseDouble(apiResult), Double.parseDouble(uiResult), 1e-9);
    }
}
