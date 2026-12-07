package projectFolders.uiAutomation.step_definitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.Assert;
import projectFolders.uiAutomation.pages.PageInitializer;

/**
 * Steps for the Romanian feature file. Only the step text matters for matching,
 * so the English annotations work with Romanian text.
 */
public class CalculatorRoStepDefs extends PageInitializer {

    @Given("utilizatorul are calculatorul Google deschis")
    public void utilizatorulAreCalculatorulGoogleDeschis() {
        googleHomePage().open();
        googleHomePage().searchFor("calculator");
        Assert.assertTrue("Calculatorul Google nu este afisat", googleCalculatorPage().isDisplayed());
    }

    @When("utilizatorul calculeaza {string}")
    public void utilizatorulCalculeaza(String expresie) {
        googleCalculatorPage().enterExpression(expresie + "=");
    }

    @Then("rezultatul afisat este {string}")
    public void rezultatulAfisatEste(String rezultat) {
        Assert.assertEquals(rezultat, googleCalculatorPage().getDisplayValue());
    }
}
