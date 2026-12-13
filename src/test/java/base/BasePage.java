package base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class BasePage {

    private static final double SWIPE_PERCENT = 0.75;
    private static final double SCROLL_PERCENT = 0.80;

    protected final AndroidDriver driver;
    private final WebDriverWait wait;

    public BasePage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(Long.parseLong(ConfigReader.get("explicitWait")))
        );
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public WebElement waitForVisibility(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    public WebElement waitForClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    protected <T> T waitUntil(Function<? super WebDriver, T> condition) {
        return wait.until(condition);
    }

    public void click(WebElement element) {
        waitForClickable(element).click();
    }

    public void type(WebElement element, String text) {
        Objects.requireNonNull(text, "Text to enter must not be null");
        if (text.isBlank()) {
            throw new IllegalArgumentException("Text to enter must not be blank");
        }
        WebElement visibleElement = waitForVisibility(element);
        visibleElement.clear();
        visibleElement.sendKeys(text);
    }

    public String getText(WebElement element) {
        return waitForVisibility(element).getText();
    }

    public boolean isDisplayed(WebElement element) {
        try {
            waitForVisibility(element);
            return true;
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public void swipeRight(WebElement targetElement) {
        Map<String, Object> gestureParameters = new HashMap<>();
        gestureParameters.put("elementId", ((RemoteWebElement) targetElement).getId());
        gestureParameters.put("direction", "right");
        gestureParameters.put("percent", SWIPE_PERCENT);
        driver.executeScript("mobile: swipeGesture", gestureParameters);
    }

    public void swipeLeft(WebElement targetElement) {
        Map<String, Object> gestureParameters = new HashMap<>();
        gestureParameters.put("elementId", ((RemoteWebElement) targetElement).getId());
        gestureParameters.put("direction", "left");
        gestureParameters.put("percent", SWIPE_PERCENT);
        driver.executeScript("mobile: swipeGesture", gestureParameters);
    }

    public boolean scrollDown(WebElement targetElement) {
        return performScroll("down", targetElement);
    }

    public boolean scrollUp(WebElement targetElement) {
        return performScroll("up", targetElement);
    }

    private boolean performScroll(String direction, WebElement targetElement) {
        Map<String, Object> gestureParameters = new HashMap<>();
        gestureParameters.put("elementId", ((RemoteWebElement) targetElement).getId());
        gestureParameters.put("direction", direction);
        gestureParameters.put("percent", SCROLL_PERCENT);
        return Boolean.TRUE.equals(driver.executeScript("mobile: scrollGesture", gestureParameters));
    }

    protected String toXPathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        return "concat('" + value.replace("'", "',\"'\",'") + "')";
    }

}
