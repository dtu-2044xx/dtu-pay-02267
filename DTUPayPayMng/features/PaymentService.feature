Feature: Payment service

  Scenario: Successful payment
    When a "PaymentRequested" event is received with some correlation id
    And a "CustomerBankAccountRetrieved" event is received with the same correlation id
    And a "UserBankAccountRetrieved" event is received with the same correlation id
    Then a "PaymentCompleted" event is sent with the same correlation id