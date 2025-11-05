package TestCases;

import com.test.BaseTests.Base;
import com.test.DataProvider.ExcelDataProvider;
import com.UI.Locators.loginLocators;
import com.UI.Utils.GenericKeyWords;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.Properties;
import java.io.FileInputStream;

public class CreatePortfolio extends Base {

    private GenericKeyWords keywords;
    private loginLocators loginLoc;
    private Properties prop;

    private void loadProperties() {
        prop = new Properties();
        try (FileInputStream propFile = new FileInputStream("src/test/resources/Config.properties")) {
            prop.load(propFile);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load properties file", e);
        }
    }
    @Test(dataProvider = "excelData", dataProviderClass = ExcelDataProvider.class)
    public void login(Map<String, String> data) {
        loadProperties();
        keywords = new GenericKeyWords(getDriver(), getTest());
        loginLoc = new loginLocators(getDriver());
        keywords.openURL(prop.getProperty("url"));

        keywords.click(loginLoc.signinButton, "Sign In button");

        // Get username from Excel
        String username = data.get("UserName");
        if (username == null || username.trim().isEmpty()) {
            System.out.println("⚠ Skipping this row: Username is null or empty.");
            return; // Skip this row
        }

        username = username.trim(); // remove leading/trailing spaces
        System.out.println("Username from Excel: '" + username + "'");

        keywords.type(loginLoc.usernameInputBox, username, "USER NAME INPUT BOX");
    }



}
