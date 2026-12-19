package com.orangehrm.utils;

import com.orangehrm.components.SideMenu;
import com.orangehrm.config.ConfigReader;
import com.orangehrm.driver.DriverManager;
import com.orangehrm.pages.EmployeeListPage;
import com.orangehrm.pages.LoginPage;
import io.qameta.allure.Allure;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Deletes the employees a test created. OrangeHRM then also removes their login and leave requests.
 * Must run while the browser is still open.
 */
public class EmployeeCleaner {

    private static final Logger LOG = LoggerFactory.getLogger(EmployeeCleaner.class);

    private final List<String> employeeIds = new ArrayList<>();

    /** Call before saving the employee, so it is cleaned up even if the test fails right after. */
    public void register(String employeeId) {
        employeeIds.add(employeeId);
    }

    public void deleteAll() {
        if (employeeIds.isEmpty()) {
            return;
        }
        // A step only when there is something to delete, so other tests show no empty step
        Allure.step("Clean up created employees", () -> {
            for (String id : employeeIds) {
                try {
                    logInAsAdmin();
                    delete(id);
                } catch (RuntimeException e) {
                    // Logged only: a cleanup problem must not change the test result
                    LOG.warn("Cleanup failed, employee {} may still exist", id, e);
                }
            }
        });
        employeeIds.clear();
    }

    /** New session: the test may have ended as another user, or with a dialog or half-filled form open. */
    private void logInAsAdmin() {
        WebDriver driver = DriverManager.getDriver();
        driver.manage().deleteAllCookies();
        driver.get(ConfigReader.baseUrl());
        new LoginPage().loginAsAdmin();
    }

    private void delete(String id) {
        EmployeeListPage employeeList = new SideMenu().openEmployeeList().searchById(id);
        if (employeeList.getEmployees().isEmpty()) {
            LOG.info("Cleanup: employee {} was never saved", id);
            return;
        }
        employeeList.deleteEmployee(id);

        boolean deleted = new SideMenu().openEmployeeList().searchById(id).getEmployees().isEmpty();
        if (!deleted) {
            throw new IllegalStateException("Employee " + id + " is still listed after deletion");
        }
        LOG.info("Cleanup: employee {} deleted", id);
    }
}
