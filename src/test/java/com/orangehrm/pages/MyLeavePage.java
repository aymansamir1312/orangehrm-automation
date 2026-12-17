package com.orangehrm.pages;

import com.orangehrm.components.DataTable;
import com.orangehrm.data.LeaveRow;
import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import java.time.LocalDate;

public class MyLeavePage extends BasePage {

    private static final String URL_PATH = "/leave/viewMyLeaveList";
    private static final By FROM_DATE = inputWithLabel("From Date");
    private static final By TO_DATE = inputWithLabel("To Date");
    private static final By SEARCH_BUTTON = By.cssSelector(".oxd-table-filter button[type='submit']");

    private final DataTable table = new DataTable();

    /** The date filter is filled in by the application, so wait for its value. */
    public MyLeavePage waitUntilLoaded() {
        WaitUtils.urlContains(URL_PATH);
        WaitUtils.hasValue(TO_DATE);
        WaitUtils.loaderGone();
        return this;
    }

    /** Filters by date, because the default filter hides leave in the next leave period. */
    @Step("Find leave from {from} to {to}")
    public LeaveRow findLeave(LocalDate from, LocalDate to) {
        replaceDate(FROM_DATE, from);
        replaceDate(TO_DATE, to);
        table.reloadWith(() -> click(SEARCH_BUTTON));
        table.waitForRows();

        String dates = formatDate(FROM_DATE, from) + " to " + formatDate(TO_DATE, to);
        DataTable.Row row = table.findRow("Date", dates);
        return new LeaveRow(row.get("Employee Name"), row.get("Leave Type"), row.get("Status"), row.get("Comments"));
    }
}
