package pages;

import base.BasePage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

public class SavedPage extends BasePage {

    private static final String SAVED_ARTICLE_TITLE_ID = "org.wikipedia:id/page_list_item_title";
    private static final String SAVED_LIST_TITLE_ID = "org.wikipedia:id/item_title";
    private static final String EMPTY_LIST_TITLE_ID = "org.wikipedia:id/reading_list_empty_text";
    private static final String SYNC_PROMPT_DISMISS_ID = "android:id/button2";

    @AndroidFindBy(id = SAVED_LIST_TITLE_ID)
    private WebElement defaultSavedListCard;

    @AndroidFindBy(id = "org.wikipedia:id/reading_list_recycler_view")
    private WebElement readingListRecyclerView;

    @AndroidFindBy(id = "org.wikipedia:id/fragment_reading_list_coordinator")
    private WebElement readingListScrollView;

    @AndroidFindBy(id = SYNC_PROMPT_DISMISS_ID)
    private WebElement notNowButton;

    @AndroidFindBy(id = "org.wikipedia:id/empty_title")
    private WebElement noSavedListsMessage;

    public SavedPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean hasDefaultSavedArticlesList() {
        return driver.findElements(AppiumBy.id(SAVED_LIST_TITLE_ID))
                .stream().anyMatch(WebElement::isDisplayed);
    }

    public boolean hasNoSavedLists() {
        return isDisplayed(noSavedListsMessage);
    }

    public void dismissOptionalSyncPrompt() {
        List<WebElement> promptButtons = driver.findElements(AppiumBy.id(SYNC_PROMPT_DISMISS_ID));
        if (promptButtons.stream().anyMatch(WebElement::isDisplayed)) {
            click(notNowButton);
        }
    }

    public void openDefaultSavedArticlesList() {
        dismissOptionalSyncPrompt();
        click(defaultSavedListCard);
        waitUntil(currentDriver -> currentDriver.findElements(AppiumBy.id(SAVED_ARTICLE_TITLE_ID))
                .stream().anyMatch(WebElement::isDisplayed)
                || currentDriver.findElements(AppiumBy.id(EMPTY_LIST_TITLE_ID))
                .stream().anyMatch(WebElement::isDisplayed));
    }

    public void returnToSavedLists() {
        driver.navigate().back();
        waitForVisibility(defaultSavedListCard);
    }

    public boolean isArticlePresent(String articleTitle) {
        waitForVisibility(readingListRecyclerView);
        while (scrollUp(readingListScrollView)) {
            // Start the membership check at the beginning of the complete list.
        }
        do {
            boolean found = driver.findElements(AppiumBy.id(SAVED_ARTICLE_TITLE_ID)).stream()
                    .anyMatch(title -> title.isDisplayed() && articleTitle.equals(title.getText()));
            if (found) {
                return true;
            }
        } while (scrollDown(readingListScrollView));
        return false;
    }

    public void openArticle(String articleTitle) {
        By articleRow = By.xpath(
                "//android.widget.TextView[@resource-id='" + SAVED_ARTICLE_TITLE_ID
                        + "' and @text=" + toXPathLiteral(articleTitle)
                        + "]/ancestor::*[@clickable='true'][1]"
        );
        click(waitUntil(currentDriver -> {
            List<WebElement> matchingRows = currentDriver.findElements(articleRow);
            return matchingRows.stream().filter(WebElement::isDisplayed).findFirst().orElse(null);
        }));
    }

}
