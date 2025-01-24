Feature: Payment

  # @author Gustav (s204490)
  Scenario: Successful Payment
    Given a customer with name "Susan", last name "Baldwin", and CPR "030757-4422"
    And the customer is registered with the bank with an initial balance of 1000.0 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 1 token
    And a merchant with name "Daniel", last name "Oliver", and CPR "131164-3040"
    And the merchant is registered with the bank with an initial balance of 1000.0 kr
    And the merchant is registered with DTU Pay using their bank account
    When the merchant initiates a payment for 10.0 kr by the customer
    Then the payment is successful
    And the balance of the customer at the bank is 990.0 kr
    And the balance of the merchant at the bank is 1010.0 kr

  # @author Steven (s240374)
  Scenario: Double Payment
    Given a customer with name "Susan", last name "Baldwin", and CPR "030757-4421"
    And the customer is registered with the bank with an initial balance of 1000.0 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 4 tokens
    And a merchant with name "Daniel", last name "Oliver", and CPR "131164-3041"
    And the merchant is registered with the bank with an initial balance of 1000.0 kr
    And the merchant is registered with DTU Pay using their bank account
    When the merchant initiates a payment for 10.0 kr and another payment of 40.0 by the customer at the same time
    Then the payment is successful
    And the balance of the customer at the bank is 950.0 kr
    And the balance of the merchant at the bank is 1050.0 kr

  # @author Miklos (s240069)
  Scenario: Merchant attempts to reuse a token
    Given a customer with name "Susan", last name "Baldwin", and CPR "030157-4422"
    And the customer is registered with the bank with an initial balance of 1000.0 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 1 token
    And a merchant with name "Daniel", last name "Oliver", and CPR "131164-3042"
    And the merchant is registered with the bank with an initial balance of 1000.0 kr
    And the merchant is registered with DTU Pay using their bank account
    When the merchant initiates a payment for 10.0 kr by the customer
    Then the payment is successful
    And the balance of the customer at the bank is 990.0 kr
    And the balance of the merchant at the bank is 1010.0 kr
    And the merchant initiates a payment for 10.0 kr by the customer with the same token
    Then the payment is not successful
    Then an error message is given saying "Customer token is already used" of type "TOKEN_USED_TWICE"
    And the balance of the customer at the bank is 990.0 kr
    And the balance of the merchant at the bank is 1010.0 kr

  # @author Miklos (s240069)
  Scenario: Merchant initiates a payment with a made up customer token
    Given a merchant with name "Daniel", last name "Oliver", and CPR "131164-3047"
    And the merchant is registered with the bank with an initial balance of 1000.0 kr
    And the merchant is registered with DTU Pay using their bank account
    When the merchant initiates a payment for 10.0 kr with a made up token
    Then the payment is not successful
    And the balance of the merchant at the bank is 1000.0 kr
    And an error message is given saying "Unknown customer token was used for the payment" of type "TOKEN_NOT_EXISTING"

  # @author Miklos (s240069)
  Scenario: Unknown merchant initiate the payment
    Given a customer with name "Susan", last name "Baldwin", and CPR "030157-4422-512"
    And the customer is registered with the bank with an initial balance of 1000.0 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 1 token
    When an unknown merchant with ID "IDONTEXIST" initiates a payment for 10.0 kr by the customer
    Then the payment is not successful
    And an error message is given saying "Unknown merchant id was used for the payment." of type "UNKNOWN_MERCHANT"
    And the balance of the customer at the bank is 1000.0 kr
