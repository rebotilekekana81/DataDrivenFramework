package TestCases;

import com.test.BaseTest.Base;
import com.UI.Locators.loginLocators;
import com.UI.Utils.GenericKeyWords;
import org.testng.annotations.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class CreatePortfolio1 extends Base {

    private GenericKeyWords keywords;
    private loginLocators loginLoc;
    private Properties prop;



    // Load property file once
    private void loadProperties() {
        prop = new Properties();
        try (FileInputStream propFile = new FileInputStream("src/test/resources/Config.properties")) {
            prop.load(propFile);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load properties file", e);
        }
    }

    @Test
    public void login()  {
        // Ensure properties are loaded
        loadProperties();

        // Initialize Page Object AFTER driver is ready
        // Initialize keywords with driver
        keywords = new GenericKeyWords(getDriver(), getTest());

        // Initialize Page Object
        loginLoc = new loginLocators(getDriver());

        // Open URL
        keywords.openURL(prop.getProperty("url"));

        // Perform actions
        keywords.click(loginLoc.signinButton,"sign in button");
        keywords.type(loginLoc.usernameInputBox, "Rebotile Kekana","Username input box");
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
