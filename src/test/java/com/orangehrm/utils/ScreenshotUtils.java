package com.orangehrm.utils;

import com.orangehrm.driver.DriverManager;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.ByteArrayInputStream;

/** Attaches browser screenshots to the Allure report. */
public final class ScreenshotUtils {

    private ScreenshotUtils() {
    }

    public static void attach(String name) {
        byte[] image = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
        Allure.addAttachment(name, "image/png", new ByteArrayInputStream(image), ".png");
    }
}
