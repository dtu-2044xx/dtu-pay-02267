Feature: Token Service

  # @author Mathias (s204480)
  Scenario: Request 5 tokens
    Given the desired amount of tokens to request is 5
    When a "TokenAmountRequested" event is received with some correlation id
    Then a "TokensCompleted" event is sent with the same correlation id
    And the event contains the created tokens

  # @author Miklos (s240069)
  Scenario: Request 0 tokens
    Given the desired amount of tokens to request is 0
    When a "TokenAmountRequested" event is received with some correlation id
    Then an "ExceptionOcurred" event is sent with the same correlation id
    And the error type is "INVALID_NUMBER_OF_TOKENS_REQUESTED" and message is "Invalid number of tokens requested"

  # @author Peter (s204484)
  Scenario: Request 6 tokens
    Given the desired amount of tokens to request is 6
    When a "TokenAmountRequested" event is received with some correlation id
    Then an "ExceptionOcurred" event is sent with the same correlation id
    And the error type is "INVALID_NUMBER_OF_TOKENS_REQUESTED" and message is "Invalid number of tokens requested"

  # @author Mathias (s204480)
  Scenario: Request 1 token while having 2
    Given the desired amount of tokens to request is 2
    And a "TokenAmountRequested" event is received with some correlation id
    And a "TokensCompleted" event is sent with the same correlation id
    And the event contains the created tokens
    When the desired amount of tokens to request is 1
    And the customer requesting tokens is the same as before
    Then a "TokenAmountRequested" event is received with some correlation id
    And an "ExceptionOcurred" event is sent with the same correlation id
    And the error type is "USER_HAS_ENOUGH_TOKENS" and message is "User has enough tokens"

  # @author Peter (s204484)
  Scenario: Getting account ID from valid token
    Given the desired amount of tokens to request is 5
    And a "TokenAmountRequested" event is received with some correlation id
    Then a "TokensCompleted" event is sent with the same correlation id
    And the event contains the created tokens
    When a "TokenToCustomerRequested" event is received with some correlation id
    Then a "TokenToCustomerCompleted.Logged" event is sent with the same correlation id
    And the returned account ID is not null or empty

  # @author Miklos (s240069)
  Scenario: Getting account ID from made up token
    When a "TokenToCustomerRequested" event is received with some correlation id
    Then an "ExceptionOcurred" event is sent with the same correlation id
    And the error type is "TOKEN_NOT_EXISTING" and message is "Unknown customer token was used for the payment"

 # @author Peter (s204484)
 Scenario: Getting account ID from same token
    Given the desired amount of tokens to request is 5
    And a "TokenAmountRequested" event is received with some correlation id
    Then a "TokensCompleted" event is sent with the same correlation id
    And the event contains the created tokens
    When a "TokenToCustomerRequested" event is received with some correlation id
    Then a "TokenToCustomerCompleted.Logged" event is sent with the same correlation id
    And the returned account ID is not null or empty
    When a "TokenToCustomerRequested" event is received with some correlation id
    Then a "ExceptionOcurred" event is sent with the same correlation id
    And the error type is "TOKEN_USED_TWICE" and message is "Customer token is already used"
