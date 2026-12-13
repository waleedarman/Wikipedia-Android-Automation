package pages;

import base.BasePage;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ArticlePage extends BasePage {

    @AndroidFindBy(xpath = "//*[@resource-id='pcs']/android.view.View[1]//android.widget.TextView[1]")
    private WebElement articleTitle;

    @AndroidFindBy(xpath = "//*[@resource-id='pcs']/android.view.View[2]//android.widget.TextView")
    private List<WebElement> articleContentText;

    @AndroidFindBy(id = "org.wikipedia:id/page_save")
    private WebElement saveButton;

    @AndroidFindBy(xpath = "//android.widget.TextView[@resource-id='org.wikipedia:id/title' and @text='إزالة من المقالات المحفوظة']"
            + "/ancestor::android.widget.LinearLayout[@clickable='true'][1]")
    private WebElement removeFromSavedArticlesOption;

    public ArticlePage(AndroidDriver driver) {
        super(driver);
    }

    public String getArticleTitle() {
        return getText(articleTitle);
    }

    public boolean isArticleContentLoaded() {
        try {
            return waitUntil(currentDriver -> articleContentText.stream().anyMatch(element -> {
                try {
                    return element.isDisplayed() && !element.getText().isBlank();
                } catch (StaleElementReferenceException expectedDuringContentRendering) {
                    return false;
                }
            }));
        } catch (TimeoutException expectedWhenContentHasNotLoaded) {
            return false;
        }
    }

    public boolean saveCurrentArticle(String expectedTitle) {
        if (expectedTitle == null || expectedTitle.isBlank()) {
            throw new IllegalArgumentException("Expected article title must not be blank");
        }
        click(saveButton);
        try {
            return waitUntil(currentDriver -> currentDriver
                    .findElements(AppiumBy.id("org.wikipedia:id/snackbar_text"))
                    .stream()
                    .anyMatch(message -> message.isDisplayed()
                            && message.getText().contains(expectedTitle)));
        } catch (TimeoutException expectedWhenSaveConfirmationDoesNotAppear) {
            return false;
        }
    }

    public void removeCurrentArticleFromSavedArticles() {
        click(saveButton);
        click(removeFromSavedArticlesOption);
    }
}
