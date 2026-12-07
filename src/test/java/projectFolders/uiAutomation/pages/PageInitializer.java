package projectFolders.uiAutomation.pages;

import projectFolders.uiAutomation.utilities.Utility;

/**
 * Holds one set of page objects per thread (pages are bound to that thread's browser).
 * Step definitions use them through the accessor methods, e.g. googleHomePage().open().
 */
public class PageInitializer extends Utility {

    private static final ThreadLocal<GoogleHomePage> GOOGLE_HOME_PAGE = new ThreadLocal<>();
    private static final ThreadLocal<GoogleCalculatorPage> GOOGLE_CALCULATOR_PAGE = new ThreadLocal<>();

    // Called by Driver.startDriver() after the browser has started
    public static void initialize() {
        GOOGLE_HOME_PAGE.set(new GoogleHomePage());
        GOOGLE_CALCULATOR_PAGE.set(new GoogleCalculatorPage());
    }

    // Called by Driver.closeDriver()
    public static void removePages() {
        GOOGLE_HOME_PAGE.remove();
        GOOGLE_CALCULATOR_PAGE.remove();
    }

    public static GoogleHomePage googleHomePage() {
        return GOOGLE_HOME_PAGE.get();
    }

    public static GoogleCalculatorPage googleCalculatorPage() {
        return GOOGLE_CALCULATOR_PAGE.get();
    }
}
