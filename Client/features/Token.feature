Feature: Token
  
	# @author Mathias (s204480)
  Scenario: Customer requests tokens when they have more than 1 token
    Given a customer with name "Susan", last name "Baldwin", and CPR "030140-4422"
    And the customer is registered with the bank with an initial balance of 1000.0 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 2 tokens
    When the customer requests 1 token
    Then an error message is given saying "User has enough tokens" of type "USER_HAS_ENOUGH_TOKENS"
    And the existing 2 tokens remain the same

  # @author Peter (s204484)
  Scenario: Customer requests 6 tokens when they have 1
    Given a customer with name "Susan", last name "Baldwin", and CPR "0301541-4422"
    And the customer is registered with the bank with an initial balance of 1000.0 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 1 token
    When the customer requests 6 tokens
    Then an error message is given saying "Invalid number of tokens requested" of type "INVALID_NUMBER_OF_TOKENS_REQUESTED"
    And the existing 1 token remains the same

  # @author Peter (s204484)
  Scenario: Customer requests 0 tokens when they have 1
    Given a customer with name "Susan", last name "Baldwin", and CPR "0301542-4422"
    And the customer is registered with the bank with an initial balance of 1000.0 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 1 token
    When the customer requests 0 tokens
    Then an error message is given saying "Invalid number of tokens requested" of type "INVALID_NUMBER_OF_TOKENS_REQUESTED"
    And the existing 1 token remains the same

  # @author Peter (s204484)
  Scenario: Customer requests -1 tokens when they have 1
    Given a customer with name "Susan", last name "Baldwin", and CPR "030143-4422"
    And the customer is registered with the bank with an initial balance of 1000.0 kr
    And the customer is registered with DTU Pay using their bank account
    And the customer has 1 token
    When the customer requests -1 token
    Then an error message is given saying "Invalid number of tokens requested" of type "INVALID_NUMBER_OF_TOKENS_REQUESTED"
    And the existing 1 token remains the same

	# @author Mathias (s204480)
  Scenario: A non-existent customer requests tokens
    Given a customer with unknown id
    When the customer requests 1 token
    Then an error message is given saying "Customer does not exist" of type "CUSTOMER_NOT_REGISTERED"
