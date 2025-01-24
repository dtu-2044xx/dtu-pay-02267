Feature: Payment service

  # Gustav (s204490)
  Scenario: Successful payment
    When a "Pay.PaymentRequested.Logged" event is received with some correlation id
    And a "Pay.CustomerBankAccountRetrieved" event is received with the same correlation id
    And a "Pay.MerchantBankAccountRetrieved" event is received with the same correlation id
    Then a "PaymentCompleted.Logged" event is sent with the same correlation id