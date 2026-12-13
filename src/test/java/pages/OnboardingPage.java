package pages;

import base.BasePage;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

public class OnboardingPage extends BasePage {

    @AndroidFindBy(id = "org.wikipedia:id/fragment_pager")
    private WebElement onboardingPager;

    @AndroidFindBy(id = "org.wikipedia:id/view_onboarding_page_indicator")
    private WebElement pageIndicator;

    @AndroidFindBy(id = "org.wikipedia:id/fragment_onboarding_skip_button")
    private WebElement skipButton;

    public OnboardingPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isOnboardingDisplayed() {
        return isDisplayed(onboardingPager)
                && isDisplayed(pageIndicator)
                && isDisplayed(skipButton);
    }

    public boolean swipeToNextScreen() {
        String startingPage = getPageIndicatorDescription();

        // The inspected Arabic onboarding uses RTL ordering, so forward is a right swipe.
        swipeRight(onboardingPager);
        return hasPageChanged(startingPage);
    }

    public boolean swipeToPreviousScreen() {
        String startingPage = getPageIndicatorDescription();
        swipeLeft(onboardingPager);
        return hasPageChanged(startingPage);
    }

    private String getPageIndicatorDescription() {
        String description = waitForVisibility(pageIndicator).getAttribute("contentDescription");
        if (description == null || description.isBlank()) {
            throw new IllegalStateException("The onboarding page indicator has no description");
        }
        return description;
    }

    public void skipOnboarding() {
        click(skipButton);
    }

    private boolean hasPageChanged(String startingPage) {
        try {
            return waitUntil(currentDriver -> {
                try {
                    String currentPage = pageIndicator.getAttribute("contentDescription");
                    return currentPage != null && !currentPage.equals(startingPage);
                } catch (StaleElementReferenceException expectedDuringPagerTransition) {
                    return false;
                }
            });
        } catch (TimeoutException expectedWhenSwipeDoesNotAdvance) {
            return false;
        }
    }
}
