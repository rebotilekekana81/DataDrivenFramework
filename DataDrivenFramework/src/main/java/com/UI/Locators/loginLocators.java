package com.UI.Locators;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class loginLocators {

    public loginLocators(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//a[@class='signin']")
    public WebElement signinButton;

    @FindBy(xpath = "//input[@id='login1']")
    public WebElement usernameInputBox;
}
