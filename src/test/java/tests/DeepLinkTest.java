package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.ArticlePage;
import pages.HomePage;
import utils.ConfigReader;


public class DeepLinkTest extends BaseTest {

    @Test
    public void opensAppiumArticleDirectlyFromItsDeepLink() {
        String appPackage = ConfigReader.get("appPackage");
        restartApplication();

        HomePage homePage = new HomePage(driver);
        homePage.returnToHomePage();
        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "Wikipedia should start at Home before opening the deep link");

        openDeepLink(ConfigReader.get("appiumDeepLinkUrl"));

        waitForCurrentPackage(appPackage);
        Assert.assertEquals(driver.getCurrentPackage(), appPackage,
                "The deep link should open inside Wikipedia");

        ArticlePage articlePage = new ArticlePage(driver);
        Assert.assertEquals(articlePage.getArticleTitle(), "Appium",
                "The Appium article should be displayed");
        Assert.assertTrue(articlePage.isArticleContentLoaded(),
                "The Appium article body should be loaded");
    }
}
