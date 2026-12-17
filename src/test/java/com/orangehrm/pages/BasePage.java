package com.orangehrm.pages;

import com.orangehrm.utils.WaitUtils;
import org.openqa.selenium.By;

/** Actions shared by all pages. */
public abstract class BasePage {

    protected void click(By locator) {
        WaitUtils.clickable(locator).click();
    }

    protected void type(By locator, String text) {
        WaitUtils.visible(locator).sendKeys(text);
    }

    protected String textOf(By locator) {
        return WaitUtils.visible(locator).getText().trim();
    }

    /** Waits for the element; a missing element fails with a timeout that names the locator. */
    protected boolean isDisplayed(By locator) {
        return WaitUtils.visible(locator).isDisplayed();
    }
}
