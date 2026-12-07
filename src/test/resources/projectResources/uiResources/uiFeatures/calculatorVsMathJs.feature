@ui @google @calculator @hybrid
Feature: Google calculator agrees with the math.js API
  UI + API in one scenario: the expression is calculated in the Google calculator (browser)
  and the result is checked against the math.js REST API.

  Background:
    Given the Google calculator is open

  Scenario Outline: Google and math.js give the same result for "<expression>"
    When the user calculates the expression "<expression>"
    Then the result matches the math.js API result for "<expression>"

    Examples:
      | expression |
      | 2+3*4      |
      | (2+3)*4    |
      | 7/2        |
      | 100/8      |
      | 10-15      |
