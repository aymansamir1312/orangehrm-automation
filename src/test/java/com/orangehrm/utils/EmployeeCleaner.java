package com.orangehrm.utils;

import com.orangehrm.components.SideMenu;
import com.orangehrm.config.ConfigReader;
import com.orangehrm.driver.DriverManager;
import com.orangehrm.pages.EmployeeListPage;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/** Deletes the employees a test created. Must run while the browser is open and logged in. */
public class EmployeeCleaner {

    private static final Logger LOG = LoggerFactory.getLogger(EmployeeCleaner.class);

    private final List<String> employeeIds = new ArrayList<>();

    /** Call before saving the employee, so it is cleaned up even if the test fails right after. */
    public void register(String employeeId) {
        employeeIds.add(employeeId);
    }

    @Step("Clean up created employees")
    public void deleteAll() {
        for (String id : employeeIds) {
            try {
                delete(id);
            } catch (RuntimeException e) {
                // Logged only: a cleanup problem must not change the test result
                LOG.warn("Cleanup failed, employee {} may still exist", id, e);
            }
        }
        employeeIds.clear();
    }

    private void delete(String id) {
        // Start from a fresh page: a failed test may have left a dialog or half-filled form open
        DriverManager.getDriver().get(ConfigReader.baseUrl());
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
