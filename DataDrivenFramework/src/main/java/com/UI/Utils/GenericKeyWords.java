package com.UI.Utils;

import com.aventstack.extentreports.ExtentTest;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.time.Duration;

public class GenericKeyWords {

	private WebDriver driver;
	private ExtentTest test;
	private final int DEFAULT_WAIT = 60;

	// ANSI Colors
	private static final String RESET = "\u001B[0m";
	private static final String RED = "\u001B[31m";
	private static final String GREEN = "\u001B[32m";
	private static final String BLUE = "\u001B[34m";
	private static final String ORANGE = "\u001B[38;2;255;165;0m";

	public GenericKeyWords(WebDriver driver, ExtentTest test) {
		this.driver = driver;
		this.test = test;
	}

	private WebDriverWait getWait() {
		return new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_WAIT));
	}

	// ======================== LOGGING ========================
	private void logPass(String message) {
		System.out.println(GREEN + "✅ " + message + RESET);
		if (test != null) test.pass(message);
	}

	private void logFail(String message, Exception e) {
		String fullMessage = message + " | " + e.toString();
		System.err.println(RED + "❌ " + fullMessage + RESET);
		e.printStackTrace();
		if (test != null) {
			test.fail(fullMessage);
			captureScreenshot(message.replaceAll("[^a-zA-Z0-9]", "_"));
		}
		throw new RuntimeException(fullMessage, e);
	}

	private void captureScreenshot(String fileName) {
		try {
			TakesScreenshot ts = (TakesScreenshot) driver;
			File src = ts.getScreenshotAs(OutputType.FILE);
			String path = System.getProperty("user.dir") + "/screenshots/" + fileName + "_" + System.currentTimeMillis() + ".png";
			File dest = new File(path);
			FileUtils.copyFile(src, dest);
			if (test != null) test.addScreenCaptureFromPath(dest.getAbsolutePath());
		} catch (IOException ioEx) {
			System.err.println("Failed to capture screenshot: " + ioEx.getMessage());
		}
	}

	// ======================== ACTION METHODS ========================

	public void openURL(String url) {
		try {
			driver.get(url);
			waitForPageToLoad();
			logPass("Opened URL: " + url);
		} catch (Exception e) {
			logFail("Failed to open URL: " + url, e);
		}
	}

	public WebElement getElement(By locator, String elementName) {
		try {
			WebElement element = getWait().until(ExpectedConditions.presenceOfElementLocated(locator));
			scrollToElement(element);
			logPass(elementName + " located successfully");
			return element;
		} catch (TimeoutException e) {
			logFail("Element not found: " + elementName + " (" + locator + ")", e);
			return null; // unreachable
		}
	}

	public void click(WebElement element, String elementName) {
		try {
			getWait().until(ExpectedConditions.elementToBeClickable(element));
			scrollToElement(element);
			element.click();
			logPass(elementName + " clicked");
		} catch (Exception e) {
			try {
				((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
				logPass(elementName + " clicked via JS fallback");
			} catch (Exception jsEx) {
				logFail("Click failed on " + elementName, jsEx);
			}
		}
	}

	public void type(WebElement element, String text, String elementName) {
		try {
			getWait().until(ExpectedConditions.visibilityOf(element));
			scrollToElement(element);
			element.clear();
			element.sendKeys(text);
			logPass("Typed '" + text + "' into " + elementName);
		} catch (Exception e) {
			logFail("Typing failed on " + elementName, e);
		}
	}

	public String getText(WebElement element, String elementName) {
		try {
			getWait().until(ExpectedConditions.visibilityOf(element));
			scrollToElement(element);
			String text = element.getText();
			logPass("Got text from " + elementName + ": '" + text + "'");
			return text;
		} catch (Exception e) {
			logFail("Get text failed on " + elementName, e);
			return null;
		}
	}

	public void scrollToElement(WebElement element) {
		try {
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
			logPass("Scrolled to element");
		} catch (Exception e) {
			logFail("Failed to scroll to element", e);
		}
	}

	public void selectByVisibleText(WebElement element, String text, String elementName) {
		try {
			getWait().until(ExpectedConditions.visibilityOf(element));
			scrollToElement(element);
			new Select(element).selectByVisibleText(text);
			logPass("Selected '" + text + "' in " + elementName);
		} catch (Exception e) {
			logFail("Select by visible text failed in " + elementName, e);
		}
	}

	public void selectByIndex(WebElement element, int index, String elementName) {
		try {
			getWait().until(ExpectedConditions.visibilityOf(element));
			scrollToElement(element);
			new Select(element).selectByIndex(index);
			logPass("Selected index '" + index + "' in " + elementName);
		} catch (Exception e) {
			logFail("Select by index failed in " + elementName, e);
		}
	}

	public void selectByValue(WebElement element, String value, String elementName) {
		try {
			getWait().until(ExpectedConditions.visibilityOf(element));
			scrollToElement(element);
			new Select(element).selectByValue(value);
			logPass("Selected value '" + value + "' in " + elementName);
		} catch (Exception e) {
			logFail("Select by value failed in " + elementName, e);
		}
	}

	public void acceptAlert() {
		try {
			getWait().until(ExpectedConditions.alertIsPresent());
			driver.switchTo().alert().accept();
			logPass("Alert accepted");
		} catch (Exception e) {
			logFail("Failed to accept alert", e);
		}
	}

	public void dismissAlert() {
		try {
			getWait().until(ExpectedConditions.alertIsPresent());
			driver.switchTo().alert().dismiss();
			logPass("Alert dismissed");
		} catch (Exception e) {
			logFail("Failed to dismiss alert", e);
		}
	}

	public void waitForPageToLoad() {
		try {
			JavascriptExecutor js = (JavascriptExecutor) driver;
			getWait().until(d -> js.executeScript("return document.readyState").equals("complete"));
			Boolean jQueryDefined = (Boolean) js.executeScript("return typeof jQuery !== 'undefined'");
			if (Boolean.TRUE.equals(jQueryDefined)) {
				getWait().until(d -> (Long) js.executeScript("return jQuery.active") == 0L);
			}
			logPass("Page loaded completely");
		} catch (Exception e) {
			logFail("Page did not load completely", e);
		}
	}
}
