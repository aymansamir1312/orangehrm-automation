package com.orangehrm.pages;

import com.orangehrm.components.TopBar;
import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class DashboardPage extends BasePage {

    private static final String URL_PATH = "/dashboard/index";
    private static final By WIDGETS = By.cssSelector(".orangehrm-dashboard-widget");

    private final TopBar topBar = new TopBar();

    @Step("Wait for the dashboard to load")
    public DashboardPage waitUntilLoaded() {
        WaitUtils.urlContains(URL_PATH);
        WaitUtils.allVisible(WIDGETS);
        WaitUtils.loaderGone();
        return this;
    }

    public String getTitle() {
        return topBar.getPageTitle();
    }

    public String getLoggedInUserName() {
        return topBar.getLoggedInUserName();
    }
}
