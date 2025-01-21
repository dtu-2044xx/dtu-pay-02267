Feature: Token
  Scenario: Customer ask for tokens, when they have more than 1 token
    Given a customer with name "Susan", last name "Baldwin", and CPR "030157-4422"
    And the customer is registered with the bank with an initial balance of 1000 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 2 tokens
    When the customer request for 1 token
    Then an error message is given saying "User has enough tokens"
    And the existing 2 tokens remains the same
