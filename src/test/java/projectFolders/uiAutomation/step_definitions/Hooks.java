package projectFolders.uiAutomation.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import projectFolders._projectUtilities.ConfigurationReader;
import projectFolders._projectUtilities.Log;
import projectFolders.uiAutomation.pages.PageInitializer;
import projectFolders.uiAutomation.utilities.Driver;
import projectFolders.uiAutomation.utilities.Utility;

import java.net.URI;

public class Hooks extends Log {

    // Feature file whose scenarios the current thread's browser belongs to
    private static final ThreadLocal<URI> CURRENT_FEATURE = new ThreadLocal<>();

    @Override
    public void startTestCase() {
        Log.info("---------------------------------------------------------------------------------------");
        Log.info("***********************     UI TEST STARTED    **************************");
        Log.info("---------------------------------------------------------------------------------------");
    }

    public void endTestCase() {
        Log.info("---------------------------------------------------------------------------------------");
        Log.info("***********************     UI TEST ENDED    **************************");
        Log.info("---------------------------------------------------------------------------------------");
    }

    /**
     * Runs before any other @Before hook. How long a browser lives is set by browserScope
     * in configuration.properties:
     *   run      - one browser for the whole run, reused across all features (default)
     *   feature  - a new browser for every feature file
     *   scenario - a new browser for every scenario
     * In parallel runs each thread has its own browser. Every scenario starts from google.com.
     */
    @Before(order = 0)
    public void setUp(Scenario scenario) {
        startTestCase();

        URI feature = scenario.getUri();
        if ("feature".equals(browserScope()) && !feature.equals(CURRENT_FEATURE.get())) {
            Driver.closeDriver(); // browser of the previous feature (no-op for the first one)
        }
        CURRENT_FEATURE.set(feature);

        // Reuses this thread's browser if it is still alive, otherwise starts a new one
        Driver.startDriver();

        PageInitializer.googleHomePage().open();
    }

    private static String browserScope() {
        String scope = ConfigurationReader.get("browserScope");
        return scope == null ? "run" : scope.trim().toLowerCase();
    }

    @After
    public void tearDown(Scenario scenario) {
        if (scenario.isFailed()) {
            Log.info("---------------------------------------------------------------------------------------");
            Log.error("***********************     UI TEST FAILED    **************************");
            Log.info("---------------------------------------------------------------------------------------");
            // saved in test-output/Screenshots/run_<timestamp>/ and attached to the report
            byte[] picture = Utility.takeScreenshot(scenario.getName());
            scenario.attach(picture, "image/png", scenario.getName());
        } else {
            Log.info("---------------------------------------------------------------------------------------");
            Log.info("***********************     UI TEST PASSED    **************************");
            Log.info("---------------------------------------------------------------------------------------");
        }
        endTestCase();

        if ("scenario".equals(browserScope())) {
            Driver.closeDriver();
            CURRENT_FEATURE.remove();
        }
    }

    // Runs once, after all scenarios: closes every browser still open
    @AfterAll
    public static void closeAllBrowsers() {
        Driver.closeAllDrivers();
    }
}
