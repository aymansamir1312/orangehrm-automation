package com.orangehrm.components;

import com.orangehrm.utils.WaitUtils;
import org.openqa.selenium.By;

/** The notification that appears briefly after an action. */
public class Toast {

    private static final By TOAST = By.cssSelector(".oxd-toast");
    private static final By SUCCESS_MESSAGE = By.cssSelector(".oxd-toast--success .oxd-text--toast-message");

    public String getSuccessMessage() {
        return WaitUtils.visible(SUCCESS_MESSAGE).getText().trim();
    }

    /** Call before an action whose own toast will be checked, so an older one is not read instead. */
    public void waitUntilClosed() {
        WaitUtils.invisible(TOAST);
    }
}
