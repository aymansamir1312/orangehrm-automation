package com.orangehrm.pages;

import com.orangehrm.components.Toast;
import com.orangehrm.data.Employee;
import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class AddEntitlementPage extends BasePage {

    private static final String URL_PATH = "/leave/addLeaveEntitlement";
    private static final String LIST_URL_PATH = "/leave/viewLeaveEntitlements";
    private static final By EMPLOYEE_NAME = inputWithLabel("Employee Name");
    private static final By NAME_SUGGESTION = By.cssSelector(".oxd-autocomplete-option");
    private static final By DAYS = inputWithLabel("Entitlement");
    private static final By SAVE_BUTTON = By.cssSelector("button[type='submit']");
    private static final By CONFIRM_BUTTON = By.xpath("//button[normalize-space()='Confirm']");

    public AddEntitlementPage waitUntilLoaded() {
        WaitUtils.urlContains(URL_PATH);
        WaitUtils.visible(EMPLOYEE_NAME);
        WaitUtils.loaderGone();
        return this;
    }

    /**
     * Gives the employee leave days for one year.
     *
     * @return the leave type that was used: the first one available on the site
     */
    @Step("Give {employee} {days} days of leave for {year}")
    public String addEntitlement(Employee employee, int year, int days) {
        new Toast().waitUntilClosed();
        replaceText(EMPLOYEE_NAME, employee.getFullName());
        WaitUtils.visibleWithText(NAME_SUGGESTION, employee.getFullName()).click();
        String leaveType = selectFirst("Leave Type", option -> !option.equals(NOTHING_SELECTED));
        // The demo's leave periods are calendar years, e.g. 2026-01-01 - 2026-31-12
        selectFirst("Leave Period", option -> option.contains(String.valueOf(year)));
        replaceText(DAYS, String.valueOf(days));
        click(SAVE_BUTTON);
        click(CONFIRM_BUTTON);
        return leaveType;
    }

    /** Saving redirects to the entitlement list. Logging out earlier would send the next user to that page. */
    public void waitUntilSaved() {
        WaitUtils.urlContains(LIST_URL_PATH);
        WaitUtils.loaderGone();
    }
}
