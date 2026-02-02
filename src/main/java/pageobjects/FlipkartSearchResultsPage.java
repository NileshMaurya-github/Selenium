package pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object Model for Flipkart Search Results Page
 */
public class FlipkartSearchResultsPage extends BasePage {

    // ===========================================
    // Search Results Elements
    // ===========================================

    @FindBy(css = "div._1AtVbE")
    private List<WebElement> productCards;

    @FindBy(css = "div._4rR01T")
    private List<WebElement> productTitles;

    @FindBy(css = "a._1fQZEK")
    private List<WebElement> productLinks;

    @FindBy(css = "div._2kHMtA")
    private List<WebElement> productContainers;

    @FindBy(css = "a._2rpwqI")
    private List<WebElement> productAnchors;

    // Alternative selectors for different page layouts
    @FindBy(css = "div._13oc-S")
    private List<WebElement> gridProductCards;

    @FindBy(css = "a.s1Q9rs")
    private List<WebElement> gridProductLinks;

    @FindBy(css = "div._2B099V")
    private List<WebElement> searchResultItems;

    // No results
    @FindBy(css = "div._1VzZbI")
    private WebElement noResultsMessage;

    // ===========================================
    // Constructor
    // ===========================================

    public FlipkartSearchResultsPage(WebDriver driver) {
        super(driver);
        waitForPageLoad();
    }

    // ===========================================
    // Page Actions
    // ===========================================

    /**
     * Check if search results are displayed
     */
    public boolean areSearchResultsDisplayed() {
        try {
            // Fast check first using main product selectors
            if (!driver.findElements(By.cssSelector("div._4rR01T")).isEmpty() || 
                !driver.findElements(By.cssSelector("div[data-id]")).isEmpty()) {
                return true;
            }
            
            // Wait up to 3 seconds for results (reduced from 5s hard sleep)
            try {
                return new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(3))
                    .until(d -> !d.findElements(By.cssSelector("div._4rR01T, div[data-id], a.s1Q9rs")).isEmpty());
            } catch (Exception e) {
                // If explicit wait fails, fall back to checking other selectors quickly
            }
            
            // Check other selectors without waiting
            String[] selectors = {
                "div._4rR01T",           // Product title
                "a._2rpwqI",             // Product link
                "a.s1Q9rs",              // Grid product link
                "div._2kHMtA a",         // Container links
                "div[data-id]",          // Products with data-id
                "div.KzDlHZ",            // New product title
                "div.CGtC98"             // New Flipkart product containers
            };
            
            for (String selector : selectors) {
                if (!driver.findElements(By.cssSelector(selector)).isEmpty()) {
                    return true;
                }
            }
            
            return false;
            
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get count of search results
     */
    public int getResultCount() {
        try {
            List<WebElement> allProducts = driver.findElements(
                    By.cssSelector("div._4rR01T, a._2rpwqI, a.s1Q9rs"));
            return allProducts.size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Get list of product titles
     */
    public List<String> getProductTitles() {
        try {
            List<WebElement> titles = driver.findElements(By.cssSelector("div._4rR01T, a._2rpwqI, a.s1Q9rs"));
            return titles.stream()
                    .map(WebElement::getText)
                    .filter(text -> !text.isEmpty())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return List.of();
        }
    }

    /**
     * Check if product exists in results
     */
    public boolean isProductInResults(String productName) {
        List<String> titles = getProductTitles();
        return titles.stream()
                .anyMatch(title -> title.toLowerCase().contains(productName.toLowerCase()));
    }

    /**
     * Click on product by name (partial match)
     */
    public FlipkartProductPage clickOnProduct(String productName) {
        System.out.println("Searching for product: " + productName);
        
        try {
            Thread.sleep(3000);
            
            // Updated selectors for Flipkart's current layout
            String[] productSelectors = {
                "div._4rR01T",              // Product title div
                "a._2rpwqI",                // Product anchor
                "a.s1Q9rs",                 // Grid product link
                "a._1fQZEK",                // Alternative anchor
                "div.KzDlHZ",               // New product title
                "a.CGtC98",                 // New product anchor
                "div._75nlfW a",            // Product card links
                "div.tUxRFH a",             // Product wrapper links
                "a[href*='/p/']"            // Product page links
            };
            
            // Try each selector to find matching product
            for (String selector : productSelectors) {
                List<WebElement> elements = driver.findElements(By.cssSelector(selector));
                for (WebElement element : elements) {
                    String text = element.getText();
                    if (!text.isEmpty() && text.toLowerCase().contains(productName.toLowerCase())) {
                        scrollIntoView(element);
                        clickElement(element);
                        switchToNewWindow();
                        System.out.println("Clicked on product: " + text);
                        return new FlipkartProductPage(driver);
                    }
                }
            }

            // If product name not found, click first available product
            System.out.println("Specific product not found, clicking first available...");
            for (String selector : productSelectors) {
                List<WebElement> elements = driver.findElements(By.cssSelector(selector));
                if (!elements.isEmpty()) {
                    WebElement firstProduct = elements.get(0);
                    scrollIntoView(firstProduct);
                    clickElement(firstProduct);
                    switchToNewWindow();
                    System.out.println("Clicked on first available product using: " + selector);
                    return new FlipkartProductPage(driver);
                }
            }

            throw new RuntimeException("No products found on page");

        } catch (Exception e) {
            System.out.println("Error clicking product: " + e.getMessage());
            throw new RuntimeException("Could not find product: " + productName);
        }
    }

    /**
     * Click on first product in results
     */
    public FlipkartProductPage clickFirstProduct() {
        try {
            Thread.sleep(2000);
            
            List<WebElement> products = driver.findElements(
                    By.cssSelector("div._4rR01T, a._2rpwqI, a.s1Q9rs, a._1fQZEK"));
            
            if (!products.isEmpty()) {
                WebElement firstProduct = products.get(0);
                scrollIntoView(firstProduct);
                clickElement(firstProduct);
                switchToNewWindow();
                System.out.println("Clicked on first product");
            }
            
            return new FlipkartProductPage(driver);
        } catch (Exception e) {
            throw new RuntimeException("Could not click first product: " + e.getMessage());
        }
    }

    /**
     * Check if no results message is displayed
     */
    public boolean isNoResultsDisplayed() {
        try {
            return noResultsMessage.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
