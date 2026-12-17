package com.orangehrm.pages;

import com.orangehrm.data.Employee;
import com.orangehrm.data.UserAccount;
import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class AddEmployeePage extends BasePage {

    private static final String URL_PATH = "/pim/addEmployee";
    private static final By FIRST_NAME = By.name("firstName");
    private static final By MIDDLE_NAME = By.name("middleName");
    private static final By LAST_NAME = By.name("lastName");
    private static final By EMPLOYEE_ID = inputWithLabel("Employee Id");
    private static final By CREATE_LOGIN_SWITCH = By.cssSelector(".oxd-switch-input");
    private static final By USERNAME = inputWithLabel("Username");
    private static final By PASSWORD = inputWithLabel("Password");
    private static final By CONFIRM_PASSWORD = inputWithLabel("Confirm Password");
    private static final By SAVE_BUTTON = By.cssSelector("button[type='submit']");

    public AddEmployeePage waitUntilLoaded() {
        WaitUtils.urlContains(URL_PATH);
        WaitUtils.hasValue(EMPLOYEE_ID);
        WaitUtils.loaderGone();
        return this;
    }

    /** The ID that OrangeHRM suggests for the new employee. */
    public String getGeneratedId() {
        return valueOf(EMPLOYEE_ID);
    }

    @Step("Create employee {employee}")
    public void create(Employee employee) {
        fillDetails(employee);
        click(SAVE_BUTTON);
    }

    @Step("Create employee {employee} with login {account}")
    public void createWithLogin(Employee employee, UserAccount account) {
        fillDetails(employee);
        click(CREATE_LOGIN_SWITCH);
        replaceText(USERNAME, account.getUsername());
        replaceText(PASSWORD, account.getPassword());
        replaceText(CONFIRM_PASSWORD, account.getPassword());
        click(SAVE_BUTTON);
    }

    private void fillDetails(Employee employee) {
        replaceText(FIRST_NAME, employee.getFirstName());
        replaceText(MIDDLE_NAME, employee.getMiddleName());
        replaceText(LAST_NAME, employee.getLastName());
        replaceText(EMPLOYEE_ID, employee.getId());
    }
}
