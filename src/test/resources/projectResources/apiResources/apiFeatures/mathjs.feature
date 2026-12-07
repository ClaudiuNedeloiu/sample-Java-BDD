@api @mathjs
Feature: math.js calculator REST API
  The public math.js API (https://api.mathjs.org) evaluates math expressions.
  GET returns the result as plain text; POST takes and returns JSON.

  Rule: GET /v4/?expr=...

    @smoke
    Scenario: Evaluate a simple expression
      When the client evaluates "2*(7-3)" with a GET request
      Then the response status code should be 200
      And the response body should be "8"
      And the response time should be below 5000 milliseconds

    Scenario Outline: "<expression>" evaluates to <result>
      When the client evaluates "<expression>" with a GET request
      Then the response status code should be 200
      And the response body should be "<result>"

      Examples: Arithmetic
        | expression | result |
        | 1+1        | 2      |
        | 7/2        | 3.5    |
        | 10-15      | -5     |
        | 2+3*4      | 14     |
        | (2+3)*4    | 20     |

      Examples: Functions and powers
        | expression | result |
        | sqrt(144)  | 12     |
        | 2^10       | 1024   |

      # math.js returns the raw floating point value and switches to exponent notation for big numbers
      Examples: Number formatting
        | expression  | result              |
        | 0.1+0.2     | 0.30000000000000004 |
        | 99999*99999 | 9.999800001e+9      |
        | 5/0         | Infinity            |

    Scenario: Limiting the number of significant digits
      When the client evaluates "1/3" with a GET request and precision 3
      Then the response status code should be 200
      And the response body should be "0.333"

    @negative
    Scenario Outline: Invalid expression "<expression>" is rejected
      When the client evaluates "<expression>" with a GET request
      Then the response status code should be 400
      And the response body should contain "<error>"

      Examples:
        | expression | error                          |
        | 2+         | Unexpected end of expression   |
        | 2*/3       | Value expected                 |
        | foo(2)     | Undefined function foo         |

  Rule: POST /v4/ with a JSON body

    Scenario: Evaluate one expression
      When the client evaluates "sqrt(81)" with a POST request
      Then the response status code should be 200
      And the response content type should contain "application/json"
      And the result should be "9"
      And the response error should be null

    Scenario: Evaluate several expressions in one request
      When the client evaluates these expressions with a POST request:
        | 1+1       |
        | sqrt(144) |
        | 10/4      |
      Then the response status code should be 200
      And the results should be:
        | 2   |
        | 12  |
        | 2.5 |
      And the response error should be null
      And the response should match the JSON schema "mathjsResponse.json"

    @negative
    Scenario: Invalid expression in a POST request
      When the client evaluates "2+" with a POST request
      Then the response status code should be 400
      And the response error should contain "Unexpected end of expression"
      And the response should match the JSON schema "mathjsResponse.json"
