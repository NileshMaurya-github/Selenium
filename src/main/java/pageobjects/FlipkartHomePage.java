package pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page Object Model for Flipkart Home Page
 */
public class FlipkartHomePage extends BasePage {

    // ===========================================
    // Login Popup Elements
    // ===========================================
    
    @FindBy(css = "button._2KpZ6l._2doB4z")
    private WebElement loginCloseButton;

    @FindBy(xpath = "//button[contains(text(),'✕')]")
    private WebElement loginCloseButtonAlt;

    @FindBy(css = "span._30XB9F")
    private WebElement loginPopupCloseIcon;

    // ===========================================
    // Search Elements
    // ===========================================

    @FindBy(name = "q")
    private WebElement searchBox;

    @FindBy(css = "input[name='q']")
    private WebElement searchBoxAlt;

    @FindBy(css = "button[type='submit']")
    private WebElement searchButton;

    @FindBy(xpath = "//button[@type='submit']")
    private WebElement searchButtonAlt;

    // ===========================================
    // Header Elements
    // ===========================================

    @FindBy(css = "img[title='Flipkart']")
    private WebElement flipkartLogo;

    @FindBy(linkText = "Login")
    private WebElement loginLink;

    @FindBy(css = "a[href*='cart']")
    private WebElement cartLink;

    // ===========================================
    // Constructor
    // ===========================================

    public FlipkartHomePage(WebDriver driver) {
        super(driver);
    }

    // ===========================================
    // Page Actions
    // ===========================================

    /**
     * Navigate to Flipkart home page
     */
    public FlipkartHomePage navigateTo(String url) {
        driver.get(url);
        waitForPageLoad();
        return this;
    }

    /**
     * Close login popup if displayed
     */
    public FlipkartHomePage closeLoginPopupIfDisplayed() {
        try {
            // Try multiple ways to close the popup
            Thread.sleep(2000); // Wait for popup to appear
            
            // Method 1: Close button with X
            if (isElementDisplayed(By.cssSelector("button._2KpZ6l._2doB4z"), 3)) {
                driver.findElement(By.cssSelector("button._2KpZ6l._2doB4z")).click();
                System.out.println("Closed login popup using CSS selector");
                return this;
            }
            
            // Method 2: Close icon span
            if (isElementDisplayed(By.cssSelector("span._30XB9F"), 2)) {
                driver.findElement(By.cssSelector("span._30XB9F")).click();
                System.out.println("Closed login popup using span icon");
                return this;
            }

            // Method 3: Generic close button
            if (isElementDisplayed(By.xpath("//button[contains(@class,'_2KpZ6l')]"), 2)) {
                driver.findElement(By.xpath("//button[contains(@class,'_2KpZ6l')]")).click();
                System.out.println("Closed login popup using XPath");
                return this;
            }

            // Method 4: Press Escape key
            driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            System.out.println("Pressed ESC to close popup");
            
        } catch (Exception e) {
            System.out.println("Login popup not displayed or already closed");
        }
        return this;
    }

    /**
     * Enter search term in search box
     */
    /**
     * Enter search term in search box
     */
    public FlipkartHomePage enterSearchTerm(String searchTerm) {
        try {
            WebElement searchInput = waitForVisibility(searchBox);
            // Use Keys to strictly clear the field (Ctrl+A -> Backspace)
            // This is more reliable for React/dynamic inputs than .clear()
            searchInput.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            searchInput.sendKeys(Keys.BACK_SPACE);
            Thread.sleep(500); // Brief wait for clear to register
            searchInput.sendKeys(searchTerm);
            System.out.println("Entered search term: " + searchTerm);
        } catch (Exception e) {
            try {
                // Try alternate locator with same robust clear logic
                WebElement searchInput = waitForVisibility(searchBoxAlt);
                searchInput.sendKeys(Keys.chord(Keys.CONTROL, "a"));
                searchInput.sendKeys(Keys.BACK_SPACE);
                Thread.sleep(500);
                searchInput.sendKeys(searchTerm);
            } catch (Exception ex) {
                System.out.println("Error entering search term: " + ex.getMessage());
            }
        }
        return this;
    }

    /**
     * Click search button
     */
    public FlipkartSearchResultsPage clickSearchButton() {
        try {
            clickElement(searchButton);
        } catch (Exception e) {
            clickElement(searchButtonAlt);
        }
        System.out.println("Clicked search button");
        return new FlipkartSearchResultsPage(driver);
    }

    /**
     * Search and press Enter
     */
    public FlipkartSearchResultsPage searchByEnter(String searchTerm) {
        enterSearchTerm(searchTerm);
        try {
            searchBox.sendKeys(Keys.ENTER);
        } catch (Exception e) {
            searchBoxAlt.sendKeys(Keys.ENTER);
        }
        waitForPageLoad();
        System.out.println("Searched by pressing Enter");
        return new FlipkartSearchResultsPage(driver);
    }

    /**
     * Complete search operation
     */
    public FlipkartSearchResultsPage searchForProduct(String searchTerm) {
        enterSearchTerm(searchTerm);
        return clickSearchButton();
    }

    /**
     * Check if home page is loaded
     */
    public boolean isHomePageLoaded() {
        waitForPageLoad();
        try {
            return isElementDisplayed(By.name("q"), 5);
        } catch (Exception e) {
            return driver.getCurrentUrl().contains("flipkart.com");
        }
    }

    /**
     * Check if Flipkart logo is displayed
     */
    public boolean isLogoDisplayed() {
        try {
            return flipkartLogo.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
