package com.orangehrm.listeners;

import com.orangehrm.driver.DriverManager;
import com.orangehrm.utils.ScreenshotUtils;
import org.openqa.selenium.WebDriverException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

/**
 * Captures a screenshot when a test or setup method fails.
 * afterInvocation is used instead of onTestFailure because it runs while the browser is
 * still open and before Allure closes the test result.
 */
public class TestListener implements IInvokedMethodListener {

    private static final Logger LOG = LoggerFactory.getLogger(TestListener.class);

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (result.getStatus() != ITestResult.FAILURE || !DriverManager.isRunning()) {
            return;
        }
        String name = method.getTestMethod().getMethodName();
        try {
            ScreenshotUtils.attach("FAILED - " + name);
        } catch (WebDriverException e) {
            // Never let a screenshot problem hide the real test failure
            LOG.warn("Could not capture a failure screenshot for {}", name, e);
        }
    }
}
