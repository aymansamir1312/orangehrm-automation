package com.orangehrm.components;

import com.orangehrm.pages.LoginPage;
import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** The header shown on every page after login. */
public class TopBar {

    private static final By PAGE_TITLE = By.cssSelector(".oxd-topbar-header-breadcrumb h6");
    private static final By USER_NAME = By.cssSelector(".oxd-userdropdown-name");
    private static final By USER_MENU = By.cssSelector(".oxd-userdropdown-tab");
    private static final By LOGOUT = By.xpath("//a[normalize-space()='Logout']");

    public String getPageTitle() {
        return WaitUtils.visible(PAGE_TITLE).getText().trim();
    }

    public String getLoggedInUserName() {
        return WaitUtils.visible(USER_NAME).getText().trim();
    }

    @Step("Log out")
    public LoginPage logOut() {
        WaitUtils.clickable(USER_MENU).click();
        WaitUtils.clickable(LOGOUT).click();
        return new LoginPage();
    }
}
