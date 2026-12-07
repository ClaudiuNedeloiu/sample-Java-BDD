@ui @google
Feature: Google Calculator

  @calculator
  Scenario: Open the Google calculator
    Given the user navigates to google.com
    When the user opens the calculator
    Then the calculator is displayed
    And the calculator display shows "0"
