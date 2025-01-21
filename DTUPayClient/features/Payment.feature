Feature: Payment

  Scenario: Successful Payment
    Given a customer with name "Susan", last name "Baldwin", and CPR "030757-4422"
    And the customer is registered with the bank with an initial balance of 1000.0 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 1 token
    And a merchant with name "Daniel", last name "Oliver", and CPR "131164-30470"
    And the merchant is registered with the bank with an initial balance of 1000.0 kr
    And the merchant is registered with DTU Pay using their bank account
    When the merchant initiates a payment for 10.0 kr by the customer
    Then the payment is successful
    And the balance of the customer at the bank is 990.0 kr
    And the balance of the merchant at the bank is 1010.0 kr

  Scenario: Double Payment
    Given a customer with name "Susan", last name "Baldwin", and CPR "030757-4422"
    And the customer is registered with the bank with an initial balance of 1000.0 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 4 tokens
    And a merchant with name "Daniel", last name "Oliver", and CPR "131164-30470"
    And the merchant is registered with the bank with an initial balance of 1000.0 kr
    And the merchant is registered with DTU Pay using their bank account
    When the merchant initiates a payment for 10.0 kr and another payment of 40.0 by the customer at the same time
    Then the payment is successful
    And the balance of the customer at the bank is 950.0 kr
    And the balance of the merchant at the bank is 1050.0 kr

  Scenario: Merchant attempts to reuse a token
    Given a customer with name "Susan", last name "Baldwin", and CPR "030157-4422"
    And the customer is registered with the bank with an initial balance of 1000.0 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 1 token
    And a merchant with name "Daniel", last name "Oliver", and CPR "131164-3047"
    And the merchant is registered with the bank with an initial balance of 1000.0 kr
    And the merchant is registered with DTU Pay using their bank account
    When the merchant initiates a payment for 10.0 kr by the customer
    Then the payment is successful
    And the balance of the customer at the bank is 990.0 kr
    And the balance of the merchant at the bank is 1010.0 kr
    And the merchant initiates a payment for 10.0 kr by the customer with the same token
    Then the payment is not successful
    Then an error message is given saying "Customer token is already used"
    And the balance of the customer at the bank is 990.0 kr
    And the balance of the merchant at the bank is 1010.0 kr

  Scenario: Merchant initiate payment with unknown customer token
    Given a merchant with name "Daniel", last name "Oliver", and CPR "131164-3047"
    And the merchant is registered with the bank with an initial balance of 1000.0 kr
    And the merchant is registered with DTU Pay using their bank account
    When the merchant initiates a payment for 10.0 kr with a made up token
    Then the payment is not successful
    And the balance of the merchant at the bank is 1000.0 kr
    And an error message is given saying "Unknown customer token was used for the payment"

  Scenario: Unknown merchant initiate the payment
    Given a customer with name "Susan", last name "Baldwin", and CPR "030157-4422-512"
    And the customer is registered with the bank with an initial balance of 1000.0 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 1 token
    When an unregistered merchant with ID "IDDONTEXIST" initiates a payment for 10.0 kr by the customer
    Then the payment is not successful
    And an error message is given saying "Unknown merchant id was used for the payment."
    And the balance of the customer at the bank is 1000.0 kr
