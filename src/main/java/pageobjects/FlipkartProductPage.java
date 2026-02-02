package pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * Page Object Model for Flipkart Product Details Page
 */
public class FlipkartProductPage extends BasePage {

    // ===========================================
    // Product Details Elements
    // ===========================================

    @FindBy(css = "span.B_NuCI")
    private WebElement productTitle;

    @FindBy(css = "h1.yhB1nd span")
    private WebElement productTitleAlt;

    @FindBy(css = "div._30jeq3._16Jk6d")
    private WebElement productPrice;

    @FindBy(css = "div._1AtVbE._3Je-S-")
    private WebElement productDescription;

    @FindBy(css = "div._1mXcCf")
    private WebElement productHighlights;

    @FindBy(css = "div._3k-BhJ")
    private WebElement productSpecifications;

    @FindBy(css = "button._2KpZ6l._2U9uOA._3v1-ww")
    private WebElement addToCartButton;

    @FindBy(css = "button._2KpZ6l._2U9uOA._3AWRsL")
    private WebElement buyNowButton;

    @FindBy(css = "div._2418kt")
    private WebElement productRating;

    @FindBy(css = "div.X3BRps")
    private WebElement highlightsSection;

    @FindBy(css = "div._3pLy-c")
    private WebElement specsTable;

    // ===========================================
    // Constructor
    // ===========================================

    public FlipkartProductPage(WebDriver driver) {
        super(driver);
        waitForPageLoad();
    }

    // ===========================================
    // Page Actions
    // ===========================================

    /**
     * Get product name/title
     */
    public String getProductName() {
        try {
            return getText(productTitle);
        } catch (Exception e) {
            try {
                return getText(productTitleAlt);
            } catch (Exception ex) {
                return driver.getTitle();
            }
        }
    }

    /**
     * Get product price
     */
    public String getProductPrice() {
        try {
            return getText(productPrice);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Check if specific text is present on the product page
     */
    public boolean isTextPresentOnProductPage(String expectedText) {
        System.out.println("Checking for text: " + expectedText);
        
        try {
            Thread.sleep(2000); // Wait for page to fully load
            
            // Method 1: Check page source
            String pageSource = driver.getPageSource();
            if (pageSource.contains(expectedText)) {
                System.out.println("Text '" + expectedText + "' found in page source");
                return true;
            }

            // Method 2: Check body text
            String bodyText = driver.findElement(By.tagName("body")).getText();
            if (bodyText.contains(expectedText)) {
                System.out.println("Text '" + expectedText + "' found in body text");
                return true;
            }

            // Method 3: Check highlights section
            try {
                List<WebElement> highlights = driver.findElements(By.cssSelector("div._21Ahn- li"));
                for (WebElement highlight : highlights) {
                    if (highlight.getText().contains(expectedText)) {
                        System.out.println("Text '" + expectedText + "' found in highlights");
                        return true;
                    }
                }
            } catch (Exception ignored) {}

            // Method 4: Check specifications
            try {
                List<WebElement> specs = driver.findElements(By.cssSelector("table._14cfVK tr"));
                for (WebElement spec : specs) {
                    if (spec.getText().contains(expectedText)) {
                        System.out.println("Text '" + expectedText + "' found in specifications");
                        return true;
                    }
                }
            } catch (Exception ignored) {}

            System.out.println("Text '" + expectedText + "' NOT found on page");
            return false;

        } catch (Exception e) {
            System.out.println("Error checking text: " + e.getMessage());
            return false;
        }
    }

    /**
     * Validate text and return Pass/Fail status
     */
    public String validateTextAndGetStatus(String expectedText) {
        boolean isPresent = isTextPresentOnProductPage(expectedText);
        String status = isPresent ? "Pass" : "Fail";
        System.out.println("Validation result for '" + expectedText + "': " + status);
        return status;
    }

    /**
     * Check if product page is loaded
     */
    public boolean isProductPageLoaded() {
        try {
            waitForPageLoad();
            // Check if we're on a product page
            String currentUrl = driver.getCurrentUrl();
            return currentUrl.contains("flipkart.com") && 
                   (currentUrl.contains("/p/") || currentUrl.contains("pid="));
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get all product highlights as text
     */
    public String getProductHighlights() {
        try {
            return getText(highlightsSection);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Add product to cart
     */
    public void addToCart() {
        try {
            clickElement(addToCartButton);
            System.out.println("Product added to cart");
        } catch (Exception e) {
            System.out.println("Add to cart button not found");
        }
    }

    /**
     * Click Buy Now
     */
    public void clickBuyNow() {
        try {
            clickElement(buyNowButton);
            System.out.println("Clicked Buy Now");
        } catch (Exception e) {
            System.out.println("Buy Now button not found");
        }
    }

    /**
     * Get all page text for validation
     */
    public String getAllPageText() {
        try {
            return driver.findElement(By.tagName("body")).getText();
        } catch (Exception e) {
            return "";
        }
    }

    // Import for List
    private java.util.List<WebElement> findElements(By locator) {
        return driver.findElements(locator);
    }
}
