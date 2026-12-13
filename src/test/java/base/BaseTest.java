package base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utils.ConfigReader;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.Map;

public class BaseTest {

    protected AndroidDriver driver;

    @BeforeMethod
    public void setUp() {
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName(ConfigReader.get("platformName"))
                .setAutomationName(ConfigReader.get("automationName"))
                .setDeviceName(ConfigReader.get("deviceName"))
                .setUdid(ConfigReader.get("udid"))
                .setAppPackage(ConfigReader.get("appPackage"))
                .setAppActivity(ConfigReader.get("appActivity"))
                .setNoReset(Boolean.parseBoolean(ConfigReader.get("noReset")));

        try {
            driver = new AndroidDriver(new URL(ConfigReader.get("appiumServerUrl")), options);
        } catch (MalformedURLException exception) {
            throw new IllegalArgumentException("Invalid Appium server URL in config.properties", exception);
        } catch (WebDriverException exception) {
            throw new IllegalStateException(
                    "Could not create an Appium session for device " + ConfigReader.get("udid"), exception);
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (WebDriverException cleanupFailure) {
                throw new IllegalStateException("Could not close the Appium session", cleanupFailure);
            } finally {
                driver = null;
            }
        }
    }

    protected void openDeepLink(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Deep link URL must not be blank");
        }
        driver.executeScript("mobile: deepLink", Map.of(
                "url", url,
                "package", ConfigReader.get("appPackage")
        ));
    }

    protected void restartApplication() {
        String appPackage = ConfigReader.get("appPackage");
        driver.terminateApp(appPackage);
        driver.activateApp(appPackage);
    }

    protected String waitForCurrentPackage(String expectedPackage) {
        WebDriverWait wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(Long.parseLong(ConfigReader.get("explicitWait")))
        );
        try {
            return wait.until(webDriver -> {
                String currentPackage = driver.getCurrentPackage();
                return expectedPackage.equals(currentPackage) ? currentPackage : null;
            });
        } catch (TimeoutException exception) {
            throw new TimeoutException("Expected foreground package " + expectedPackage, exception);
        }
    }
}
