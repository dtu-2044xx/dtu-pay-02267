Feature: Report service

    # @author Jakup (s240364)
    Scenario: Retrieve a customer's report
        When a "Pay.PaymentRequested.Logged" event is received with some correlation id
        And a "GetMerchantBankAccountRequested.Logged" event is received with the same correlation id
        And a "TokenToCustomerRequested.Logged" event is received with the same correlation id
        And a "TokenToCustomerCompleted.Logged" event is received with the same correlation id
        And a "PaymentCompleted.Logged" event is received with the same correlation id
        Then a "Paymentlogged" event is sent with the same correlation id
        When a "CustomerReportReq" event is received with some correlation id
        Then a "ReportFetched" event is sent with the same correlation id
        And the report contains the correct payment details

    # @author Steven (s243874)
    Scenario: Retrieve a merchant's report
        When a "Pay.PaymentRequested.Logged" event is received with some correlation id
        And a "GetMerchantBankAccountRequested.Logged" event is received with the same correlation id
        And a "TokenToCustomerRequested.Logged" event is received with the same correlation id
        And a "TokenToCustomerCompleted.Logged" event is received with the same correlation id
        And a "PaymentCompleted.Logged" event is received with the same correlation id
        Then a "Paymentlogged" event is sent with the same correlation id
        When a "MerchantReportReq" event is received with some correlation id
        Then a "ReportFetched" event is sent with the same correlation id
        And the report contains the list of all payments made to the merchant
        And the report does not include customer details
        And the report includes payment amounts and tokens used

    # @author Gustav (s204490)
    Scenario: Retrieve a managers's report
        When a "Pay.PaymentRequested.Logged" event is received with some correlation id
        And a "GetMerchantBankAccountRequested.Logged" event is received with the same correlation id
        And a "TokenToCustomerRequested.Logged" event is received with the same correlation id
        And a "TokenToCustomerCompleted.Logged" event is received with the same correlation id
        And a "PaymentCompleted.Logged" event is received with the same correlation id
        Then a "Paymentlogged" event is sent with the same correlation id
        When a "ManagerReportReq" event is received with some correlation id
        Then a "ReportFetched" event is sent with the same correlation id
        And the report contains a summary of all payments
