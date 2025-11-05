package com.test.Listeners;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class MyListeners implements ITestListener {

    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String BLUE = "\u001B[34m";
    private static final String YELLOW = "\u001B[33m";
    private static final String ORANGE = "\u001B[38;2;255;165;0m";
    private static final String CYAN = "\u001B[36m";

    @Override
    public void onStart(ITestContext context) {
        System.out.println(CYAN + "🚀 Starting test suite: " + context.getName() + RESET);
    }

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println(BLUE + "🔹 STARTING TEST: " + result.getMethod().getMethodName() + RESET);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println(GREEN + "✅ PASSED: " + result.getMethod().getMethodName() + RESET);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println(RED + "❌ FAILED: " + result.getMethod().getMethodName() + RESET);
        System.out.println(RED + "Reason: " + result.getThrowable() + RESET);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println(ORANGE + "⚠️ SKIPPED: " + result.getMethod().getMethodName() + RESET);
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.println(YELLOW + "🏁 Finished test suite: " + context.getName() + RESET);
    }

    @Override public void onTestFailedButWithinSuccessPercentage(ITestResult result) {}
    @Override public void onTestFailedWithTimeout(ITestResult result) { onTestFailure(result); }
}
