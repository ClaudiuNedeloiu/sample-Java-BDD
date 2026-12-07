package projectFolders.apiAutomation.clients;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import projectFolders._projectUtilities.ConfigurationReader;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Client for the public math.js REST API (https://api.mathjs.org).
 * GET  /v4/?expr=2*(7-3)                -> plain-text result, e.g. "8"
 * POST /v4/  {"expr": [...], "precision": n} -> {"result": [...], "error": null}
 */
public class MathJsClient {

    private static RequestSpecification request() {
        return given()
                .baseUri(ConfigurationReader.get("mathjsUrl"))
                .log().method()
                .log().uri();
    }

    /**
     * GET with the expression as a query parameter. The expression is encoded by hand because
     * REST Assured leaves "+" unencoded, and the server would read it as a space.
     */
    public static Response evaluateWithGet(String expression) {
        return request()
                .urlEncodingEnabled(false)
                .queryParam("expr", encode(expression))
                .get();
    }

    public static Response evaluateWithGet(String expression, int precision) {
        return request()
                .urlEncodingEnabled(false)
                .queryParam("expr", encode(expression))
                .queryParam("precision", precision)
                .get();
    }

    /**
     * POST with a JSON body. expression can be one String or a List of Strings.
     */
    public static Response evaluateWithPost(Object expression) {
        Map<String, Object> body = new HashMap<>();
        body.put("expr", expression);
        return request()
                .contentType(ContentType.JSON)
                .body(body)
                .post();
    }

    /**
     * Shortcut for other tests (e.g. UI vs API): returns the result of a valid expression.
     */
    public static String evaluate(String expression) {
        Response response = evaluateWithGet(expression);
        if (response.statusCode() != 200) {
            throw new IllegalStateException("math.js could not evaluate '" + expression + "': "
                    + response.statusCode() + " " + response.asString());
        }
        return response.asString().trim();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
