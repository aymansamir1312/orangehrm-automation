package com.orangehrm.driver;

import org.openqa.selenium.WebDriver;

/** Holds one WebDriver per thread, so tests can later run in parallel safely. */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void start() {
        DRIVER.set(DriverFactory.create());
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No browser is running for this thread");
        }
        return driver;
    }

    public static boolean isRunning() {
        return DRIVER.get() != null;
    }

    public static void quit() {
        if (!isRunning()) {
            return;
        }
        try {
            DRIVER.get().quit();
        } finally {
            DRIVER.remove();
        }
    }
}
