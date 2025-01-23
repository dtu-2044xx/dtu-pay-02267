Feature: User registration

  Scenario: A new customer is registred sucessfully
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then the "CustomerRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string

  Scenario: A new merchant is registred sucessfully
    When a "MerchantRegistrationRequested" event is received with some correlation id
    Then the "MerchantRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string

  Scenario: A non-existant customer asks for tokens
      Given a non-existant customer
      When a "TokensRequested" event is received with some correlation id
      Then a "ExceptionOcurred" event is sent with the same correlation id
      And the error type is "CUSTOMER_NOT_REGISTERED" and message is "Customer does not exist"

  Scenario: A non-existant customer asks for tokens
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then the "CustomerRegistrationCompleted" event is sent with the same correlation id
    When a "TokensRequested" event is received with some correlation id
    Then the "CustomerExistToken" event is sent with the same correlation id

  Scenario: A customer's bank account is requested
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then the "CustomerRegistrationCompleted" event is sent with the same correlation id
    When a "TokenToCustomerCompleted.Logged" event is received with some correlation id
    Then the "CustomerBankAccountRetrieved" event is sent with the same correlation id

  Scenario: A merchant's bank account is requested
    When a "MerchantRegistrationRequested" event is received with some correlation id
    Then the "MerchantRegistrationCompleted" event is sent with the same correlation id
    When a "GetMerchantBankAccountRequested.Logged" event is received with some correlation id
    Then the "MerchantBankAccountRetrieved" event is sent with the same correlation id

  Scenario: A unregistered merchant's bank account is requested
    Given a non-existant merchant
    When a "GetMerchantBankAccountRequested.Logged" event is received with some correlation id
    Then a "ExceptionOcurred" event is sent with the same correlation id
    And the error type is "UNKNOWN_MERCHANT" and message is "Unknown merchant id was used for the payment."


  Scenario: A Customer is regigered and then deregisters
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then the "CustomerRegistrationCompleted" event is sent with the same correlation id
    When a "DeregistrationRequested" event is received with some correlation id
    Then the "DeregistrationCompleted" event is sent with the same correlation id
  
  Scenario: A customer attempts to register twice
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then the "CustomerRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then a "ExceptionOcurred" event is sent with the same correlation id
    And the error type is "INVALID_REGISTRATION" and message is "Bank account already registered at DTU Pay"
  
  Scenario: A merchant attempts to register twice
    When a "MerchantRegistrationRequested" event is received with some correlation id
    Then the "MerchantRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string
    When a "MerchantRegistrationRequested" event is received with some correlation id
    Then a "ExceptionOcurred" event is sent with the same correlation id
    And the error type is "INVALID_REGISTRATION" and message is "Bank account already registered at DTU Pay"