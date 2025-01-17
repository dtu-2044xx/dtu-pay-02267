package DTUPay.client;

import io.cucumber.java.en.*;
import io.cucumber.java.After;

import static org.junit.Assert.*;
import dtu.ws.fastmoney.*;
import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.UUID;

public class DTUPaySteps {
    private DtuPay dtupay = new DtuPay();
    private boolean successful = false;
    private UUID usedToken;
    private BankService bank = new BankServiceService().getBankServicePort();
    private String customerAccountID;
    private String merchantAccountID;
    private User customerUser = new User();
    private User merchantUser = new User();
    private ArrayList<UUID> tokens = new ArrayList<>();
    private ArrayList<String> accounts = new ArrayList<>();
    private Exception e;

    @Given("a customer with name {string}, last name {string}, and CPR {string}")
    public void aCustomerWithNameLastNameAndCPR(String firstName, String lastName, String cpr) {
        customerUser.setFirstName(firstName);
        customerUser.setLastName(lastName);
        customerUser.setCprNumber(cpr);
    }

    @Given("the customer is registered with the bank with an initial balance of {int} kr")
    public void theCustomerIsRegisteredWithTheBankWithAnInitialBalanceOfKr(int amount)
            throws BankServiceException_Exception {
        try {
            String id = bank.getAccountByCprNumber(customerUser.getCprNumber()).getId();
            bank.retireAccount(id);
        } catch (BankServiceException_Exception e) {
            // If this exception was caught, then the account does not already exist, which
            // is what we want.
        }
        customerAccountID = bank.createAccountWithBalance(customerUser, new BigDecimal(amount));
        accounts.add(customerAccountID);
    }

    @Given("the customer is registered with DTU Pay using their bank account")
    public void theCustomerIsRegisteredWithDTUPayUsingTheirBankAccount() throws InvalidRegistrationException {
        Customer customer = new Customer(customerUser, customerAccountID);
        dtupay.register(customer);
    }

    @Given("a merchant with name {string}, last name {string}, and CPR {string}")
    public void aMerchantWithNameLastNameAndCPR(String firstName, String lastName, String cpr) {
        merchantUser.setFirstName(firstName);
        merchantUser.setLastName(lastName);
        merchantUser.setCprNumber(cpr);
    }

    @Given("the merchant is registered with the bank with an initial balance of {int} kr")
    public void theMerchantIsRegisteredWithTheBankWithAnInitialBalanceOfKr(int amount)
            throws BankServiceException_Exception {
        try {
            String id = bank.getAccountByCprNumber(merchantUser.getCprNumber()).getId();
            bank.retireAccount(id);
        } catch (BankServiceException_Exception e) {
            // If this exception was caught, then the account does not already exist, which
            // is what we want.
        }
        merchantAccountID = bank.createAccountWithBalance(merchantUser, new BigDecimal(amount));
        accounts.add(merchantAccountID);
    }

    @Given("the merchant is registered with DTU Pay using their bank account")
    public void theMerchantIsRegisteredWithDTUPayUsingTheirBankAccount() {
        Merchant merchant = new Merchant(merchantUser, merchantAccountID);
        dtupay.register(merchant);
    }

    @When("the merchant initiates a payment for {int} kr by the customer")
    public void theMerchantInitiatesAPaymentForKrByTheCustomer(Integer amount)
            throws UnknownIDException, TokenNotExistingException {
        usedToken = tokens.removeFirst();
        try {
            successful = dtupay.pay(amount, usedToken, merchantAccountID);
        } catch (Exception e) {
            this.e = e;
            successful = false;
        }
    }

    @Then("the payment is successful")
    public void thePaymentIsSuccessful() {
        assertTrue(successful);
    }

    @Then("the balance of the customer at the bank is {int} kr")
    public void theBalanceOfTheCustomerAtTheBankIsKr(int amount) throws BankServiceException_Exception {
        System.out.println("getBalance: customer: " + customerAccountID);
        assertEquals(new BigDecimal(amount), bank.getAccount(customerAccountID).getBalance());
    }

    @Then("the balance of the merchant at the bank is {int} kr")
    public void theBalanceOfTheMerchantAtTheBankIsKr(int amount) throws BankServiceException_Exception {
        System.out.println("getBalance: merchant: " + merchantAccountID);
        assertEquals(new BigDecimal(amount), bank.getAccount(merchantAccountID).getBalance());
    }

    @Given("the customer has {int} token")
    public void the_customer_has_token(int count) {
        tokens = dtupay.requestTokens(customerAccountID, count);
        assertEquals(count, tokens.size());
    }

    @Then("an error message is given saying {string}")
    public void an_error_message_is_given_saying(String s) {
        assert (e.getMessage().endsWith(s));
    }

    @When("the customer registers with DTU Pay again with the same bank account")
    public void the_customer_registers_with_DTU_Pay_again_with_the_same_bank_account() {
        try {
            Customer customer = new Customer(customerUser, customerAccountID);
            dtupay.register(customer);
        } catch (Exception ex) {
            this.e = ex;
        }
    }

    @Then("the payment is not successful")
    public void the_payment_is_not_successful() {
        assertFalse(successful);
    }

    @When("the merchant initiates a payment for {int} kr with a made up token")
    public void the_merchant_initiates_a_payment_for_kr_with_a_made_up_token(int amount) {
        try {
            successful = dtupay.pay(amount, UUID.randomUUID(), merchantAccountID);
        } catch (Exception e) {
            successful = false;
            this.e = e;
        }
    }

    @Then("the merchant ineitiates a payment for {int} kr by the customer with the same token")
    public void the_merchant_ineitiates_a_payment_for_kr_by_the_customer_with_the_same_token(int amount) {
        try {
            successful = dtupay.pay(amount, usedToken, merchantAccountID);
        } catch (Exception e) {
            this.e = e;
            successful = false;
        }
    }

    @After
    public void unregister() throws BankServiceException_Exception {
        dtupay.unregister(customerAccountID);
        dtupay.unregister(merchantAccountID);

        for (String account : accounts) {
            bank.retireAccount(account);
        }
        accounts = new ArrayList<>();
    }

}