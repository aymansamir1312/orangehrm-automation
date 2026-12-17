package com.orangehrm.utils;

import com.orangehrm.config.ConfigReader;
import com.orangehrm.driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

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
        return new WebDriverWait(DriverManager.getDriver(), ConfigReader.explicitTimeout()).until(condition);
    }
}
