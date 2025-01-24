Feature: Registration

  # @author Steven (s240374)
  Scenario: Customer signing up using already registered bank account
    Given a customer with name "Susan", last name "Baldwin", and CPR "030157-3221"
    And the customer is registered with the bank with an initial balance of 1000.0 kr
    And the customer is registered with DTU Pay using their bank account
    When the customer registers with DTU Pay again with the same bank account
    Then an error message is given saying "Bank account already registered at DTU Pay" of type "INVALID_REGISTRATION"

  # @author Steven (s240374)
  Scenario: Merchant signing up using already registered bank account
    Given a merchant with name "Daniel", last name "Oliver", and CPR "131164-3231"
    And the merchant is registered with the bank with an initial balance of 1000.0 kr
    And the merchant is registered with DTU Pay using their bank account
    When the merchant registers with DTU Pay again with the same bank account
    Then an error message is given saying "Bank account already registered at DTU Pay" of type "INVALID_REGISTRATION"
