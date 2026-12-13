package pages;

import base.BasePage;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

import java.util.List;

public class SearchPage extends BasePage {

    private static final By ENGLISH_CODE = By.xpath(
            "//android.widget.TextView[@resource-id='org.wikipedia:id/langCodeText' and @text='EN']");
    private static final By ADD_LANGUAGE_ROW = By.xpath(
            "//android.widget.LinearLayout[@clickable='true']"
                    + "[.//android.widget.TextView[@resource-id='org.wikipedia:id/wiki_language_title' and @text='إضافة لغة']]");
    private static final By AVAILABLE_ENGLISH_ROW = By.xpath(
            "//android.view.View[@clickable='true'][.//android.widget.TextView[@text='English']]");

    @AndroidFindBy(id = "org.wikipedia:id/search_src_text")
    private WebElement searchField;

    @AndroidFindBy(id = "org.wikipedia:id/fragment_search_results")
    private WebElement searchResultsContainer;

    @AndroidFindBy(id = "org.wikipedia:id/search_lang_button")
    private WebElement searchLanguageButton;

    public SearchPage(AndroidDriver driver) {
        super(driver);
    }

    public void enterSearchQuery(String query) {
        type(searchField, query);
    }

    public void selectEnglishSearchLanguageIfNeeded() {
        if (!isEnglishCodeVisible()) {
            click(searchLanguageButton);
            if (!isEnglishCodeVisible()) {
                click(waitUntil(currentDriver -> currentDriver.findElements(ADD_LANGUAGE_ROW)
                        .stream().filter(WebElement::isDisplayed).findFirst().orElse(null)));
                click(waitUntil(currentDriver -> currentDriver.findElements(AVAILABLE_ENGLISH_ROW)
                        .stream().filter(WebElement::isDisplayed).findFirst().orElse(null)));
            }
            driver.navigate().back();
        }

        if (!isEnglishSelected()) {
            WebElement englishChip = waitUntil(currentDriver -> currentDriver.findElements(ENGLISH_CODE)
                    .stream().filter(WebElement::isDisplayed).findFirst().orElse(null));
            click(englishChip);
            waitUntil(currentDriver -> currentDriver.findElements(ENGLISH_CODE)
                    .stream().anyMatch(element -> element.isDisplayed() && element.isSelected()));
        }
    }

    private boolean isEnglishSelected() {
        try {
            return driver.findElements(ENGLISH_CODE).stream()
                    .filter(WebElement::isDisplayed)
                    .anyMatch(element -> Boolean.parseBoolean(element.getAttribute("selected")));
        } catch (StaleElementReferenceException expectedDuringRefresh) {
            return false;
        }
    }

    private boolean isEnglishCodeVisible() {
        return driver.findElements(ENGLISH_CODE).stream().anyMatch(WebElement::isDisplayed);
    }

    private WebElement waitForMatchingResult(String articleTitle) {
        String exactTitle = toXPathLiteral(articleTitle);
        By resultRow = By.xpath(
                ".//android.view.View[@clickable='true'][.//android.widget.TextView[@text="
                        + exactTitle + "]]"
        );
        WebElement visibleResults = waitForVisibility(searchResultsContainer);
        return waitUntil(currentDriver -> {
            List<WebElement> matches = visibleResults.findElements(resultRow);
            return matches.stream().filter(WebElement::isDisplayed).findFirst().orElse(null);
        });
    }

    public void openArticleResult(String articleTitle) {
        click(waitForMatchingResult(articleTitle));
    }
}
