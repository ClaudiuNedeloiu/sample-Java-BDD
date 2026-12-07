package projectFolders.uiAutomation.models;

/**
 * One row of a data table with "expression" and "result" columns,
 * converted by the @DataTableType in CalculatorParameterTypes.
 */
public class Calculation {

    private final String expression;
    private final String expectedResult;

    public Calculation(String expression, String expectedResult) {
        this.expression = expression;
        this.expectedResult = expectedResult;
    }

    public String getExpression() {
        return expression;
    }

    public String getExpectedResult() {
        return expectedResult;
    }

    @Override
    public String toString() {
        return expression + " = " + expectedResult;
    }
}
