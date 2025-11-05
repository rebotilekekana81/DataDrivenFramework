package com.test.BaseTest;

import com.UI.Report.ExtentManager;
import com.UI.Utils.GenericKeyWords;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import io.github.bonigarcia.wdm.WebDriverManager;

public class Base {

    // Thread-safe WebDriver and ExtentTest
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

    @BeforeClass
    @Parameters("browser")
    public void setUp(@Optional("chrome") String browserFromXML) {
        // Create one class-level ExtentTest per thread
        ExtentTest test = extent.createTest(this.getClass().getSimpleName());
        testNode.set(test);

        browserName = (browserFromXML != null && !browserFromXML.isEmpty()) ? browserFromXML : "chrome";
        openBrowser(browserName);

        // Utilities log to class-level test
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

    @AfterClass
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
