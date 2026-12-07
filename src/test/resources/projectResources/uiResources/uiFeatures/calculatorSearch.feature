@ui @google @search @onlyOne
Feature: Calculations typed directly in the Google search box
  Google opens the calculator by itself when the search is a math expression.

  Scenario Outline: Google answers "<query>" with the calculator
    When the user searches Google for "<query>"
    Then the result should be "<result>"

    Examples:
      | query      | result |
      | 12*3       | 36     |
      | 100/4      | 25     |
      | 2^10       | 1024   |
      | sqrt(144)  | 12     |
      | 15% of 200 | 30     |
