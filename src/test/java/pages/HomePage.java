package pages;

import base.BasePage;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

public class HomePage extends BasePage {

    @AndroidFindBy(id = "org.wikipedia:id/nav_tab_explore")
    private WebElement exploreTab;

    @AndroidFindBy(id = "org.wikipedia:id/closeButton")
    private WebElement welcomeDialogCloseButton;

    @AndroidFindBy(id = "org.wikipedia:id/search_container")
    private WebElement searchContainer;

    @AndroidFindBy(id = "org.wikipedia:id/nav_tab_reading_lists")
    private WebElement savedArticlesTab;

    public HomePage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isHomePageDisplayed() {
        waitUntil(currentDriver ->
                currentDriver.findElements(AppiumBy.id("org.wikipedia:id/nav_tab_explore"))
                        .stream().anyMatch(WebElement::isDisplayed)
                        || currentDriver.findElements(AppiumBy.id("org.wikipedia:id/closeButton"))
                        .stream().anyMatch(WebElement::isDisplayed)
        );

        if (driver.findElements(AppiumBy.id("org.wikipedia:id/closeButton"))
                .stream().anyMatch(WebElement::isDisplayed)) {
            click(welcomeDialogCloseButton);
        }

        return waitUntil(currentDriver -> currentDriver
                .findElements(AppiumBy.id("org.wikipedia:id/nav_tab_explore"))
                .stream().anyMatch(tab -> tab.isDisplayed() && tab.isSelected()));
    }

    public void returnToHomePage() {
        for (int attempt = 0; attempt < 3; attempt++) {
            if (driver.findElements(AppiumBy.id("org.wikipedia:id/closeButton"))
                    .stream().anyMatch(WebElement::isDisplayed)) {
                click(welcomeDialogCloseButton);
                continue;
            }

            if (driver.findElements(AppiumBy.id("org.wikipedia:id/nav_tab_explore"))
                    .stream().anyMatch(WebElement::isDisplayed)) {
                if (!exploreTab.isSelected()) {
                    click(exploreTab);
                }
                waitUntil(currentDriver -> currentDriver
                        .findElements(AppiumBy.id("org.wikipedia:id/nav_tab_explore"))
                        .stream().anyMatch(tab -> tab.isDisplayed() && tab.isSelected()));
                return;
            }
            driver.navigate().back();
        }
        throw new TimeoutException("Wikipedia Home was not reached after three navigation attempts");
    }

    public void openSearch() {
        click(searchContainer);
    }

    public void openExploreTab() {
        click(exploreTab);
    }

    public void openSavedArticles() {
        click(savedArticlesTab);
    }
}
