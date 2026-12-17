package com.orangehrm.tests;

import com.orangehrm.base.BaseTest;
import com.orangehrm.config.ConfigReader;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utils.ScreenshotUtils;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

@Feature("Login")
public class LoginTest extends BaseTest {

    @Test(groups = {"smoke", "regression"},
            description = "Login page displays the title, both fields and the login button")
    public void loginPageShouldDisplayAllElements() {
        LoginPage loginPage = new LoginPage();

        SoftAssert softly = new SoftAssert();
        softly.assertEquals(loginPage.getTitle(), "Login", "Login page title is wrong");
        softly.assertTrue(loginPage.isUsernameFieldDisplayed(), "Username field is not displayed");
        softly.assertTrue(loginPage.isPasswordFieldDisplayed(), "Password field is not displayed");
        softly.assertTrue(loginPage.isLoginButtonDisplayed(), "Login button is not displayed");
        softly.assertAll();
    }

    @Test(groups = {"smoke", "regression"},
            description = "Valid credentials open the dashboard and show the logged-in user")
    public void validLoginShouldOpenDashboard() {
        DashboardPage dashboard = new LoginPage()
                .loginAs(ConfigReader.username(), ConfigReader.password())
                .waitUntilLoaded();
        ScreenshotUtils.attach("Dashboard after successful login");

        Assert.assertEquals(dashboard.getTitle(), "Dashboard", "Dashboard header is wrong after login");
        // The exact name is not checked because other users of the shared demo can change it
        Assert.assertFalse(dashboard.getLoggedInUserName().isEmpty(), "Logged-in user name is not displayed");
    }

    @Test(groups = "regression",
            description = "A wrong password shows an error and keeps the user on the login page")
    public void invalidLoginShouldShowError() {
        String wrongPassword = ConfigReader.password() + "_wrong";

        LoginPage loginPage = new LoginPage()
                .loginExpectingError(ConfigReader.username(), wrongPassword);

        Assert.assertEquals(loginPage.getErrorMessage(), "Invalid credentials",
                "Wrong error message for an invalid password");
        Assert.assertEquals(loginPage.getTitle(), "Login", "User should stay on the login page");
        ScreenshotUtils.attach("Invalid login error");
    }
}
