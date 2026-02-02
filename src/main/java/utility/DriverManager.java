package utility;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.time.Duration;

/**
 * WebDriver Factory - Creates and manages WebDriver instances
 * Uses WebDriverManager for automatic driver management
 */
public class DriverManager {

    private static WebDriver driver;

    /**
     * Initialize Chrome WebDriver
     */
    public static WebDriver initDriver() {
        if (driver == null) {
            // First try to use local ChromeDriver if it exists
            String localDriverPath = ConfigReader.getChromeDriverPath();
            File localDriver = new File(localDriverPath);
            
            if (localDriver.exists()) {
                System.setProperty("webdriver.chrome.driver", localDriver.getAbsolutePath());
                System.out.println("Using local ChromeDriver: " + localDriver.getAbsolutePath());
            } else {
                // Use WebDriverManager for automatic driver download
                System.out.println("Local ChromeDriver not found. Using WebDriverManager...");
                WebDriverManager.chromedriver().setup();
                System.out.println("ChromeDriver set up via WebDriverManager");
            }

            // Configure Chrome options
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            options.addArguments("--disable-notifications");
            options.addArguments("--disable-popup-blocking");
            options.addArguments("--disable-infobars");
            options.addArguments("--remote-allow-origins=*");
            
            // Disable automation flags to avoid detection
            options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
            options.setExperimentalOption("useAutomationExtension", false);
            
            // Additional options for stability
            options.addArguments("--disable-blink-features=AutomationControlled");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");

            if (ConfigReader.isHeadless()) {
                options.addArguments("--headless=new");
                options.addArguments("--window-size=1920,1080");
                options.addArguments("--disable-gpu");
            }

            // Create driver
            driver = new ChromeDriver(options);

            // Configure timeouts
            driver.manage().timeouts().implicitlyWait(
                    Duration.ofSeconds(ConfigReader.getImplicitWait()));
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
            driver.manage().window().maximize();

            System.out.println("Chrome browser initialized successfully");
        }
        return driver;
    }

    /**
     * Get current driver instance
     */
    public static WebDriver getDriver() {
        if (driver == null) {
            return initDriver();
        }
        return driver;
    }

    /**
     * Quit driver and cleanup
     */
    public static void quitDriver() {
        if (driver != null) {
            try {
                driver.quit();
                System.out.println("Browser closed successfully");
            } catch (Exception e) {
                System.out.println("Error closing browser: " + e.getMessage());
            } finally {
                driver = null;
            }
        }
    }

    /**
     * Close current window
     */
    public static void closeCurrentWindow() {
        if (driver != null) {
            driver.close();
        }
    }

    /**
     * Check if driver is active
     */
    public static boolean isDriverActive() {
        if (driver == null) return false;
        try {
            driver.getTitle();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
