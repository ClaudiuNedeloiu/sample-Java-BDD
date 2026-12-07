package projectFolders.apiAutomation.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.junit.Assert;
import projectFolders.apiAutomation.clients.MathJsClient;

import java.util.List;

public class MathJsStepDefs {

    private static final String SCHEMAS = "projectResources/apiResources/schemas/";

    private Scenario scenario;
    private Response response;

    @Before
    public void keepScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    // ---------- requests ----------

    @When("the client evaluates {string} with a GET request")
    public void theClientEvaluatesWithAGetRequest(String expression) {
        response = MathJsClient.evaluateWithGet(expression);
        logResponse();
    }

    @When("the client evaluates {string} with a GET request and precision {int}")
    public void theClientEvaluatesWithPrecision(String expression, int precision) {
        response = MathJsClient.evaluateWithGet(expression, precision);
        logResponse();
    }

    @When("the client evaluates {string} with a POST request")
    public void theClientEvaluatesWithAPostRequest(String expression) {
        response = MathJsClient.evaluateWithPost(expression);
        logResponse();
    }

    // One-column data table -> List<String> -> JSON array in the request body
    @When("the client evaluates these expressions with a POST request:")
    public void theClientEvaluatesTheseExpressions(List<String> expressions) {
        response = MathJsClient.evaluateWithPost(expressions);
        logResponse();
    }

    // ---------- status, headers, timing ----------

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expected) {
        Assert.assertEquals("Status code", expected, response.statusCode());
    }

    @Then("the response content type should contain {string}")
    public void theResponseContentTypeShouldContain(String expected) {
        Assert.assertTrue("Content-Type was: " + response.contentType(), response.contentType().contains(expected));
    }

    @Then("the response time should be below {long} milliseconds")
    public void theResponseTimeShouldBeBelow(long maxMillis) {
        Assert.assertTrue("Response took " + response.time() + " ms", response.time() < maxMillis);
    }

    // ---------- plain-text body (GET) ----------

    @Then("the response body should be {string}")
    public void theResponseBodyShouldBe(String expected) {
        Assert.assertEquals(expected, response.asString().trim());
    }

    @Then("the response body should contain {string}")
    public void theResponseBodyShouldContain(String expected) {
        String body = response.asString();
        Assert.assertTrue("Body was: " + body, body.contains(expected));
    }

    // ---------- JSON body (POST) ----------

    @Then("the result should be {string}")
    public void theResultShouldBe(String expected) {
        Assert.assertEquals(expected, response.jsonPath().getString("result"));
    }

    @Then("the results should be:")
    public void theResultsShouldBe(List<String> expected) {
        Assert.assertEquals(expected, response.jsonPath().getList("result", String.class));
    }

    @Then("the response error should be null")
    public void theResponseErrorShouldBeNull() {
        Assert.assertNull(response.jsonPath().getString("error"));
    }

    @Then("the response error should contain {string}")
    public void theResponseErrorShouldContain(String expected) {
        String error = response.jsonPath().getString("error");
        Assert.assertTrue("Error was: " + error, error != null && error.contains(expected));
    }

    @Then("the response should match the JSON schema {string}")
    public void theResponseShouldMatchTheJsonSchema(String schemaFile) {
        response.then().assertThat().body(JsonSchemaValidator.matchesJsonSchemaInClasspath(SCHEMAS + schemaFile));
    }

    private void logResponse() {
        scenario.log(response.statusCode() + " (" + response.time() + " ms): " + response.asString());
    }
}
