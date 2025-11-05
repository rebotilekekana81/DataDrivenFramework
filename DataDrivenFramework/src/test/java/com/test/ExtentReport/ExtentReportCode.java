package com.test.ExtentReport;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;

public class ExtentReportCode {

    @Test
 public void MyExtentReport(){

     ExtentReports extent = new ExtentReports();
     ExtentSparkReporter spark = new ExtentSparkReporter("ReportSample.html");
     spark.config().setTheme(Theme.STANDARD);
     spark.config().setReportName("Automation Report");
     spark.config().setDocumentTitle("first Report");
     extent.attachReporter(spark);

        final File CONF = new File("ExtentConfig.xml");
        try {
            spark.loadXMLConfig(CONF);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

//     extent.createTest("ScreenCapture")
//             .addScreenCaptureFromPath("extent.png")
//             .pass(MediaEntityBuilder.createScreenCaptureFromPath("extent.png").build());

//     extent.createTest("LogLevels")
//             .info("info")
//             .pass("pass")
//             .warning("warn")
//             .skip("skip")
//             .fail("fail");

//     extent.createTest("CodeBlock").generateLog(
//             Status.PASS,
//             MarkupHelper.createCodeBlock(CODE1, CODE2));

     extent.createTest("ParentWithChild")
             .createNode("Child")
             .pass("This test is created as a toggle as part of a child test of 'ParentWithChild'");

     extent.createTest("Tags")
             .assignCategory("MyTag")
             .pass("The test 'Tags' was assigned by the tag <span class='badge badge-primary'>MyTag</span>");

//     extent.createTest("Authors")
//             .assignAuthor("TheAuthor")
//             .pass("This test 'Authors' was assigned by a special kind of author tag.");
//
//     extent.createTest("Devices")
//             .assignDevice("TheDevice")
//             .pass("This test 'Devices' was assigned by a special kind of devices tag.");
//
//     extent.createTest("Exception! <i class='fa fa-frown-o'></i>")
//             .fail(new RuntimeException("A runtime exception occurred!"));

     extent.flush();

 }

}
