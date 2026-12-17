package com.orangehrm.components;

import com.orangehrm.pages.EmployeeListPage;
import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** The main menu shown on every page after login. */
public class SideMenu {

    private static final By PIM = By.cssSelector(".oxd-main-menu-item[href*='/pim/']");
    private static final By LEAVE = By.cssSelector(".oxd-main-menu-item[href*='/leave/']");

    @Step("Open PIM > Employee List")
    public EmployeeListPage openEmployeeList() {
        WaitUtils.clickable(PIM).click();
        return new EmployeeListPage().waitUntilLoaded();
    }

    @Step("Open Leave")
    public LeaveMenu openLeave() {
        WaitUtils.clickable(LEAVE).click();
        WaitUtils.urlContains("/leave/");
        WaitUtils.loaderGone();
        return new LeaveMenu();
    }
}
