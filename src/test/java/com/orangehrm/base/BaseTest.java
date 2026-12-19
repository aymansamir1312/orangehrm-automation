package com.orangehrm.base;

import com.orangehrm.config.ConfigReader;
import com.orangehrm.driver.DriverManager;
import com.orangehrm.listeners.TestListener;
import com.orangehrm.utils.EmployeeCleaner;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

/**
 * Gives every test method its own browser, opened on the login page, and deletes the employees
 * the test registered with {@link #cleaner}.
 * The listener is registered here, not in testng.xml, so it also works with -Dtest=...
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    protected final EmployeeCleaner cleaner = new EmployeeCleaner();

    // alwaysRun: without it, setup would be skipped when running with -Dgroups=...
    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        DriverManager.start();
        DriverManager.getDriver().get(ConfigReader.baseUrl());
    }

    /** Cleanup needs the browser, so it runs before the browser is closed. */
    @AfterMethod(alwaysRun = true)
    public void cleanUpAndQuitBrowser() {
        try {
            cleaner.deleteAll();
        } finally {
            DriverManager.quit();
        }
    }
}
