package projectFolders.uiAutomation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import java.time.Duration;
import java.util.List;

public abstract class BasePage extends PageInitializer {

    private static final Duration DEFAULT_IMPLICIT_WAIT = Duration.ofSeconds(10);

    public BasePage() {
        PageFactory.initElements(getDriver(), this);
    }

    /**
     * Looks for an optional element (cookie banners, pop-ups) without waiting
     * the full implicit wait when it is absent, then restores the implicit wait.
     */
    protected static List<WebElement> findOptionalElements(By locator) {
        getDriver().manage().timeouts().implicitlyWait(Duration.ZERO);
        try {
            return getDriver().findElements(locator);
        } finally {
            getDriver().manage().timeouts().implicitlyWait(DEFAULT_IMPLICIT_WAIT);
        }
    }
}
