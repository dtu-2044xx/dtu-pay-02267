Feature: Payment service

  Scenario: Successful payment
    When a "PaymentRequested.Logged" event is received with some correlation id
    And a "CustomerBankAccountRetrieved" event is received with the same correlation id
    And a "MerchantBankAccountRetrieved" event is received with the same correlation id
    Then a "PaymentCompleted.Logged" event is sent with the same correlation id