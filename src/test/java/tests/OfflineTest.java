package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.ArticlePage;
import pages.HomePage;
import pages.SavedPage;
import pages.SearchPage;
import utils.ConfigReader;
import utils.NetworkManager;

import java.io.IOException;
import java.util.List;

public class OfflineTest extends BaseTest {

    private static final List<String> ARTICLE_CANDIDATES =
            List.of("Software testing", "Quality assurance", "WebDriver");

    @Test
    public void opensSavedArticleWhileDeviceIsOffline() throws IOException {
        try (NetworkManager network = new NetworkManager(ConfigReader.get("udid"))) {
            Assert.assertTrue(network.isInternetAvailable(), "An internet connection is required to save an article");

            restartApplication();
            HomePage homePage = new HomePage(driver);
            homePage.returnToHomePage();
            Assert.assertTrue(homePage.isHomePageDisplayed(), "Wikipedia should start on Home");
            homePage.openSavedArticles();

            SavedPage savedPage = new SavedPage(driver);
            savedPage.dismissOptionalSyncPrompt();
            String testArticle;
            if (savedPage.hasDefaultSavedArticlesList()) {
                savedPage.openDefaultSavedArticlesList();
                testArticle = null;
                for (String candidate : ARTICLE_CANDIDATES) {
                    if (!savedPage.isArticlePresent(candidate)) {
                        testArticle = candidate;
                        break;
                    }
                }
                if (testArticle == null) {
                    throw new AssertionError("No unused test article is available");
                }
                savedPage.returnToSavedLists();
            } else {
                Assert.assertTrue(savedPage.hasNoSavedLists(),
                        "Cannot verify article ownership because the Saved screen is not empty");
                testArticle = ARTICLE_CANDIDATES.get(0);
            }

            homePage.openExploreTab();
            homePage.openSearch();
            SearchPage searchPage = new SearchPage(driver);
            searchPage.enterSearchQuery(testArticle);
            searchPage.selectEnglishSearchLanguageIfNeeded();
            searchPage.openArticleResult(testArticle);

            ArticlePage articlePage = new ArticlePage(driver);
            Assert.assertEquals(articlePage.getArticleTitle(), testArticle);
            Assert.assertTrue(articlePage.isArticleContentLoaded(), "The article should load while online");
            Assert.assertTrue(articlePage.saveCurrentArticle(testArticle), "Wikipedia should confirm saving the article");

            restartApplication();
            homePage = new HomePage(driver);
            homePage.returnToHomePage();
            homePage.openSavedArticles();
            savedPage = new SavedPage(driver);
            savedPage.openDefaultSavedArticlesList();
            Assert.assertTrue(savedPage.isArticlePresent(testArticle), "The article should appear in Saved Articles");
            savedPage.returnToSavedLists();

            homePage.openExploreTab();
            driver.terminateApp(ConfigReader.get("appPackage"));
            network.disableWifiAndMobileData();
            Assert.assertTrue(network.isNetworkDisabled(), "Wi-Fi and mobile data should be off");

            driver.activateApp(ConfigReader.get("appPackage"));
            new HomePage(driver).openSavedArticles();
            savedPage = new SavedPage(driver);
            savedPage.openDefaultSavedArticlesList();
            Assert.assertTrue(savedPage.isArticlePresent(testArticle), "The saved article should remain listed offline");
            savedPage.openArticle(testArticle);

            articlePage = new ArticlePage(driver);
            Assert.assertEquals(articlePage.getArticleTitle(), testArticle);
            Assert.assertTrue(articlePage.isArticleContentLoaded(), "The saved article should open offline");
            articlePage.removeCurrentArticleFromSavedArticles();
        }
    }
}
