package com.test.BaseTests;

import com.UI.Report.ExtentManager;
import com.UI.Utils.GenericKeyWords;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

public class Base {

    private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    private static ThreadLocal<ExtentTest> testNode = new ThreadLocal<>();

    protected String browserName;
    protected ExtentReports extent = ExtentManager.getInstance();
    protected GenericKeyWords utils;

    public WebDriver getDriver() {
        return driver.get();
    }

    public ExtentTest getTest() {
        return testNode.get();
    }

    @BeforeMethod
    @Parameters("browser")
    public void setUp(@Optional("chrome") String browserFromXML) {
        // Each row gets a fresh test in the report
        ExtentTest test = extent.createTest(this.getClass().getSimpleName());
        testNode.set(test);

        browserName = (browserFromXML != null && !browserFromXML.isEmpty()) ? browserFromXML : "chrome";
        openBrowser(browserName);

        // Utilities log to test instance
        utils = new GenericKeyWords(getDriver(), getTest());
    }

    public void openBrowser(String browser) {
        WebDriver localDriver;
        switch (browser.toLowerCase()) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                localDriver = new ChromeDriver();
                break;
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                localDriver = new FirefoxDriver();
                break;
            case "edge":
                WebDriverManager.edgedriver().setup();
                localDriver = new EdgeDriver();
                break;
            case "safari":
                localDriver = new SafariDriver();
                break;
            default:
                throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
        localDriver.manage().window().maximize();
        driver.set(localDriver);
    }

    @AfterMethod
    public void tearDown() {
        if (driver.get() != null) {
            driver.get().quit();
            driver.remove();
        }
        if (testNode.get() != null) {
            testNode.remove();
        }
        extent.flush();
    }
}
