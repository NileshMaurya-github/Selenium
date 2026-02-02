package utility;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Screenshot Utility - Captures and saves screenshots
 */
public class ScreenshotUtil {

    private static final String SCREENSHOT_PATH = "test-output/Screenshots/";

    /**
     * Capture screenshot with given name
     */
    public static String captureScreenshot(WebDriver driver, String screenshotName) {
        try {
            // Create screenshots directory if not exists
            File screenshotDir = new File(SCREENSHOT_PATH);
            if (!screenshotDir.exists()) {
                screenshotDir.mkdirs();
            }

            // Generate unique filename with timestamp
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName = screenshotName + "_" + timestamp + ".png";
            String filePath = SCREENSHOT_PATH + fileName;

            // Take screenshot
            TakesScreenshot ts = (TakesScreenshot) driver;
            File source = ts.getScreenshotAs(OutputType.FILE);
            File destination = new File(filePath);

            // Copy file
            FileUtils.copyFile(source, destination);

            System.out.println("Screenshot saved: " + filePath);
            return filePath;

        } catch (Exception e) {
            System.out.println("Failed to capture screenshot: " + e.getMessage());
            return null;
        }
    }

    /**
     * Capture screenshot with auto-generated name
     */
    public static String captureScreenshot(WebDriver driver) {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        return captureScreenshot(driver, "Screenshot_" + timestamp);
    }

    /**
     * Capture screenshot on failure
     */
    public static String captureFailureScreenshot(WebDriver driver, String testName) {
        return captureScreenshot(driver, "FAILED_" + testName);
    }

    /**
     * Capture screenshot on pass
     */
    public static String capturePassScreenshot(WebDriver driver, String testName) {
        return captureScreenshot(driver, "PASSED_" + testName);
    }

    /**
     * Get screenshot as bytes (for embedding in reports)
     */
    public static byte[] getScreenshotAsBytes(WebDriver driver) {
        try {
            TakesScreenshot ts = (TakesScreenshot) driver;
            return ts.getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            System.out.println("Failed to get screenshot bytes: " + e.getMessage());
            return null;
        }
    }
}
