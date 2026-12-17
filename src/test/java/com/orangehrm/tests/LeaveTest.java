package com.orangehrm.tests;

import com.orangehrm.base.BaseTest;
import com.orangehrm.components.SideMenu;
import com.orangehrm.components.Toast;
import com.orangehrm.components.TopBar;
import com.orangehrm.data.Employee;
import com.orangehrm.data.LeaveRequest;
import com.orangehrm.data.LeaveRow;
import com.orangehrm.data.TestDataFactory;
import com.orangehrm.data.UserAccount;
import com.orangehrm.pages.AddEntitlementPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.pages.PersonalDetailsPage;
import com.orangehrm.utils.EmployeeCleaner;
import com.orangehrm.utils.ScreenshotUtils;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.time.LocalDate;

/** Uses its own employee, so it does not depend on the leave balance of the shared Admin account. */
@Feature("Leave")
public class LeaveTest extends BaseTest {

    private static final int ENTITLED_DAYS = 5;

    private final SideMenu sideMenu = new SideMenu();
    private final Toast toast = new Toast();
    private final EmployeeCleaner cleaner = new EmployeeCleaner();

    // TestNG runs this before BaseTest closes the browser
    @AfterMethod(alwaysRun = true)
    public void deleteCreatedEmployees() {
        cleaner.deleteAll();
    }

    @Test(groups = "regression",
            description = "An employee can apply for leave and find the request in My Leave")
    public void submittedLeaveShouldBeListed() {
        Employee employee = TestDataFactory.newEmployee();
        UserAccount account = TestDataFactory.newAccountFor(employee);
        LocalDate firstLeaveDay = TestDataFactory.firstLeaveDay();

        new LoginPage().loginAsAdmin();
        createEmployeeWithLogin(employee, account);
        String leaveType = giveEntitlement(employee, firstLeaveDay.getYear());
        int currentYear = LocalDate.now().getYear();
        if (currentYear != firstLeaveDay.getYear()) {
            // OrangeHRM only offers leave types that also have a balance in the current year
            giveEntitlement(employee, currentYear);
        }
        new TopBar().logOut().loginAs(account.getUsername(), account.getPassword()).waitUntilLoaded();

        LeaveRequest request = TestDataFactory.newLeaveRequest(leaveType, firstLeaveDay);
        sideMenu.openLeave().openApply().apply(request);
        Assert.assertEquals(toast.getSuccessMessage(), "Successfully Saved", "Wrong message after applying for leave");

        LeaveRow leave = sideMenu.openLeave().openMyLeave().findLeave(request.getFrom(), request.getTo());
        ScreenshotUtils.attach("Submitted leave request");
        Assert.assertEquals(leave.getEmployeeName(), employee.getFullName(), "Wrong employee on the leave request");
        Assert.assertEquals(leave.getLeaveType(), request.getLeaveType(), "Wrong leave type");
        Assert.assertEquals(leave.getComment(), request.getComment(), "Wrong comment on the leave request");
        Assert.assertTrue(leave.getStatus().startsWith("Pending Approval"),
                "New leave should be pending approval but is: " + leave.getStatus());
    }

    private void createEmployeeWithLogin(Employee employee, UserAccount account) {
        cleaner.register(employee.getId());
        sideMenu.openEmployeeList().openAddEmployee().createWithLogin(employee, account);
        new PersonalDetailsPage().waitUntilLoaded();
        toast.waitUntilClosed();
    }

    private String giveEntitlement(Employee employee, int year) {
        AddEntitlementPage entitlementPage = sideMenu.openLeave().openAddEntitlement();
        String leaveType = entitlementPage.addEntitlement(employee, year, ENTITLED_DAYS);
        Assert.assertEquals(toast.getSuccessMessage(), "Successfully Saved", "Leave entitlement was not saved");
        entitlementPage.waitUntilSaved();
        return leaveType;
    }
}
