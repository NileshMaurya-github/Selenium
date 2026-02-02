@FlipkartSearch @Regression
Feature: Flipkart Product Search and Validation
  As a user of Flipkart website
  I want to search for products and validate specific content
  So that I can verify the product information is correct

  Background:
    Given I launch the browser and navigate to Flipkart

  @DataDriven @Excel
  Scenario: Search products from Excel and validate content
    Given I have account data loaded from Excel "testdata/InputAccounts.xlsx"
    When I process each account by searching on Flipkart
    Then I save the results to output Excel "testdata/OutputResults.xlsx"

  @SmokeTest
  Scenario: Verify Flipkart search functionality
    When I close the login popup if displayed
    And I search for "iPhone 15" in the search box
    Then I should see search results displayed
    And I click on the first product containing "Apple iPhone 15"
    Then I should see the text "A16 Bionic" on the product page
    And the test status should be "Pass"

  @SingleSearch
  Scenario Outline: Search for individual product and validate
    When I close the login popup if displayed
    And I search for "<searchTerm>" in the search box
    And I click on the first product containing "<productName>"
    Then I should see the text "<expectedText>" on the product page
    And the test status should be "<expectedResult>"

    Examples:
      | searchTerm | productName        | expectedText | expectedResult |
      | iPhone 15  | Apple iPhone 15    | A16 Bionic   | Pass           |
      | Samsung    | Samsung Galaxy     | Android      | Pass           |
