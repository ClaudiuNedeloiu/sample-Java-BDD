package projectFolders.uiAutomation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The calculator widget Google shows at the top of the results for "calculator"
 * (or for any search that is a math expression, e.g. "12*3").
 */
public class GoogleCalculatorPage extends BasePage {

    // The calculator widget: nearest ancestor of the display that also contains the keys
    private static final By CALCULATOR =
            By.xpath("//span[@id='cwos']/ancestor::div[.//div[@role='button']][1]");

    private static final By CLEAR_KEY =
            By.xpath(".//div[@role='button' and (normalize-space(.)='AC' or normalize-space(.)='CE')]");

    // Logical key (what we write in feature files) -> {visible label, aria-label} on Google's widget
    private static final Map<String, String[]> KEYS = new LinkedHashMap<>();

    static {
        for (char c = '0'; c <= '9'; c++) {
            KEYS.put(String.valueOf(c), new String[]{String.valueOf(c), String.valueOf(c)});
        }
        KEYS.put(".", new String[]{".", "point"});
        KEYS.put("+", new String[]{"+", "plus"});
        KEYS.put("-", new String[]{"−", "minus"});      // −
        KEYS.put("*", new String[]{"×", "multiply"});   // ×
        KEYS.put("/", new String[]{"÷", "divide"});     // ÷
        KEYS.put("=", new String[]{"=", "equals"});
        KEYS.put("(", new String[]{"(", "left parenthesis"});
        KEYS.put(")", new String[]{")", "right parenthesis"});
        KEYS.put("%", new String[]{"%", "percent"});
        KEYS.put("sqrt", new String[]{"√", "square root"}); // √
    }

    // Display that shows the current input / result (starts at "0")
    @FindBy(id = "cwos")
    public WebElement display;

    public boolean isDisplayed() {
        return waitForVisibility(display, 10).isDisplayed();
    }

    /**
     * Display text normalised for assertions: Unicode minus becomes "-",
     * thousands separators and spaces are removed.
     */
    public String getDisplayValue() {
        return display.getText()
                .replace('−', '-')
                .replace(",", "")
                .replace(" ", "")
                .replace(" ", "")
                .trim();
    }

    /**
     * Clicks a calculator key by its logical name: "0"-"9", ".", "+", "-", "*", "/",
     * "=", "(", ")", "%", "sqrt".
     */
    public void pressKey(String key) {
        String[] labels = KEYS.get(key);
        if (labels == null) {
            throw new IllegalArgumentException("Unknown calculator key '" + key + "'. Known keys: " + KEYS.keySet());
        }
        By locator = By.xpath(".//div[@role='button' and (normalize-space(.)='" + labels[0]
                + "' or @aria-label='" + labels[1] + "')]");
        click(calculator().findElement(locator));
    }

    /**
     * Types an expression such as "(12 + 8) * 3 - 10=" key by key. Whitespace is ignored.
     */
    public void enterExpression(String expression) {
        for (char c : expression.toCharArray()) {
            if (Character.isWhitespace(c)) {
                continue;
            }
            pressKey(c == '√' ? "sqrt" : String.valueOf(c));
        }
    }

    /**
     * Presses AC/CE until the display is back to "0".
     */
    public void clear() {
        for (int i = 0; i < 3 && !"0".equals(getDisplayValue()); i++) {
            click(calculator().findElement(CLEAR_KEY));
        }
    }

    private WebElement calculator() {
        return getDriver().findElement(CALCULATOR);
    }
}
