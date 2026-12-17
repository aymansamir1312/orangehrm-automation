package com.orangehrm.pages;

import io.qameta.allure.Allure;
import org.openqa.selenium.By;

public class LoginPage extends BasePage {

    private static final By TITLE = By.cssSelector(".orangehrm-login-title");
    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By ERROR_MESSAGE = By.cssSelector(".orangehrm-login-error .oxd-alert-content-text");

    public String getTitle() {
        return textOf(TITLE);
    }

    public boolean isUsernameFieldDisplayed() {
        return isDisplayed(USERNAME);
    }

    public boolean isPasswordFieldDisplayed() {
        return isDisplayed(PASSWORD);
    }

    public boolean isLoginButtonDisplayed() {
        return isDisplayed(LOGIN_BUTTON);
    }

    public DashboardPage loginAs(String username, String password) {
        submit(username, password);
        return new DashboardPage();
    }

    /** Stays on the login page, unlike {@link #loginAs}. */
    public LoginPage loginExpectingError(String username, String password) {
        submit(username, password);
        return this;
    }

    public String getErrorMessage() {
        return textOf(ERROR_MESSAGE);
    }

    private void submit(String username, String password) {
        // Not @Step: it would write the password into the Allure result files, even when masked
        Allure.step("Submit login form as " + username, () -> {
            type(USERNAME, username);
            type(PASSWORD, password);
            click(LOGIN_BUTTON);
        });
    }
}
