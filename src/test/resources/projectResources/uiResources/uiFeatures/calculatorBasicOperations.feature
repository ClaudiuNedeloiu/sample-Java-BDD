@ui @google @calculator
Feature: Basic arithmetic on the Google calculator
  As a Google Search user
  I want to do quick calculations in the browser
  So that I don't need a separate calculator app

  # Background runs before every scenario in this file, including the ones inside Rules
  Background:
    Given the Google calculator is open

  Rule: Addition and subtraction

    @smoke
    Scenario: Add two numbers
      When the user calculates 7 plus 8
      Then the result should be "15"

    Scenario Outline: Subtract <b> from <a>
      When the user calculates <a> minus <b>
      Then the result should be "<result>"

      Examples:
        | a  | b  | result |
        | 20 | 5  | 15     |
        | 9  | 12 | -3     |
        | 0  | 0  | 0      |

  Rule: Multiplication and division

    # Placeholders can be used in the scenario name too
    Scenario Outline: <a> <operation> <b> = <result>
      When the user calculates <a> <operation> <b>
      Then the result should be "<result>"

      # Each Examples table can have its own name and tags
      @smoke
      Examples: Whole numbers
        | a     | operation  | b     | result     |
        | 6     | times      | 7     | 42         |
        | 56    | divided by | 8     | 7          |
        | 99999 | times      | 99999 | 9999800001 |

      @regression
      Examples: Decimal results
        | a | operation  | b | result |
        | 1 | divided by | 4 | 0.25   |
        | 7 | divided by | 2 | 3.5    |

    @edge-case
    Scenario: Dividing by zero
      When the user calculates 5 divided by 0
      Then the result should be "Infinity"
