package projectFolders.uiAutomation.step_definitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.Assert;
import projectFolders.uiAutomation.pages.PageInitializer;

public class GoogleCalculatorStepDefs extends PageInitializer {

    @Given("the user navigates to google.com")
    public void theUserNavigatesToGoogle() {
        googleHomePage().open();
    }

    @When("the user opens the calculator")
    public void theUserOpensTheCalculator() {
        googleHomePage().searchFor("calculator");
    }

    @Then("the calculator is displayed")
    public void theCalculatorIsDisplayed() {
        Assert.assertTrue("Google calculator is not displayed", googleCalculatorPage().isDisplayed());
    }

    @Then("the calculator display shows {string}")
    public void theCalculatorDisplayShows(String expected) {
        Assert.assertEquals(expected, googleCalculatorPage().getDisplayValue());
    }
}
