package com.orangehrm.components;

import com.orangehrm.utils.WaitUtils;
import org.openqa.selenium.By;

/** The header shown on every page after login. */
public class TopBar {

    private static final By PAGE_TITLE = By.cssSelector(".oxd-topbar-header-breadcrumb h6");
    private static final By USER_NAME = By.cssSelector(".oxd-userdropdown-name");

    public String getPageTitle() {
        return WaitUtils.visible(PAGE_TITLE).getText().trim();
    }

    public String getLoggedInUserName() {
        return WaitUtils.visible(USER_NAME).getText().trim();
    }
}
