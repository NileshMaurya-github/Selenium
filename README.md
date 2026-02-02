# Flipkart Test Automation Framework
## Selenium + Cucumber BDD

### 📁 Project Structure

```
SeleniumAutomation/
├── .idea/                          # IntelliJ IDEA settings
├── config/
│   └── config.properties           # Test configuration
├── driver/
│   └── chromedriver.exe           # ChromeDriver (download required)
├── feature/
│   └── FlipkartSearch.feature     # Cucumber feature files
├── src/
│   └── main/java/
│       ├── pageobjects/           # Page Object Model classes
│       │   ├── BasePage.java
│       │   ├── FlipkartHomePage.java
│       │   ├── FlipkartSearchResultsPage.java
│       │   └── FlipkartProductPage.java
│       └── utility/               # Utility classes
│           ├── ConfigReader.java
│           ├── DriverManager.java
│           ├── ExcelUtil.java
│           └── ScreenshotUtil.java
├── src/test/java/
│   ├── stepdefinition/            # Step definitions
│   │   └── FlipkartSteps.java
│   └── runner/                    # Test runner
│       └── TestRunner.java
├── testdata/
│   ├── InputAccounts.xlsx         # Input Excel (search terms)
│   └── OutputResults.xlsx         # Output Excel (results)
├── test-output/
│   └── Screenshots/               # Test screenshots
├── target/
│   ├── cucumber-html-report/      # Cucumber HTML report
│   ├── cucumber.json              # Cucumber JSON report
│   └── cucumber-report.xml        # JUnit XML report
├── main.iml                       # Main module file
├── test.iml                       # Test module file
└── pom.xml                        # Maven configuration
```

### 🚀 Setup Instructions

#### 1. Download ChromeDriver

1. Check your Chrome version: `chrome://settings/help`
2. Download matching ChromeDriver from: https://googlechromelabs.github.io/chrome-for-testing/
3. Extract `chromedriver.exe` to `driver/` folder

#### 2. Install Dependencies

```bash
mvn clean install -DskipTests
```

#### 3. Create Input Excel (Optional)

The framework will auto-create sample input if not found. Or create `testdata/InputAccounts.xlsx`:

| Search Term |
|-------------|
| iPhone 15   |
| Samsung     |
| OnePlus     |

#### 4. Run Tests

```bash
# Run all tests
mvn test

# Run smoke tests
mvn test -Dcucumber.filter.tags="@SmokeTest"

# Run data-driven tests
mvn test -Dcucumber.filter.tags="@DataDriven"
```

### 📊 Test Scenario

1. Navigate to https://www.flipkart.com/
2. Close login popup
3. Search for product from Excel
4. Click on product result
5. Validate expected text on product page
6. Save Pass/Fail status to output Excel

### 📝 Configuration

Edit `config/config.properties`:

```properties
base.url=https://www.flipkart.com/
browser=chrome
chromedriver.path=driver/chromedriver.exe
search.term=iPhone 15
expected.text=A16 Bionic
```

### 📈 Reports

After test execution:
- **HTML Report**: `target/cucumber-html-report/index.html`
- **JSON Report**: `target/cucumber.json`
- **Screenshots**: `test-output/Screenshots/`
- **Results Excel**: `testdata/OutputResults.xlsx`

### ⚠️ Important Notes

1. **ChromeDriver**: Must match your Chrome browser version
2. **Flipkart Popup**: Framework auto-handles login popup
3. **Network**: Ensure stable internet for Flipkart access
