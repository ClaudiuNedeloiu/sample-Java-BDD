package projectFolders.uiAutomation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.WebDriverWait;
import projectFolders._projectUtilities.ConfigurationReader;
import projectFolders._projectUtilities.Log;

import java.time.Duration;
import java.util.List;

public class GoogleHomePage extends BasePage {

    // "Accept all" button on Google's cookie consent dialog (shown in the EU/UK)
    private static final By ACCEPT_ALL_COOKIES = By.id("L2AGLb");

    // Google's "unusual traffic" / "I'm not a robot" page lives under google.com/sorry/...
    private static final String CAPTCHA_URL_PART = "/sorry/";

    @FindBy(name = "q")
    public WebElement searchBox;

    /**
     * Opens google.com (unless the browser is already on the Google home page)
     * and dismisses the cookie dialog if it appears.
     */
    public void open() {
        String homeUrl = ConfigurationReader.get("googleUrl");
        String currentUrl = getDriver().getCurrentUrl();
        boolean onHomePage = currentUrl.startsWith(homeUrl)
                && !currentUrl.contains("/search")
                && !currentUrl.contains(CAPTCHA_URL_PART);
        if (!onHomePage) {
            getDriver().get(homeUrl);
        }
        waitForManualCaptchaIfPresent();
        acceptCookiesIfPresent();
    }

    public void acceptCookiesIfPresent() {
        List<WebElement> buttons = findOptionalElements(ACCEPT_ALL_COOKIES);
        if (!buttons.isEmpty() && buttons.get(0).isDisplayed()) {
            click(buttons.get(0));
        }
    }

    public void searchFor(String text) {
        waitForVisibility(searchBox, 10);
        searchBox.clear();
        searchBox.sendKeys(text + Keys.ENTER);
        waitForManualCaptchaIfPresent();
    }

    /**
     * If Google shows its CAPTCHA page, waits for a person to solve it in the browser window
     * (captchaWaitSeconds in configuration.properties). In headless mode, or with
     * captchaWaitSeconds=0, the test fails right away with a clear message.
     */
    public void waitForManualCaptchaIfPresent() {
        if (!getDriver().getCurrentUrl().contains(CAPTCHA_URL_PART)) {
            return;
        }
        String browser = String.valueOf(ConfigurationReader.get("browser"));
        String configured = ConfigurationReader.get("captchaWaitSeconds");
        int seconds = configured == null ? 0 : Integer.parseInt(configured.trim());

        if (browser.contains("headless") || seconds <= 0) {
            throw new IllegalStateException("Google showed its CAPTCHA page (\"unusual traffic\"). "
                    + "Run fewer tests, wait a while, or run with a visible browser and captchaWaitSeconds > 0 to solve it manually.");
        }

        Log.warn("Google CAPTCHA detected - solve it in the browser window within " + seconds + " seconds.");
        try {
            new WebDriverWait(getDriver(), Duration.ofSeconds(seconds))
                    .until(driver -> !driver.getCurrentUrl().contains(CAPTCHA_URL_PART));
        } catch (TimeoutException e) {
            throw new IllegalStateException("The Google CAPTCHA was not solved within " + seconds + " seconds.", e);
        }
        Log.info("CAPTCHA solved, continuing the test.");
    }
}
