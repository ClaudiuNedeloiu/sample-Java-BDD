package projectFolders.uiAutomation.step_definitions;

import io.cucumber.java.DataTableType;
import io.cucumber.java.ParameterType;
import projectFolders.uiAutomation.models.Calculation;
import projectFolders.uiAutomation.models.Operation;

import java.util.Map;

/**
 * Custom types Cucumber uses to convert text from feature files into Java objects.
 */
public class CalculatorParameterTypes {

    // Enables {operation} in step expressions, e.g. "the user calculates {int} {operation} {int}"
    @ParameterType("plus|minus|times|divided by")
    public Operation operation(String text) {
        return Operation.fromText(text);
    }

    // Converts each row of a table with "expression" and "result" columns to a Calculation
    @DataTableType
    public Calculation calculation(Map<String, String> row) {
        return new Calculation(row.get("expression"), row.get("result"));
    }
}
