Feature: Reports
  Scenario: Merchant successfully gets the report
    Given a customer with name "Susan", last name "Baldwin", and CPR "030157-4422"
    And the customer is registered with the bank with an initial balance of 1000 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 1 tokens
    And a merchant with name "Daniel", last name "Oliver", and CPR "131164-3047"
    And the merchant is registered with the bank with an initial balance of 1000 kr
    And the merchant is registered with DTU Pay using their bank account
    When the merchant initiates a payment for 10 kr by the customer
    Then the payment is successful
    When the merchant gets the report for themselves
    Then a list containing 1 payment(s) is received
    And the payment amount is 10 kr
    And the token is the same as the one the customer received
