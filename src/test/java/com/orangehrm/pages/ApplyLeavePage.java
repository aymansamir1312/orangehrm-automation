package com.orangehrm.pages;

import com.orangehrm.data.LeaveRequest;
import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class ApplyLeavePage extends BasePage {

    private static final String URL_PATH = "/leave/applyLeave";
    private static final By FROM_DATE = inputWithLabel("From Date");
    private static final By TO_DATE = inputWithLabel("To Date");
    private static final By PARTIAL_DAYS_LABEL = By.xpath("//label[normalize-space()='Partial Days']");
    private static final By COMMENTS = By.cssSelector("form textarea");
    private static final By APPLY_BUTTON = By.cssSelector("button[type='submit']");

    public ApplyLeavePage waitUntilLoaded() {
        WaitUtils.urlContains(URL_PATH);
        WaitUtils.visible(FROM_DATE);
        WaitUtils.loaderGone();
        return this;
    }

    @Step("Apply for leave: {request}")
    public void apply(LeaveRequest request) {
        selectFirst("Leave Type", request.getLeaveType()::equals);
        replaceDate(FROM_DATE, request.getFrom());
        // OrangeHRM copies From Date into To Date; wait for that before replacing it
        WaitUtils.hasValue(TO_DATE);
        replaceDate(TO_DATE, request.getTo());
        // Appears only once the form has accepted a range of more than one day
        WaitUtils.visible(PARTIAL_DAYS_LABEL);
        replaceText(COMMENTS, request.getComment());
        click(APPLY_BUTTON);
    }
}
