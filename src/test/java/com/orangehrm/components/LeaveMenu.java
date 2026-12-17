package com.orangehrm.components;

import com.orangehrm.pages.AddEntitlementPage;
import com.orangehrm.pages.ApplyLeavePage;
import com.orangehrm.pages.MyLeavePage;
import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** The tabs of the Leave module. Which ones are visible depends on the user's role. */
public class LeaveMenu {

    private static final By ENTITLEMENTS = By.xpath("//nav//span[normalize-space()='Entitlements']");
    private static final By ADD_ENTITLEMENTS = By.xpath("//a[normalize-space()='Add Entitlements']");
    private static final By APPLY = By.xpath("//nav//a[normalize-space()='Apply']");
    private static final By MY_LEAVE = By.xpath("//nav//a[normalize-space()='My Leave']");

    @Step("Open Leave > Entitlements > Add Entitlements")
    public AddEntitlementPage openAddEntitlement() {
        WaitUtils.clickable(ENTITLEMENTS).click();
        WaitUtils.clickable(ADD_ENTITLEMENTS).click();
        return new AddEntitlementPage().waitUntilLoaded();
    }

    @Step("Open Leave > Apply")
    public ApplyLeavePage openApply() {
        WaitUtils.clickable(APPLY).click();
        return new ApplyLeavePage().waitUntilLoaded();
    }

    @Step("Open Leave > My Leave")
    public MyLeavePage openMyLeave() {
        WaitUtils.clickable(MY_LEAVE).click();
        return new MyLeavePage().waitUntilLoaded();
    }
}
