package com.orangehrm.pages;

import com.orangehrm.driver.DriverManager;
import com.orangehrm.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Actions shared by all pages. */
public abstract class BasePage {

    protected static final String NOTHING_SELECTED = "-- Select --";
    private static final String INPUT_GROUP =
            "/ancestor::div[contains(concat(' ', @class, ' '), ' oxd-input-group ')][1]";
    private static final By DROPDOWN_OPTION = By.cssSelector(".oxd-select-option");
    private static final By SUGGESTION = By.cssSelector(".oxd-autocomplete-option");
    private static final String SEARCHING = "Searching";
    private static final String NO_SUGGESTIONS = "No Records Found";

    /** Most OrangeHRM inputs have no name or id, so they are located through their label. */
    protected static By inputWithLabel(String label) {
        return By.xpath("//label[normalize-space()='" + label + "']"
                + INPUT_GROUP + "//input");
    }

    protected void click(By locator) {
        WaitUtils.clickable(locator).click();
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

    /**
     * Types into an autocomplete field and returns all suggestions, or "No Records Found".
     * Old suggestions or "Searching...." can still be shown, so it waits for the result of this text.
     */
    protected List<String> typeAndGetSuggestions(By input, String text) {
        replaceText(input, text);
        return WaitUtils.until(driver -> {
            List<String> suggestions = driver.findElements(SUGGESTION).stream()
                    .filter(WebElement::isDisplayed)
                    .map(suggestion -> suggestion.getText().trim())
                    .collect(Collectors.toList());
            boolean loaded = (suggestions.contains(text) || suggestions.contains(NO_SUGGESTIONS))
                    && suggestions.stream().noneMatch(suggestion -> suggestion.startsWith(SEARCHING));
            return loaded ? suggestions : null;
        }, "suggestions for " + text);
    }

    /** Call after {@link #typeAndGetSuggestions}. */
    protected void chooseSuggestion(String text) {
        WaitUtils.visibleWithText(SUGGESTION, text).click();
    }

    protected String textOf(By locator) {
        return WaitUtils.visible(locator).getText().trim();
    }

    protected String valueOf(By locator) {
        return WaitUtils.visible(locator).getAttribute("value").trim();
    }

    /** Does not wait, so a missing element gives false. Call it once the page has loaded. */
    protected boolean isDisplayed(By locator) {
        List<WebElement> elements = DriverManager.getDriver().findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }

    protected void refreshBrowser() {
        DriverManager.getDriver().navigate().refresh();
    }
}
