Feature: User registration

  Scenario: A new customer is registred sucessfully
    When a "CustomerRegistrationRequested" event is received with some correlation id
    Then the "CustomerRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string

  Scenario: A new merchant is registred sucessfully
    When a "MerchantRegistrationRequested" event is received with some correlation id
    Then the "MerchantRegistrationCompleted" event is sent with the same correlation id
    And the sent id is neither null or an empty string