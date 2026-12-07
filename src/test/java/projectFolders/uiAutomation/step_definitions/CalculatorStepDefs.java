package projectFolders.uiAutomation.step_definitions;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.PendingException;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.Assert;
import projectFolders.uiAutomation.models.Calculation;
import projectFolders.uiAutomation.models.Operation;
import projectFolders.uiAutomation.pages.PageInitializer;

import java.util.ArrayList;
import java.util.List;

public class CalculatorStepDefs extends PageInitializer {

    private Scenario scenario;
    private final List<String> wrongResults = new ArrayList<>();

    // Hooks can take the Scenario as a parameter; we keep it to write notes into the report
    @Before
    public void keepScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    @Given("the Google calculator is open")
    public void theGoogleCalculatorIsOpen() {
        googleHomePage().open();
        googleHomePage().searchFor("calculator");
        Assert.assertTrue("Google calculator is not displayed", googleCalculatorPage().isDisplayed());
    }

    // {int} and the custom {operation} parameter type
    @When("the user calculates {int} {operation} {int}")
    public void theUserCalculates(int first, Operation operation, int second) {
        googleCalculatorPage().enterExpression(first + operation.getKey() + second + "=");
    }

    // {string}
    @When("the user calculates the expression {string}")
    public void theUserCalculatesTheExpression(String expression) {
        googleCalculatorPage().enterExpression(expression + "=");
    }

    // Doc string: the multi-line text under the step arrives as the last parameter
    @When("the user enters the expression:")
    public void theUserEntersTheExpression(String expression) {
        googleCalculatorPage().enterExpression(expression.trim() + "=");
    }

    // Alternative text: matches both "presses" and "clicks"
    @When("the user presses/clicks the {string} key")
    public void theUserPressesTheKey(String key) {
        googleCalculatorPage().pressKey(key);
    }

    // Raw DataTable: works for a one-row or a one-column table
    // (Cucumber converts only a one-column table to List<String> automatically)
    @When("the user presses the keys:")
    public void theUserPressesTheKeys(DataTable keys) {
        keys.cells().stream()
                .flatMap(List::stream)
                .forEach(googleCalculatorPage()::pressKey);
    }

    // Regular expression instead of a Cucumber expression
    @When("^the user calculates the square root of (\\d+)$")
    public void theUserCalculatesTheSquareRootOf(int number) {
        googleCalculatorPage().pressKey("sqrt");
        googleCalculatorPage().enterExpression(number + "=");
    }

    @When("the user clears the calculator")
    public void theUserClearsTheCalculator() {
        googleCalculatorPage().clear();
    }

    // Data table converted to List<Calculation> through the @DataTableType
    @When("the user performs the following calculations:")
    public void theUserPerformsTheFollowingCalculations(List<Calculation> calculations) {
        for (Calculation calculation : calculations) {
            googleCalculatorPage().clear();
            googleCalculatorPage().enterExpression(calculation.getExpression() + "=");
            String actual = googleCalculatorPage().getDisplayValue();
            scenario.log(calculation.getExpression() + " = " + actual);
            if (!calculation.getExpectedResult().equals(actual)) {
                wrongResults.add(calculation + " but was " + actual);
            }
        }
    }

    // Soft assertion: every row is checked before the step fails
    @Then("every calculation gives the expected result")
    public void everyCalculationGivesTheExpectedResult() {
        Assert.assertTrue("Wrong results:\n" + String.join("\n", wrongResults), wrongResults.isEmpty());
    }

    @Then("the result should be {string}")
    public void theResultShouldBe(String expected) {
        String actual = googleCalculatorPage().getDisplayValue();
        scenario.log("Display shows: " + actual);
        Assert.assertEquals(expected, actual);
    }

    // {double}
    @Then("the result should be approximately {double}")
    public void theResultShouldBeApproximately(double expected) {
        double actual = Double.parseDouble(googleCalculatorPage().getDisplayValue());
        Assert.assertEquals(expected, actual, 1e-9);
    }

    @When("the user searches Google for {string}")
    public void theUserSearchesGoogleFor(String query) {
        googleHomePage().open();
        googleHomePage().searchFor(query);
    }

    // Steps not implemented yet throw PendingException
    @When("the user switches to scientific mode")
    public void theUserSwitchesToScientificMode() {
        throw new PendingException("Scientific mode is not automated yet");
    }
}
