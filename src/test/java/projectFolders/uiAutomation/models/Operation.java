package projectFolders.uiAutomation.models;

/**
 * Arithmetic operations as they are written in feature files ("plus", "divided by", ...),
 * converted by the {operation} custom parameter type.
 */
public enum Operation {
    PLUS("plus", "+"),
    MINUS("minus", "-"),
    TIMES("times", "*"),
    DIVIDED_BY("divided by", "/");

    private final String text;
    private final String key;

    Operation(String text, String key) {
        this.text = text;
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public static Operation fromText(String text) {
        for (Operation operation : values()) {
            if (operation.text.equals(text)) {
                return operation;
            }
        }
        throw new IllegalArgumentException("Unknown operation: " + text);
    }
}
