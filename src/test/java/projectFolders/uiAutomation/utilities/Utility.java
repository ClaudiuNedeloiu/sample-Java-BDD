package projectFolders.uiAutomation.utilities;

import org.apache.commons.io.FileUtils;
import org.junit.Assert;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.*;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

public class Utility extends Driver{

    public static void click(WebElement element) {
        waitForClickability(element, 10);
        element.click();
    }

    public static void clickWithActions(WebElement element) {
        waitForClickability(element, 10);
        actions().click(element).build().perform();
    }

    public static void clickWithJS(WebElement element) {
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].scrollIntoView(true);", element);
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();", element);
    }

    public static void clickWithTimeOut(WebElement element, int timeout) {
        for (int i = 0; i < timeout; i++) {
            if (element.isDisplayed()) {
                element.click();
                break;
            } else {
                waitFor(1);
            }
        }
    }

    public static void doubleClickWithActions(WebElement element) {
        waitForClickability(element, 10);
        actions().doubleClick(element).build().perform();
    }

    public static void rightClickWithActions(WebElement element) {
        waitForClickability(element, 10);
        actions().contextClick(element).build().perform();
    }

    public static void clickAndHold(WebElement element) {
        actions().clickAndHold(element).build().perform();
    }

    public static void sendText(WebElement element, String text) {
        element.clear();
        actions().sendKeys(element, text).build().perform();
    }

    public static void dragAndDropWithActions(WebElement sourceElement, WebElement targetElement) {
        actions().clickAndHold(sourceElement).moveToElement(targetElement).release().build().perform();
    }

    public static void releaseElement(WebElement element) {
        actions().release(element).build().perform();
    }

    public static void switchToWindowByIndex(int windowIndex) {
        String originalWindow = getDriver().getWindowHandle();
        Set<String> windowHandles = getDriver().getWindowHandles();
        java.util.List<String> orderedHandles = new ArrayList<>();
        orderedHandles.add(originalWindow);
        for (String handle : windowHandles) {
            if (!handle.equals(originalWindow)) {
                orderedHandles.add(handle);
            }
        }
        getDriver().switchTo().window(orderedHandles.get(windowIndex));
    }

    public static void switchToWindowByTitle(String targetTitle) {
        String origin = getDriver().getWindowHandle();
        for (String handle : getDriver().getWindowHandles()) {
            getDriver().switchTo().window(handle);
            if (getDriver().getTitle().equals(targetTitle)) {
                return;
            }
        }
        getDriver().switchTo().window(origin);
    }

    public static java.util.List<String> getElementsText(java.util.List<WebElement> list) {
        java.util.List<String> elemTexts = new ArrayList<>();
        for (WebElement el : list) {
            elemTexts.add(el.getText());
        }
        return elemTexts;
    }

    public static java.util.List<String> getElementsText(By locator) {

        java.util.List<WebElement> elems = getDriver().findElements(locator);
        java.util.List<String> elemTexts = new ArrayList<>();

        for (WebElement el : elems) {
            elemTexts.add(el.getText());
        }
        return elemTexts;
    }

    public static void verifyElementDisplayed(By by) {
        try {
            Assert.assertTrue("Element is visible: " + by, getDriver().findElement(by).isDisplayed());
        } catch (NoSuchElementException e) {
            e.printStackTrace();
            Assert.fail("Element not found: " + by);
        }
    }

    public static void verifyElementNotDisplayed(By by) {
        try {
            Assert.assertFalse("Element is not visible: " + by, getDriver().findElement(by).isDisplayed());
        } catch (NoSuchElementException e) {
            e.printStackTrace();
        }
    }

    public static void verifyElementDisplayed(WebElement element) {
        try {
            Assert.assertTrue("Element is visible: " + element, element.isDisplayed());
        } catch (NoSuchElementException e) {
            e.printStackTrace();
            Assert.fail("Element not found: " + element);

        }
    }

    public static void verifyElementNotDisplayed(WebElement element) {
        try {
            Assert.assertFalse("Element not visible: " + element, element.isDisplayed());
        } catch (NoSuchElementException e) {
            e.printStackTrace();
        }
    }

    public static JavascriptExecutor getJSObject() {
        JavascriptExecutor js = (JavascriptExecutor) getDriver();

        return js;
    }

    public static void executeJScommand(WebElement element, String command) {
        JavascriptExecutor jse = (JavascriptExecutor) getDriver();
        jse.executeScript(command, element);

    }

    public static void executeJScommand(String command) {
        JavascriptExecutor jse = (JavascriptExecutor) getDriver();
        jse.executeScript(command);

    }

    public static void scrollToElement(WebElement element) {
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    public static void scrollDownByPixels(int pixel) {
        getJSObject().executeScript("window.scrollBy(0," + pixel + ")");
    }

    public static void scrollUpByPixels(int pixel) {
        getJSObject().executeScript("window.scrollBy(0,-" + pixel + ")");
    }

    public static void scrollToBottom() {
        ((JavascriptExecutor) getDriver()).executeScript("window.scrollBy(0,document.body.scrollHeight)");
    }

    public static void hoverOverOnElement(WebElement element) {

        actions().moveToElement(element).perform();
    }

    public static void setAttribute(WebElement element, String attributeName, String attributeValue) {
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].setAttribute(arguments[1], arguments[2]);", element, attributeName, attributeValue);
    }

    //Highlighs an element by changing its background and border color
    public static void highlightElement(WebElement element) {
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].setAttribute('style', 'background: yellow; border: 2px solid red;');", element);
        waitFor(1);
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].removeAttribute('style', 'background: yellow; border: 2px solid red;');", element);
    }

    public static void selectCheckBox(WebElement element, boolean check) {
        if (check) {
            if (!element.isSelected()) {
                element.click();
            }
        } else {
            if (element.isSelected()) {
                element.click();
            }
        }
    }

    public static void selectRadioOrCheckbox(java.util.List<WebElement> listElement, String value) {
        String actualValue;

        for (WebElement el : listElement) {
            actualValue = el.getAttribute("value").trim();
            if (el.isEnabled() && actualValue.equals(value)) {
                el.click();
                break;
            }
        }
    }

    public static void selectDropdownByText(WebElement dropdownElement, String textToSelect) {
        try {
            Select select = new Select(dropdownElement);

            List<WebElement> options = select.getOptions();

            for (WebElement el : options) {
                if (el.getText().equals(textToSelect)) {
                    select.selectByVisibleText(textToSelect);
                    break;
                }
            }
        } catch (UnexpectedTagNameException e) {
            e.printStackTrace();
        }

    }

    public static void selectDropdownByIndex(WebElement dropdownElement, int index) {

        try {
            Select select = new Select(dropdownElement);

            int size = select.getOptions().size();

            if (size > index) {
                select.selectByIndex(index);
            }
        } catch (UnexpectedTagNameException e) {
            e.printStackTrace();
        }

    }

    public static void acceptAlert() {
        try {
            Alert alert = getDriver().switchTo().alert();
            alert.accept();
        } catch (NoAlertPresentException e) {
            e.printStackTrace();
        }
    }

    public static void dismissAlert() {
        try {
            Alert alert = getDriver().switchTo().alert();
            alert.dismiss();
        } catch (NoAlertPresentException e) {
            e.printStackTrace();
        }
    }

    public static String getAlertText() {
        String alertText = null;
        try {
            Alert alert = getDriver().switchTo().alert();
            alertText = alert.getText();
        } catch (NoAlertPresentException e) {
            e.printStackTrace();
        }

        return alertText;
    }

    public static void sendAlertText(String text) {
        try {
            Alert alert = getDriver().switchTo().alert();
            alert.sendKeys(text);
        } catch (NoAlertPresentException e) {
            e.printStackTrace();
        }
    }

    public static void switchToFrame(String nameOrId) {
        try {
            getDriver().switchTo().frame(nameOrId);
        } catch (NoSuchFrameException e) {
            e.printStackTrace();
        }
    }

    public static void switchToFrame(int index) {
        try {
            getDriver().switchTo().frame(index);
        } catch (NoSuchFrameException e) {
            e.printStackTrace();
        }
    }

    public static void switchToFrame(WebElement element) {
        try {
            getDriver().switchTo().frame(element);
        } catch (NoSuchFrameException e) {
            e.printStackTrace();
        }

    }

    public static void switchToChildWindow() {
        String mainWindow = getDriver().getWindowHandle();
        Set<String> windows = getDriver().getWindowHandles();

        for (String window : windows) {
            if (!window.equals(mainWindow)) {
                getDriver().switchTo().window(window);
            }
        }

    }

    public static String getValidationErrorMessage(WebElement element) {
        String message = element.getAttribute("validationMessage");
        return message;
    }

    /**
     * Folder for this test run: test-output/Screenshots/run_<timestamp>.
     * Computed once, when the run starts, and shared by every scenario and thread of the run,
     * so a whole suite (e.g. one "mvn test") puts all its screenshots in the same folder.
     */
    private static final String RUN_FOLDER =
            "run_" + new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());

    public static File getRunScreenshotsFolder() {
        return new File(System.getProperty("user.dir"), "test-output/Screenshots/" + RUN_FOLDER);
    }

    /**
     * Saves a screenshot as run_<timestamp>/<name>_<HH-mm-ss_SSS>.png and returns its bytes
     * (so it can also be attached to the Cucumber report).
     * Characters Windows does not allow in file names (\ / : * ? " < > |) become "_".
     */
    public static byte[] takeScreenshot(String name) {
        byte[] picBytes = ((TakesScreenshot) getDriver()).getScreenshotAs(OutputType.BYTES);
        String safeName = name.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        String time = new SimpleDateFormat("HH-mm-ss_SSS").format(new Date());
        File destination = new File(getRunScreenshotsFolder(), safeName + "_" + time + ".png");
        try {
            FileUtils.writeByteArrayToFile(destination, picBytes);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return picBytes;
    }

    public static void waitFor(int seconds) {
        try {
            Thread.sleep(seconds * 1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static WebElement waitForVisibility(WebElement element, int timeToWaitInSec) {
        WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(timeToWaitInSec));
        wait.until(ExpectedConditions.visibilityOf(element));
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    public static WebElement waitForVisibility(By locator, int timeout) {
        WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickability(WebElement locator, int timeout) {
        WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static void waitForPresenceOfElement(By by, long time) {
        new WebDriverWait(getDriver(), Duration.ofSeconds(time)).until(ExpectedConditions.presenceOfElementLocated(by));
    }

    public static void waitForPageToLoad(long timeOutInSeconds) {
        ExpectedCondition<Boolean> expectation = new ExpectedCondition<Boolean>() {
            public Boolean apply(WebDriver driver) {
                return ((JavascriptExecutor) getDriver()).executeScript("return document.readyState").equals("complete");
            }
        };
        try {
            WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(timeOutInSeconds));
            wait.until(expectation);
        } catch (Throwable error) {
            error.printStackTrace();
        }
    }

    public static boolean isElementAvailable(By by) {
        getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(1));
        try {
            if (getDriver().findElement(by).isDisplayed()) {
                System.out.println(by.toString() + " element found");
                return true;
            }
        } catch (NoSuchElementException e) {
            System.out.println(by.toString() + " element not found");
            return false;
        }
        return false;
    }

}
