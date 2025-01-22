# Feature: Reports
#   Scenario: Merchant successfully gets the report
#     Given a customer with name "Susan", last name "Baldwin", and CPR "128170-4422"
#     And the customer is registered with the bank with an initial balance of 1000.0 kr
#     And the customer is registered with DTU Pay using their bank account
#     And the customer has 1 tokens
#     And a merchant with name "Daniel", last name "Oliver", and CPR "129171-3047"
#     And the merchant is registered with the bank with an initial balance of 1000.0 kr
#     And the merchant is registered with DTU Pay using their bank account
#     When the merchant initiates a payment for 10.0 kr by the customer
#     Then the payment is successful
#     When the merchant gets the report for themselves
#     Then a list containing 1 payment(s) is received
#     And the payment amount is 10.0 kr
#     And the token is the same as the one the customer received

#   Scenario: Customer Report with 1 payment
#     Given a customer with name "Susan", last name "Baldwin", and CPR "138172-4422"
#     And the customer is registered with the bank with an initial balance of 1000.0 kr
#     And the customer is registered with DTU Pay using their bank account
#     And the customer has 1 token
#     And a merchant with name "Daniel", last name "Oliver", and CPR "132173-3047"
#     And the merchant is registered with the bank with an initial balance of 1000.0 kr
#     And the merchant is registered with DTU Pay using their bank account
#     And the merchant initiates a payment for 10.0 kr by the customer
#     And the payment is successful
#     When the customer requests a report of payments
#     Then a list containing 1 payment(s) is received
#     And the payment amount is 10.0 kr
#     And the token is the same as the one the customer received
#     And the merchant ID corresponds to the merchant receiving the payment


#  Scenario: Manager Report
#    Given a customer with name "Susan", last name "Baldwin", and CPR "035174-4422"
#    And the customer is registered with the bank with an initial balance of 1000.0 kr
#    And the customer is registered with DTU Pay using their bank account
#    And the customer has 1 token
#    And a merchant with name "Daniel", last name "Oliver", and CPR "134175-3047"
#    And the merchant is registered with the bank with an initial balance of 1000.0 kr
#    And the merchant is registered with DTU Pay using their bank account
#    And the merchant initiates a payment for 10.0 kr by the customer
#    And the payment is successful
#    When the manager requests a report of payments
#    Then a list containing 1 payment(s) is received
#    And the payment amount is 10.0 kr
#    And the token is the same as the one the customer received
#    And the merchant ID corresponds to the merchant receiving the payment
#    And the customer ID corresponds to the customer paying
