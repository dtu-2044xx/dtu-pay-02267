Feature: User registration

  Scenario: A new customer is registred sucessfully
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then the "CustomerRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string

  Scenario: A new merchant is registred sucessfully
    When a "MerchantRegistrationRequested" event is received with some correlation id
    Then the "MerchantRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string

  Scenario: A customer attempts to register twice
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then the "CustomerRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then a "ExceptionOcurred" event is sent with the same correlation id
    And the error type is "InvalidRegistration" and message is "Bank account already registered at DTU Pay"
  
  Scenario: A merchant attempts to register twice
    When a "MerchantRegistrationRequested" event is received with some correlation id
    Then the "MerchantRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string
    When a "MerchantRegistrationRequested" event is received with some correlation id
    Then a "ExceptionOcurred" event is sent with the same correlation id
    And the error type is "InvalidRegistration" and message is "Bank account already registered at DTU Pay"