package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.ArticlePage;
import pages.HomePage;
import pages.SearchPage;

public class SearchTest extends BaseTest {

    @Test
    public void canSearchForAndOpenAppiumArticle() {
        restartApplication();

        HomePage homePage = new HomePage(driver);
        homePage.returnToHomePage();
        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "The Wikipedia home page should be displayed before searching");
        homePage.openSearch();

        SearchPage searchPage = new SearchPage(driver);
        searchPage.enterSearchQuery("Appium");
        searchPage.selectEnglishSearchLanguageIfNeeded();
        searchPage.openArticleResult("Appium");

        ArticlePage articlePage = new ArticlePage(driver);
        Assert.assertEquals(articlePage.getArticleTitle(), "Appium",
                "The Appium article should be open");
        Assert.assertTrue(articlePage.isArticleContentLoaded(),
                "The Appium article content should be loaded");
    }
}
