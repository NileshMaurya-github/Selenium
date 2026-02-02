package direct;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;



import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Standalone Selenium Program for Flipkart Data Driven Testing.
 * Reads from: Direct/data/Input.xlsx
 * Writes to: Direct/OutputResults.xlsx
 */
public class FlipkartDirectRun {

    private static final String BASE_PATH = "Direct";
    private static final String INPUT_FILE = BASE_PATH + "/data/Input.xlsx";
    private static final String OUTPUT_FILE = BASE_PATH + "/OutputResults.xlsx";
    
    @org.junit.Test
    public void execution() {
        main(null);
    }
    
    public static void main(String[] args) {
        System.out.println("Starting Flipkart Direct Execution...");
        // ... (rest of main)
        
        // 1. Ensure Input Data Exists
        ensureInputDataExists();
        
        // 2. Read Data
        List<Map<String, String>> testData = readTestData();
        if (testData.isEmpty()) {
            System.out.println("No data found in " + INPUT_FILE);
            return;
        }

        // 3. Setup Driver
        // Robust path finding for driver
        String driverPath = null;
        String[] possibleDriverPaths = {
            "driver/chromedriver.exe",           // From Project Root
            "../driver/chromedriver.exe",        // From Direct folder
            "../../driver/chromedriver.exe"      // From src/test/java/direct
        };
        
        for (String path : possibleDriverPaths) {
            File driverFile = new File(path);
            if (driverFile.exists()) {
                driverPath = driverFile.getAbsolutePath();
                break;
            }
        }

        if (driverPath == null) {
            System.err.println("ERROR: Could not find chromedriver.exe!");
            System.err.println("Checked paths: ");
            for (String p : possibleDriverPaths) System.err.println(" - " + new File(p).getAbsolutePath());
            return;
        }

        System.setProperty("webdriver.chrome.driver", driverPath);
        System.out.println("Using ChromeDriver from: " + driverPath);
        
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--remote-allow-origins=*");
        
        WebDriver driver = null;
        try {
            driver = new ChromeDriver(options);
        } catch (Exception e) {
            System.err.println("FAILED to launch browser: " + e.getMessage());
            e.printStackTrace();
            return;
        }
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        
        Map<String, String> results = new LinkedHashMap<>();

        try {
            // 4. Process Each Row
            for (Map<String, String> row : testData) {
                String searchTerm = row.get("Search Term");
                String matchText = row.get("Match Text");
                
                System.out.println("\n--- Processing: " + searchTerm + " ---");
                
                try {
                    // Navigate / Reset
                    if (!driver.getCurrentUrl().contains("flipkart.com")) {
                        driver.get("https://www.flipkart.com");
                    }
                    
                    // Close Login Popup if present using simple logic
                    try {
                        WebElement closeBtn = driver.findElement(By.cssSelector("button._2KpZ6l._2doB4z, span._30XB9F"));
                        if (closeBtn.isDisplayed()) closeBtn.click();
                    } catch (Exception ignore) {}

                    // Search
                    WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(By.name("q")));
                    
                    // Clear cleanly (Ctrl+A + Backspace)
                    searchBox.sendKeys(Keys.chord(Keys.CONTROL, "a"));
                    searchBox.sendKeys(Keys.BACK_SPACE);
                    Thread.sleep(500);
                    searchBox.sendKeys(searchTerm);
                    searchBox.sendKeys(Keys.ENTER);
                    
                    // Wait for results
                    wait.until(ExpectedConditions.presenceOfElementLocated(
                            By.cssSelector("div._4rR01T, div[data-id], a.s1Q9rs, div.KzDlHZ"))); // Multiple selectors for robustness

                    // Click first product
                    WebElement product = driver.findElement(By.cssSelector("div._4rR01T, div[data-id], a.s1Q9rs, div.KzDlHZ"));
                    String productTitle = product.getText();
                    product.click();
                    
                    // Switch to new tab
                    String originalHandle = driver.getWindowHandle();
                    Set<String> handles = driver.getWindowHandles();
                    for (String h : handles) {
                        if (!h.equals(originalHandle)) {
                            driver.switchTo().window(h);
                            break;
                        }
                    }
                    
                    // Validate Text
                    boolean isMatch = false;
                    try {
                        // Wait briefly for page load
                        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
                        String pageText = driver.findElement(By.tagName("body")).getText();
                        
                        if (pageText.contains(matchText)) {
                            isMatch = true;
                            System.out.println("Match found for: " + matchText);
                        } else {
                            System.out.println("Text not found. Expected: " + matchText);
                        }
                    } catch (Exception e) {
                        System.out.println("Error reading product page: " + e.getMessage());
                    }
                    
                    // Clos tab and switch back
                    driver.close();
                    driver.switchTo().window(originalHandle);
                    
                    results.put(searchTerm, isMatch ? "Pass" : "Fail");
                    
                } catch (Exception e) {
                    System.out.println("Error processing " + searchTerm + ": " + e.getMessage());
                    results.put(searchTerm, "Error: " + e.getMessage());
                    
                    // Recover for next iteration
                    try { driver.get("https://www.flipkart.com"); } catch (Exception ex) {}
                }
            }
            
            // 5. Write Results
            writeResults(results);
            
        } finally {
            if (driver != null) driver.quit();
        }
    }
    
    // --- Utilities ---

    private static void ensureInputDataExists() {
        File file = new File(INPUT_FILE);
        if (file.exists()) return;
        
        System.out.println("Creating sample input file at " + INPUT_FILE);
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Data");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Search Term");
            header.createCell(1).setCellValue("Match Text");
            
            Object[][] data = {
                {"apple", "128 GB"},
                {"laptop", "Core"},
                {"shoe", "Men"}
            };
            
            for (int i = 0; i < data.length; i++) {
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue((String)data[i][0]);
                row.createCell(1).setCellValue((String)data[i][1]);
            }
            
            file.getParentFile().mkdirs();
            try (FileOutputStream fos = new FileOutputStream(file)) {
                wb.write(fos);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static List<Map<String, String>> readTestData() {
        List<Map<String, String>> list = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(INPUT_FILE);
             Workbook wb = new XSSFWorkbook(fis)) {
            
            Sheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                String term = row.getCell(0).getStringCellValue();
                String match = row.getCell(1).getStringCellValue();
                
                Map<String, String> map = new LinkedHashMap<>();
                map.put("Search Term", term);
                map.put("Match Text", match);
                list.add(map);
            }
        } catch (Exception e) {
            System.err.println("Error reading input: " + e.getMessage());
        }
        return list;
    }

    private static void writeResults(Map<String, String> results) {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Results");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Search Term");
            header.createCell(1).setCellValue("Status");
            
            int rowNum = 1;
            for (Map.Entry<String, String> entry : results.entrySet()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(entry.getKey());
                row.createCell(1).setCellValue(entry.getValue());
            }
            
            try (FileOutputStream fos = new FileOutputStream(OUTPUT_FILE)) {
                wb.write(fos);
            }
            System.out.println("Results written to " + OUTPUT_FILE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
