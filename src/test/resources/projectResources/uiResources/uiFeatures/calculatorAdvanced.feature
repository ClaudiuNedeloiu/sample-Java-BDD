@ui @google @calculator
Feature: Data tables, doc strings and other Cucumber features
  Same Google calculator, showing the different ways
  a step can receive data from a feature file.

  Background:
    Given the Google calculator is open

  Scenario: Pressing keys from a one-row data table
    When the user presses the keys:
      | 9 | * | 9 | = |
    Then the result should be "81"

  Scenario: Pressing keys from a one-column data table
    When the user presses the keys:
      | 1 |
      | 2 |
      | + |
      | 3 |
      | = |
    Then the result should be "15"

  Scenario: The same step text with "presses" or "clicks"
    When the user clicks the "7" key
    And the user presses the "+" key
    And the user clicks the "3" key
    And the user presses the "=" key
    Then the result should be "10"

  Scenario: Operator precedence and parentheses
    When the user calculates the expression "2+3*4"
    Then the result should be "14"
    When the user clears the calculator
    And the user calculates the expression "(2+3)*4"
    Then the result should be "20"

  Scenario: A long expression passed as a doc string
    When the user enters the expression:
      """
      (12 + 8) * 3 - 10
      """
    Then the result should be "50"

  Scenario: Several calculations from a data table mapped to objects
    When the user performs the following calculations:
      | expression | result |
      | 1+1        | 2      |
      | 2.5*4      | 10     |
      | 100/8      | 12.5   |
      | 50%        | 0.5    |
      | 10-15      | -5     |
    Then every calculation gives the expected result

  Scenario: Square root with a regular-expression step
    When the user calculates the square root of 81
    Then the result should be "9"

  Scenario: Decimal result compared with a tolerance
    When the user calculates the expression "0.1+0.2"
    Then the result should be approximately 0.3

  # @wip is excluded by CukesRunner ("@google and not @wip"); its step is still pending
  @wip
  Scenario: Scientific functions
    When the user switches to scientific mode
    Then the result should be "0"
