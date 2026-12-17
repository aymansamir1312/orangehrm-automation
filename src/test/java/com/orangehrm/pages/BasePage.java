package com.orangehrm.pages;

import com.orangehrm.driver.DriverManager;
import com.orangehrm.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

/** Actions shared by all pages. */
public abstract class BasePage {

    /** Most OrangeHRM inputs have no name or id, so they are located through their label. */
    protected static By inputWithLabel(String label) {
        return By.xpath("//label[normalize-space()='" + label + "']"
                + "/ancestor::div[contains(concat(' ', @class, ' '), ' oxd-input-group ')][1]//input");
    }

    protected void click(By locator) {
        WaitUtils.clickable(locator).click();
    }

    protected void type(By locator, String text) {
        WaitUtils.visible(locator).sendKeys(text);
    }

    /** Clears with the keyboard because WebElement.clear() does not update OrangeHRM's Vue form state. */
    protected void replaceText(By locator, String text) {
        WebElement input = WaitUtils.clickable(locator);
        int oldLength = input.getAttribute("value").length();
        input.sendKeys(Keys.END + Keys.BACK_SPACE.toString().repeat(oldLength) + text);
    }

    protected String textOf(By locator) {
        return WaitUtils.visible(locator).getText().trim();
    }

    protected String valueOf(By locator) {
        return WaitUtils.visible(locator).getAttribute("value").trim();
    }

    /** Waits for the element; a missing element fails with a timeout that names the locator. */
    protected boolean isDisplayed(By locator) {
        return WaitUtils.visible(locator).isDisplayed();
    }

    protected void refreshBrowser() {
        DriverManager.getDriver().navigate().refresh();
    }
}
