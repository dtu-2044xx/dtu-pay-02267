Feature: User registration

 # @author Steven (s243874)
  Scenario: A new customer is registered sucessfully
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then a "CustomerRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string

 # @author Mathias (s204480)
  Scenario: A new merchant is registered sucessfully
    When a "MerchantRegistrationRequested" event is received with some correlation id
    Then a "MerchantRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string

 # @author Miklos (s240069)
  Scenario: A non-existent customer asks for tokens
      Given a non-existant customer
      When a "TokensRequested" event is received with some correlation id
      Then a "ExceptionOcurred" event is sent with the same correlation id
      And the error type is "CUSTOMER_NOT_REGISTERED" and message is "Customer does not exist"

 # @author Mathias (s204480)
  Scenario: An existent customer asks for tokens
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then a "CustomerRegistrationCompleted" event is sent with the same correlation id
    When a "TokensRequested" event is received with some correlation id
    Then a "CustomerExistToken" event is sent with the same correlation id

 # @author Miklos (s240069)
  Scenario: A customer's bank account is requested
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then a "CustomerRegistrationCompleted" event is sent with the same correlation id
    When a "TokenToCustomerCompleted.Logged" event is received with some correlation id
    Then a "Pay.CustomerBankAccountRetrieved" event is sent with the same correlation id

 # @author Steven (s243874)
  Scenario: A merchant's bank account is requested
    When a "MerchantRegistrationRequested" event is received with some correlation id
    Then a "MerchantRegistrationCompleted" event is sent with the same correlation id
    When a "GetMerchantBankAccountRequested.Logged" event is received with some correlation id
    Then a "Pay.MerchantBankAccountRetrieved" event is sent with the same correlation id

 # @author Miklos (s240069)
  Scenario: A unregistered merchant's bank account is requested
    Given a non-existant merchant
    When a "GetMerchantBankAccountRequested.Logged" event is received with some correlation id
    Then a "ExceptionOcurred" event is sent with the same correlation id
    And the error type is "UNKNOWN_MERCHANT" and message is "Unknown merchant id was used for the payment."

 # @author Steven (s243874)
  Scenario: An existent customer deregisters
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then a "CustomerRegistrationCompleted" event is sent with the same correlation id
    When a "DeregistrationRequested" event is received with some correlation id
    Then a "DeregistrationCompleted" event is sent with the same correlation id

 # @author Mathias (s204480)
  Scenario: A customer attempts to register twice
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then a "CustomerRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then a "ExceptionOcurred" event is sent with the same correlation id
    And the error type is "INVALID_REGISTRATION" and message is "Bank account already registered at DTU Pay"
  
  # author Mathias (s204480)
  Scenario: A merchant attempts to register twice
    When a "MerchantRegistrationRequested" event is received with some correlation id
    Then a "MerchantRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string
    When a "MerchantRegistrationRequested" event is received with some correlation id
    Then a "ExceptionOcurred" event is sent with the same correlation id
    And the error type is "INVALID_REGISTRATION" and message is "Bank account already registered at DTU Pay"
