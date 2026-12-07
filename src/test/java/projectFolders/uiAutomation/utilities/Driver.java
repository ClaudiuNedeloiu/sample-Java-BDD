package projectFolders.uiAutomation.utilities;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.ie.InternetExplorerDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.safari.SafariDriver;
import projectFolders._projectUtilities.ConfigurationReader;
import projectFolders.uiAutomation.pages.PageInitializer;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One WebDriver per thread, so scenarios can safely run in parallel:
 * each thread (scenario) gets its own browser.
 */
public class Driver {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    // Every browser started by any thread, so they can all be closed at the end of the run
    private static final List<WebDriver> ALL_DRIVERS = Collections.synchronizedList(new ArrayList<>());

    /**
     * Starts a browser for the current thread. Called by Hooks before every scenario.
     * If this thread already has a browser that still responds, it is reused and no new one is opened;
     * if it was closed or crashed, it is cleaned up and replaced.
     */
    public static void startDriver() {
        WebDriver existing = DRIVER.get();
        if (existing != null) {
            if (isAlive(existing)) {
                return;
            }
            closeDriver();
        }
        String browser = ConfigurationReader.get("browser");
        WebDriver driver;
        switch (browser == null ? "" : browser.trim()) {
            case "chrome":
                driver = new ChromeDriver();
                break;
            case "chrome-headless":
                driver = new ChromeDriver(new ChromeOptions().addArguments("--headless=new"));
                break;
            case "firefox":
                driver = new FirefoxDriver();
                break;
            case "firefox-headless":
                driver = new FirefoxDriver(new FirefoxOptions().addArguments("--headless"));
                break;
            case "ie":
                if (!System.getProperty("os.name").toLowerCase().contains("windows"))
                    throw new WebDriverException("Your OS doesn't support Internet Explorer");
                driver = new InternetExplorerDriver();
                break;
            case "edge":
                driver = new EdgeDriver();
                break;
            case "safari":
                if (!System.getProperty("os.name").toLowerCase().contains("mac"))
                    throw new WebDriverException("Your OS doesn't support Safari");
                driver = new SafariDriver();
                break;
            default:
                throw new IllegalStateException("Unsupported browser in configuration.properties: '" + browser + "'");
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
        DRIVER.set(driver);
        ALL_DRIVERS.add(driver);
        PageInitializer.initialize();
    }

    /**
     * The browser of the current thread.
     */
    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No browser for this thread. Driver.startDriver() runs in the Hooks @Before.");
        }
        return driver;
    }

    // A browser counts as alive if it still answers a simple command
    private static boolean isAlive(WebDriver driver) {
        try {
            driver.getWindowHandle();
            return true;
        } catch (WebDriverException e) {
            return false;
        }
    }

    public static Actions actions() {
        return new Actions(getDriver());
    }

    /**
     * Quits the browser of the current thread.
     */
    public static void closeDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (RuntimeException ignored) {
                // browser already closed or crashed
            } finally {
                ALL_DRIVERS.remove(driver);
                DRIVER.remove();
                PageInitializer.removePages();
            }
        }
    }

    /**
     * Quits every browser still open, whichever thread started it. Called once at the end of the run.
     */
    public static void closeAllDrivers() {
        synchronized (ALL_DRIVERS) {
            for (WebDriver driver : ALL_DRIVERS) {
                try {
                    driver.quit();
                } catch (RuntimeException ignored) {
                    // browser already gone
                }
            }
            ALL_DRIVERS.clear();
        }
        DRIVER.remove();
        PageInitializer.removePages();
    }
}
