package com.orangehrm.utils;

import com.orangehrm.config.ConfigReader;
import com.orangehrm.driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;
import java.util.function.Predicate;

/** The only place where the framework waits. Every wait uses the configured explicit timeout. */
public final class WaitUtils {

    private static final By LOADER = By.cssSelector(".oxd-loading-spinner, .oxd-form-loader");

    private WaitUtils() {
    }

    public static WebElement visible(By locator) {
        return until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static List<WebElement> allVisible(By locator) {
        return until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public static WebElement clickable(By locator) {
        return until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** The first visible element whose text is exactly the given one. */
    public static WebElement visibleWithText(By locator, String text) {
        return visibleMatching(locator, text::equals, "'" + text + "' in " + locator);
    }

    /** The first visible element whose text meets the condition. */
    public static WebElement visibleMatching(By locator, Predicate<String> condition, String description) {
        return until(driver -> driver.findElements(locator).stream()
                .filter(element -> element.isDisplayed() && condition.test(element.getText().trim()))
                .findFirst()
                .orElse(null), description);
    }

    /** Waits until an input has been filled in by the application. */
    public static void hasValue(By locator) {
        until(driver -> !driver.findElement(locator).getAttribute("value").isBlank(), "a value in " + locator);
    }

    public static void stale(WebElement element) {
        until(ExpectedConditions.stalenessOf(element));
    }

    public static void invisible(By locator) {
        until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static void urlContains(String fragment) {
        until(ExpectedConditions.urlContains(fragment));
    }

    /** Waits until OrangeHRM's loading spinner and form overlay are gone. */
    public static void loaderGone() {
        invisible(LOADER);
    }

    private static <T> T until(ExpectedCondition<T> condition) {
        return until(condition, condition.toString());
    }

    /** For page-specific conditions; returns once the condition gives a non-null, non-false value. */
    public static <T> T until(ExpectedCondition<T> condition, String description) {
        return new WebDriverWait(DriverManager.getDriver(), ConfigReader.explicitTimeout())
                .ignoring(StaleElementReferenceException.class)
                .withMessage(() -> "Waiting for " + description)
                .until(condition);
    }
}
