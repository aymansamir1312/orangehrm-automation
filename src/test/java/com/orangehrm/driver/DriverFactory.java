package com.orangehrm.driver;

import com.orangehrm.config.ConfigReader;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/** Creates the configured browser. Selenium Manager resolves the matching driver binary. */
public final class DriverFactory {

    // Fixed size so that headed and headless runs get the same page layout
    private static final Dimension WINDOW_SIZE = new Dimension(1920, 1080);

    private DriverFactory() {
    }

    public static WebDriver create() {
        WebDriver driver = createBrowser(ConfigReader.browser().toLowerCase(), ConfigReader.headless());
        driver.manage().timeouts().pageLoadTimeout(ConfigReader.pageLoadTimeout());
        driver.manage().window().setSize(WINDOW_SIZE);
        return driver;
    }

    private static WebDriver createBrowser(String browser, boolean headless) {
        switch (browser) {
            case "chrome":
                ChromeOptions chrome = new ChromeOptions();
                if (headless) {
                    chrome.addArguments("--headless=new");
                }
                return new ChromeDriver(chrome);
            case "edge":
                EdgeOptions edge = new EdgeOptions();
                if (headless) {
                    edge.addArguments("--headless=new");
                }
                return new EdgeDriver(edge);
            case "firefox":
                FirefoxOptions firefox = new FirefoxOptions();
                if (headless) {
                    firefox.addArguments("-headless");
                }
                return new FirefoxDriver(firefox);
            default:
                throw new IllegalArgumentException(
                        "Unsupported browser '" + browser + "'. Use chrome, firefox or edge.");
        }
    }
}
