package com.orangehrm.pages;

import com.orangehrm.driver.DriverManager;
import com.orangehrm.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Predicate;

/** Actions shared by all pages. */
public abstract class BasePage {

    protected static final String NOTHING_SELECTED = "-- Select --";
    private static final String INPUT_GROUP =
            "/ancestor::div[contains(concat(' ', @class, ' '), ' oxd-input-group ')][1]";
    private static final By DROPDOWN_OPTION = By.cssSelector(".oxd-select-option");

    /** Most OrangeHRM inputs have no name or id, so they are located through their label. */
    protected static By inputWithLabel(String label) {
        return By.xpath("//label[normalize-space()='" + label + "']"
                + INPUT_GROUP + "//input");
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

    protected void replaceDate(By locator, LocalDate date) {
        replaceText(locator, formatDate(locator, date) + Keys.TAB);
    }

    /** Uses the format in the field's placeholder, because any demo user can change the site's date format. */
    protected String formatDate(By locator, LocalDate date) {
        String placeholder = WaitUtils.visible(locator).getAttribute("placeholder");
        return date.format(DateTimeFormatter.ofPattern(placeholder.replace("mm", "MM")));
    }

    /** Selects the first dropdown option that matches the condition and returns its text. */
    protected String selectFirst(String label, Predicate<String> condition) {
        click(By.xpath("//label[normalize-space()='" + label + "']" + INPUT_GROUP
                + "//div[contains(@class, 'oxd-select-text-input')]"));
        WebElement option = WaitUtils.visibleMatching(DROPDOWN_OPTION, condition, "an option for " + label);
        String text = option.getText().trim();
        option.click();
        return text;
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
