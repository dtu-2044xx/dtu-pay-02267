Feature: Payment

  Scenario: Successful Payment
    Given a customer with name "Susan", last name "Baldwin", and CPR "030157-44220"
    And the customer is registered with the bank with an initial balance of 1000 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 1 token
    And a merchant with name "Daniel", last name "Oliver", and CPR "131164-30470"
    And the merchant is registered with the bank with an initial balance of 1000 kr
    And the merchant is registered with DTU Pay using their bank account
    When the merchant initiates a payment for 10 kr by the customer
    Then the payment is successful
    And the balance of the customer at the bank is 990 kr
    And the balance of the merchant at the bank is 1010 kr



  Scenario: Signing up using already registered bank account
    Given a customer with name "Susan", last name "Baldwin", and CPR "030157-44220"
    And the customer is registered with the bank with an initial balance of 1000 kr
    And the customer is registered with DTU Pay using their bank account
    When the customer registers with DTU Pay again with the same bank account
    Then an error message is given saying "Bank account already registered at DTU Pay"
