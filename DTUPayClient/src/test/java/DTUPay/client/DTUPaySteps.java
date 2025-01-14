package DTUPay.client;

import io.cucumber.java.en.*;
import io.cucumber.java.After;
import static org.junit.Assert.*;
import dtu.ws.fastmoney.*;
import java.math.BigDecimal;

import java.util.ArrayList;

public class DTUPaySteps {
    private DtuPay dtupay = new DtuPay();
    private boolean successful = false;
    private ArrayList<Payment> listOfPayments = new ArrayList<>();
    private Exception exception;
    private BankService bank = new BankServiceService().getBankServicePort();
    private String customerAccountID;
    private String merchantAccountID;
    private User customerUser = new User();
    private User merchantUser = new User();
    private ArrayList<String> accounts = new ArrayList<>();

    @Given("a customer with name {string}, last name {string}, and CPR {string}")
    public void aCustomerWithNameLastNameAndCPR(String firstName, String lastName, String cpr) {
        customerUser.setFirstName(firstName);
        customerUser.setLastName(lastName);
        customerUser.setCprNumber(cpr);
    }

    @Given("the customer is registered with the bank with an initial balance of {int} kr")
    public void theCustomerIsRegisteredWithTheBankWithAnInitialBalanceOfKr(int amount)
            throws BankServiceException_Exception {
        customerAccountID = bank.createAccountWithBalance(customerUser, new BigDecimal(amount));
        accounts.add(customerAccountID);
    }

    @Given("the customer is registered with DTU Pay using their bank account")
    public void theCustomerIsRegisteredWithDTUPayUsingTheirBankAccount() {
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
        merchantAccountID = bank.createAccountWithBalance(merchantUser, new BigDecimal(amount));
        accounts.add(merchantAccountID);
    }

    @Given("the merchant is registered with DTU Pay using their bank account")
    public void theMerchantIsRegisteredWithDTUPayUsingTheirBankAccount() {
        Merchant merchant = new Merchant(merchantUser, merchantAccountID);
        dtupay.register(merchant);
    }

    @When("the merchant initiates a payment for {int} kr by the customer")
    public void theMerchantInitiatesAPaymentForKrByTheCustomer(Integer amount) throws UnknownIDException {
        successful = dtupay.pay(amount, customerAccountID, merchantAccountID);
    }

    @Then("the payment is successful")
    public void thePaymentIsSuccessful() {
        assertTrue(successful);
    }

    @Then("the balance of the customer at the bank is {int} kr")
    public void theBalanceOfTheCustomerAtTheBankIsKr(int amount) throws BankServiceException_Exception {
        assertEquals(new BigDecimal(amount), bank.getAccount(customerAccountID).getBalance());
    }

    @Then("the balance of the merchant at the bank is {int} kr")
    public void theBalanceOfTheMerchantAtTheBankIsKr(int amount) throws BankServiceException_Exception {
        assertEquals(new BigDecimal(amount), bank.getAccount(merchantAccountID).getBalance());
    }

    @When("the manager asks for a list of payments")
    public void the_manager_asks_for_a_list_of_payments() {
        listOfPayments = dtupay.getListOfPayments();
    }

    @Then("the list contains a payment where customer {string} paid {int} kr to merchant {string}")
    public void the_list_contains_a_payments_where_customer_paid_kr_to_merchant(String customerName, Integer amount,
            String merchantName) {
        assertNotEquals(-1, listOfPayments.indexOf(new Payment(amount, customerName, merchantName)));
    }

    @When("the merchant initiates a payment for {int} kr using customer account id {string}")
    public void the_merchant_initiates_a_payment_for_kr_using_customer_account_id(Integer amount,
            String customerAccountID) {
        try {
            successful = dtupay.pay(amount, customerAccountID, this.merchantAccountID);
        } catch (UnknownIDException e) {
            exception = e;
            successful = false;
        }
    }

    @Then("the payment is not successful")
    public void the_payment_is_not_successful() {
        assertFalse(successful);
    }

    @Then("an error message is returned saying {string}")
    public void an_error_message_is_returned_saying(String errorMessage) {
        assertNotNull(exception);
        assertTrue(exception instanceof UnknownIDException);
        assertEquals(errorMessage, exception.getMessage());
    }

    @When("the customer initiates a payment for {int} kr using merchant account id {string}")
    public void the_customer_initiates_a_payment_for_kr_using_merchant_id(Integer amount, String merchantAccountID) {
        try {
            successful = dtupay.pay(amount, this.customerAccountID, merchantAccountID);
        } catch (UnknownIDException e) {
            exception = e;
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