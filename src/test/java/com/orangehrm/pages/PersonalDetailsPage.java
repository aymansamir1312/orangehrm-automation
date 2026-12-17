package com.orangehrm.pages;

import com.orangehrm.components.Toast;
import com.orangehrm.data.Employee;
import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class PersonalDetailsPage extends BasePage {

    private static final String URL_PATH = "/pim/viewPersonalDetails";
    private static final By FIRST_NAME = By.name("firstName");
    private static final By MIDDLE_NAME = By.name("middleName");
    private static final By LAST_NAME = By.name("lastName");
    private static final By EMPLOYEE_ID = inputWithLabel("Employee Id");
    // The page has several forms, each with its own Save button
    private static final By SAVE_BUTTON =
            By.xpath("//form[.//input[@name='firstName']]//button[@type='submit']");

    /** The form is shown empty first and filled later, so wait for a value and not only for the field. */
    public PersonalDetailsPage waitUntilLoaded() {
        WaitUtils.urlContains(URL_PATH);
        WaitUtils.hasValue(LAST_NAME);
        WaitUtils.loaderGone();
        return this;
    }

    @Step("Change the employee name to {employee}")
    public PersonalDetailsPage updateName(Employee employee) {
        new Toast().waitUntilClosed();
        replaceText(FIRST_NAME, employee.getFirstName());
        replaceText(LAST_NAME, employee.getLastName());
        click(SAVE_BUTTON);
        return this;
    }

    @Step("Refresh the page")
    public PersonalDetailsPage refresh() {
        refreshBrowser();
        return waitUntilLoaded();
    }

    public String getEmployeeId() {
        return valueOf(EMPLOYEE_ID);
    }

    public String getFullName() {
        return valueOf(FIRST_NAME) + " " + valueOf(MIDDLE_NAME) + " " + valueOf(LAST_NAME);
    }
}
