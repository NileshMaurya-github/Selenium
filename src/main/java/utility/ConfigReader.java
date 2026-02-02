package utility;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Configuration Manager - Reads properties from config file
 */
public class ConfigReader {

    private static Properties properties;
    private static final String CONFIG_PATH = "config/config.properties";

    static {
        loadProperties();
    }

    private static void loadProperties() {
        properties = new Properties();
        try {
            File configFile = new File(CONFIG_PATH);
            if (configFile.exists()) {
                FileInputStream fis = new FileInputStream(configFile);
                properties.load(fis);
                fis.close();
                System.out.println("Configuration loaded from: " + CONFIG_PATH);
            } else {
                System.out.println("Config file not found, using defaults");
                setDefaultProperties();
            }
        } catch (IOException e) {
            System.out.println("Error loading config: " + e.getMessage());
            setDefaultProperties();
        }
    }

    private static void setDefaultProperties() {
        properties.setProperty("base.url", "https://www.flipkart.com/");
        properties.setProperty("browser", "chrome");
        properties.setProperty("chromedriver.path", "driver/chromedriver.exe");
        properties.setProperty("implicit.wait", "10");
        properties.setProperty("explicit.wait", "15");
        properties.setProperty("headless", "false");
        properties.setProperty("input.excel.path", "testdata/InputAccounts.xlsx");
        properties.setProperty("output.excel.path", "testdata/OutputResults.xlsx");
        properties.setProperty("screenshot.path", "test-output/Screenshots/");
    }

    public static String getProperty(String key) {
        return properties.getProperty(key);
    }

    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public static String getBaseUrl() {
        return getProperty("base.url", "https://www.flipkart.com/");
    }

    public static String getBrowser() {
        return getProperty("browser", "chrome");
    }

    public static String getChromeDriverPath() {
        return getProperty("chromedriver.path", "driver/chromedriver.exe");
    }

    public static int getImplicitWait() {
        return Integer.parseInt(getProperty("implicit.wait", "10"));
    }

    public static int getExplicitWait() {
        return Integer.parseInt(getProperty("explicit.wait", "15"));
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(getProperty("headless", "false"));
    }

    public static String getInputExcelPath() {
        return getProperty("input.excel.path", "testdata/InputAccounts.xlsx");
    }

    public static String getOutputExcelPath() {
        return getProperty("output.excel.path", "testdata/OutputResults.xlsx");
    }

    public static String getScreenshotPath() {
        return getProperty("screenshot.path", "test-output/Screenshots/");
    }

    public static String getSearchTerm() {
        return getProperty("search.term", "iPhone 15");
    }

    public static String getProductName() {
        return getProperty("product.name", "Apple iPhone 15");
    }

    public static String getExpectedText() {
        return getProperty("expected.text", "A16 Bionic");
    }
}
