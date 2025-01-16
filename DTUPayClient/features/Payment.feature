Feature: Payment

  Scenario: Successful Payment
    Given a customer with name "Susan", last name "Baldwin", and CPR "030757-4422"
    And the customer is registered with the bank with an initial balance of 1000 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 1 token
    And a merchant with name "Daniel", last name "Oliver", and CPR "131764-3047"
    And the merchant is registered with the bank with an initial balance of 1000 kr
    And the merchant is registered with DTU Pay using their bank account
    When the merchant initiates a payment for 10 kr by the customer
    Then the payment is successful
    And the balance of the customer at the bank is 990 kr
    And the balance of the merchant at the bank is 1010 kr

  # Scenario: Merchant initiate payment with unknown customer token
  #   Given a merchant with name "Daniel", last name "Oliver", and CPR "131164-3047-3"
  #   And the merchant is registered with the bank with an initial balance of 1000 kr
  #   And the merchant is registered with DTU Pay using their bank account
  #   When the merchant initiates a payment for 10 kr with a made up token
  #   Then the payment is not successful
  #   And the balance of the merchant at the bank is 1000 kr
  #   And an error message is given saying "Unknown customer token was used for the payment"
