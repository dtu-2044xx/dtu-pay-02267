Feature: Report service

    Scenario: Retrieve a customer's report
        When a "PAYMENT_REQ" event is received with some correlation id
        And a "GET_USER_BANK_ACCOUNT_REQ" event is received with the same correlation id
        And a "TOKEN_TO_CUSTOMER_REQ" event is received with the same correlation id
        And a "Customer_id_from_token" event is received with the same correlation id
        And a "Payment_successful" event is received with the same correlation id
        Then a "Paymentlogged" event is sent with the same correlation id
        When a "CustomerReportReq" event is received with some correlation id
        Then a "ReportFetched" event is sent with the same correlation id
        And the report contains the correct payment details

    Scenario: Retrieve a merchant's report
        When a "PAYMENT_REQ" event is received with some correlation id
        And a "GET_USER_BANK_ACCOUNT_REQ" event is received with the same correlation id
        And a "TOKEN_TO_CUSTOMER_REQ" event is received with the same correlation id
        And a "Customer_id_from_token" event is received with the same correlation id
        And a "Payment_successful" event is received with the same correlation id
        Then a "Paymentlogged" event is sent with the same correlation id
        When a "MerchantReportReq" event is received with some correlation id
        Then a "MerchantReportFetched" event is sent with the same correlation id
        And the report contains the list of all payments made to the merchant
        And the report does not include customer details
        And the report includes payment amounts and tokens used

    Scenario: Retrieve a managers's report
        When a "PAYMENT_REQ" event is received with some correlation id
        And a "GET_USER_BANK_ACCOUNT_REQ" event is received with the same correlation id
        And a "TOKEN_TO_CUSTOMER_REQ" event is received with the same correlation id
        And a "Customer_id_from_token" event is received with the same correlation id
        And a "Payment_successful" event is received with the same correlation id
        Then a "Paymentlogged" event is sent with the same correlation id
        When a "ManagerReportReq" event is received with some correlation id
        Then a "ManagerReportFetched" event is sent with the same correlation id
        And the report contains a summary of all payments
