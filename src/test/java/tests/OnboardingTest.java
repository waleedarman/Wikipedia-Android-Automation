package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.OnboardingPage;

public class OnboardingTest extends BaseTest {

    private static final int ONBOARDING_SCREEN_COUNT = 4;

    // Requires Wikipedia to be in its initial onboarding state; this test does not reset app data.
    @Test
    public void userCanSwipeThroughOnboardingAndSkipToHome() {
        restartApplication();

        OnboardingPage onboardingPage = new OnboardingPage(driver);
        HomePage homePage = new HomePage(driver);

        Assert.assertTrue(onboardingPage.isOnboardingDisplayed(),
                "The initial Wikipedia onboarding screen should be displayed");

        for (int screen = 1; screen < ONBOARDING_SCREEN_COUNT; screen++) {
            Assert.assertTrue(onboardingPage.swipeToNextScreen(),
                    "A horizontal swipe should advance the onboarding screen");
        }

        for (int screen = 1; screen < ONBOARDING_SCREEN_COUNT; screen++) {
            Assert.assertTrue(onboardingPage.swipeToPreviousScreen(),
                    "A horizontal swipe should return to the previous onboarding screen");
        }

        onboardingPage.skipOnboarding();

        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "The Wikipedia home page should be displayed after skipping onboarding");
    }
}
