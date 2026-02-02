package stepdefinition;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import pageobjects.FlipkartHomePage;
import pageobjects.FlipkartProductPage;
import pageobjects.FlipkartSearchResultsPage;
import utility.ConfigReader;
import utility.DriverManager;
import utility.ExcelUtil;
import utility.ScreenshotUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Step Definitions for Flipkart Search Scenarios
 */
public class FlipkartSteps {

    private WebDriver driver;
    private FlipkartHomePage homePage;
    private FlipkartSearchResultsPage searchResultsPage;
    private FlipkartProductPage productPage;

    // Updated data structure
    private List<Map<String, String>> testDataList;
    
    // Test state
    private Map<String, String> testResults = new LinkedHashMap<>();
    private String currentSearchTerm;
    private String lastResult;

    // ==========================================
    // Setup and Teardown (Before/After)
    // ==========================================

    @Before
    public void setUp(Scenario scenario) {
        System.out.println("========================================");
        System.out.println("Starting Scenario: " + scenario.getName());
        System.out.println("========================================");
        
        driver = DriverManager.initDriver();
        testResults.clear();
    }

    @After
    public void tearDown(Scenario scenario) {
        // Take screenshot on failure
        if (scenario.isFailed()) {
            String screenshotPath = ScreenshotUtil.captureFailureScreenshot(
                    driver, scenario.getName().replaceAll("[^a-zA-Z0-9]", "_"));
            System.out.println("FAILED - Screenshot: " + screenshotPath);
        }

        // Save test results to Excel if we have results
        if (!testResults.isEmpty()) {
            String outputPath = "testdata/SmokeTestResults.xlsx";
            ExcelUtil.writeResultsToExcel(outputPath, testResults);
            System.out.println("Test results saved to: " + outputPath);
        } else if (currentSearchTerm != null) {
            String status = scenario.isFailed() ? "Fail" : "Pass";
            testResults.put(currentSearchTerm, status);
            String outputPath = "testdata/SmokeTestResults.xlsx";
            ExcelUtil.writeResultsToExcel(outputPath, testResults);
            System.out.println("Test results saved to: " + outputPath);
        }

        // Quit driver
        DriverManager.quitDriver();

        System.out.println("========================================");
        System.out.println("Completed: " + scenario.getName());
        System.out.println("Status: " + (scenario.isFailed() ? "FAILED" : "PASSED"));
        System.out.println("========================================");
    }

    // ==========================================
    // Given Steps
    // ==========================================

    @Given("I launch the browser and navigate to Flipkart")
    public void iLaunchTheBrowserAndNavigateToFlipkart() {
        String baseUrl = ConfigReader.getBaseUrl();
        homePage = new FlipkartHomePage(driver);
        homePage.navigateTo(baseUrl);

        assertTrue("Home page should be loaded", homePage.isHomePageLoaded());
        System.out.println("Navigated to: " + baseUrl);
    }

    @Given("I have account data loaded from Excel {string}")
    public void iHaveAccountDataLoadedFromExcel(String excelPath) {
        testDataList = ExcelUtil.readTestDataFromExcel(excelPath);

        assertFalse("At least one test data row should be loaded", testDataList.isEmpty());
        System.out.println("Loaded " + testDataList.size() + " test data rows from Excel");
    }

    // ...

    @When("I process each account by searching on Flipkart")
    public void iProcessEachAccountBySearchingOnFlipkart() {
        System.out.println("Processing " + testDataList.size() + " test data rows...");

        for (Map<String, String> rowData : testDataList) {
            String searchTerm = rowData.get("SearchTerm");
            String expectedText = rowData.get("MatchText");
            
            System.out.println("\n--- Processing: " + searchTerm + " (Expecting: " + expectedText + ") ---");

            try {
                // Optimize: Only navigate home if search box is not visible/interaction fails
                boolean readyToSearch = false;
                try {
                    if (homePage == null) homePage = new FlipkartHomePage(driver);
                    // Try to find search box on current page
                    if (driver.findElements(org.openqa.selenium.By.name("q")).size() > 0) {
                        readyToSearch = true;
                    }
                } catch (Exception e) {
                    readyToSearch = false;
                }

                if (!readyToSearch) {
                    homePage.navigateTo(ConfigReader.getBaseUrl());
                    homePage.closeLoginPopupIfDisplayed();
                }

                // Search
                searchResultsPage = homePage.searchByEnter(searchTerm);

                // Check if results exist
                if (searchResultsPage.areSearchResultsDisplayed()) {
                    // Click on product (try first product)
                    productPage = searchResultsPage.clickFirstProduct();

                    // Check for expected text
                    boolean textFound = productPage.isTextPresentOnProductPage(expectedText);
                    
                    String status = textFound ? "Pass" : "Fail";
                    // Append notes if failed
                    if (!textFound) {
                        status += "|Text '" + expectedText + "' not found";
                    }
                    
                    testResults.put(searchTerm, status);
                    System.out.println("Account: " + searchTerm + " - Status: " + status);
                    
                    // Close the product tab to return to main tab for next search
                    // This keeps the browser state cleaner/faster
                    try {
                        String currentHandle = driver.getWindowHandle();
                        java.util.Set<String> handles = driver.getWindowHandles();
                        if (handles.size() > 1) {
                            driver.close(); // Close product tab
                            // Switch back to original tab
                            for (String handle : handles) {
                                if (!handle.equals(currentHandle)) {
                                    driver.switchTo().window(handle);
                                    break;
                                }
                            }
                            // Fallback to first handle if logic fails
                            if (driver.getWindowHandles().size() > 0) {
                                driver.switchTo().window(driver.getWindowHandles().iterator().next());
                            }
                        }
                    } catch (Exception e) {
                        // Ignore window closing errors, just navigate home next time
                        System.out.println("Warning: Could not close product tab: " + e.getMessage());
                    }

                } else {
                    testResults.put(searchTerm, "Fail|No search results found");
                    System.out.println("No results found for: " + searchTerm);
                }

            } catch (Exception e) {
                testResults.put(searchTerm, "Fail|Error: " + e.getMessage());
                System.out.println("Error processing " + searchTerm + ": " + e.getMessage());
                
                // If error occurs, force navigation home next time
                homePage = null; 
            }
        }

        System.out.println("\nProcessed " + testDataList.size() + " rows");
    }

    @When("I click on the first product containing {string}")
    public void iClickOnTheFirstProductContaining(String productName) {
        productPage = searchResultsPage.clickOnProduct(productName);
        assertTrue("Product page should be loaded", productPage.isProductPageLoaded());
        System.out.println("Clicked on product: " + productName);
    }

    // ==========================================
    // Then Steps
    // ==========================================

    @Then("I should see search results displayed")
    public void iShouldSeeSearchResultsDisplayed() {
        assertTrue("Search results should be displayed",
                searchResultsPage.areSearchResultsDisplayed());
        System.out.println("Search results displayed: " + searchResultsPage.getResultCount() + " items");
    }

    @Then("I should see the text {string} on the product page")
    public void iShouldSeeTheTextOnTheProductPage(String expectedText) {
        boolean isPresent = productPage.isTextPresentOnProductPage(expectedText);

        if (isPresent) {
            lastResult = "Pass";
            System.out.println("Text '" + expectedText + "' found - PASS");
        } else {
            lastResult = "Fail";
            System.out.println("Text '" + expectedText + "' NOT found - FAIL");
        }

        // Add to results
        if (currentSearchTerm != null) {
            testResults.put(currentSearchTerm, lastResult);
        }

        assertTrue("Expected text should be present: " + expectedText, isPresent);
    }

    @Then("the test status should be {string}")
    public void theTestStatusShouldBe(String expectedStatus) {
        assertEquals("Test status should match", expectedStatus.toLowerCase(), lastResult.toLowerCase());
        System.out.println("Test status verified: " + lastResult);
    }

    @Then("I save the results to output Excel {string}")
    public void iSaveTheResultsToOutputExcel(String outputPath) {
        assertFalse("Results should not be empty", testResults.isEmpty());

        ExcelUtil.writeResultsToExcel(outputPath, testResults);

        // Print summary
        long passCount = testResults.values().stream()
                .filter(r -> r.equalsIgnoreCase("Pass"))
                .count();
        long failCount = testResults.size() - passCount;

        System.out.println("\n========================================");
        System.out.println("TEST EXECUTION SUMMARY");
        System.out.println("========================================");
        System.out.println("Output File: " + outputPath);
        System.out.println("Total: " + testResults.size());
        System.out.println("Passed: " + passCount);
        System.out.println("Failed: " + failCount);
        System.out.println("Success Rate: " + (passCount * 100 / testResults.size()) + "%");
        System.out.println("========================================");
    }
}
