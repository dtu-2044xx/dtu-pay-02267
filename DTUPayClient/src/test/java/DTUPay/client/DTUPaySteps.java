package DTUPay.client;

import io.cucumber.java.en.*;
import io.cucumber.java.After;

import static org.junit.Assert.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

import dtu.ws.fastmoney.*;
import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.UUID;

public class DTUPaySteps {
    private DtuPay dtupay = new DtuPay();
    private UUID usedToken;
    private BankService bank = new BankServiceService().getBankServicePort();
    private Customer customer = new Customer();
    private Merchant merchant = new Merchant();
    private ArrayList<UUID> tokens = new ArrayList<>();
    private ArrayList<UUID> tmpTokens = new ArrayList<>();
    private ArrayList<String> accounts = new ArrayList<>();
    private ArrayList<PaymentMerchant> paymentsByMerchants = new ArrayList<>();
    private Exception e;

    @Given("a customer with name {string}, last name {string}, and CPR {string}")
    public void aCustomerWithNameLastNameAndCPR(String firstName, String lastName, String cpr) {
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setCprNumber(cpr);
    }

    @Given("the customer is registered with the bank with an initial balance of {int} kr")
    public void theCustomerIsRegisteredWithTheBankWithAnInitialBalanceOfKr(int amount)
            throws BankServiceException_Exception {
        try {
            String id = bank.getAccountByCprNumber(customer.getCprNumber()).getId();
            bank.retireAccount(id);
        } catch (BankServiceException_Exception e) {
            // If this exception was caught, then the account does not already exist, which
            // is what we want.
        }

        String customerAccountID = bank.createAccountWithBalance(customer.getFMUser(), new BigDecimal(amount));
        customer.setBankAccountID(customerAccountID);
        accounts.add(customerAccountID);
    }


    @Given("the customer is registered with DTU Pay using their bank account")
    public void theCustomerIsRegisteredWithDTUPayUsingTheirBankAccount() throws InvalidRegistrationException {
        String idString = dtupay.register(customer);
        UUID id = UUID.fromString(idString);
        customer.setId(id);
    }

    @Given("a merchant with name {string}, last name {string}, and CPR {string}")
    public void aMerchantWithNameLastNameAndCPR(String firstName, String lastName, String cpr) {
        merchant.setFirstName(firstName);
        merchant.setLastName(lastName);
        merchant.setCprNumber(cpr);
    }

    @Given("the merchant is registered with the bank with an initial balance of {int} kr")
    public void theMerchantIsRegisteredWithTheBankWithAnInitialBalanceOfKr(int amount)
            throws BankServiceException_Exception {
        try {
            String id = bank.getAccountByCprNumber(merchant.getCprNumber()).getId();
            bank.retireAccount(id);
        } catch (BankServiceException_Exception e) {
            // If this exception was caught, then the account does not already exist, which
            // is what we want.
        }
        String merchantAccountID = bank.createAccountWithBalance(merchant.getFMUser(), new BigDecimal(amount));
        merchant.setBankAccountID(merchantAccountID);
        accounts.add(merchantAccountID);
    }

    @Given("the merchant is registered with DTU Pay using their bank account")
    public void theMerchantIsRegisteredWithDTUPayUsingTheirBankAccount() throws InvalidRegistrationException {
        String idString = dtupay.register(merchant);
        UUID id = UUID.fromString(idString);
        merchant.setId(id);
    }

    @When("the merchant initiates a payment for {int} kr by the customer")
    public void theMerchantInitiatesAPaymentForKrByTheCustomer(Integer amount) {
        usedToken = tokens.removeFirst();
        try {
            dtupay.pay(amount, usedToken, merchant.getBankAccountID());
        } catch (Exception e) {
            this.e = e;
        }
    }

    @Then("the payment is successful")
    public void thePaymentIsSuccessful() {
        assertNull(this.e);
    }

    @Then("the balance of the customer at the bank is {int} kr")
    public void theBalanceOfTheCustomerAtTheBankIsKr(int amount) throws BankServiceException_Exception {
        assertEquals(new BigDecimal(amount), bank.getAccount(customer.getBankAccountID()).getBalance());
    }

    @Then("the balance of the merchant at the bank is {int} kr")
    public void theBalanceOfTheMerchantAtTheBankIsKr(int amount) throws BankServiceException_Exception {
        assertEquals(new BigDecimal(amount), bank.getAccount(merchant.getBankAccountID()).getBalance());
    }

    @Given("the customer has {int} token(s)")
    public void the_customer_has_token(int count) {
        try {
            tokens = dtupay.requestTokens(customer.getId(), count);
            tmpTokens = tokens;
            assertEquals(count, tokens.size());
        } catch (Exception e) {
            this.e = e;
        }
    }

    @Then("an error message is given saying {string}")
    public void an_error_message_is_given_saying(String s) {
        assert (e.getMessage().endsWith(s));
    }

    @When("the customer registers with DTU Pay again with the same bank account")
    public void the_customer_registers_with_DTU_Pay_again_with_the_same_bank_account() {
        try {
            dtupay.register(customer);
        } catch (Exception ex) {
            this.e = ex;
        }
    }

    @When("the merchant registers with DTU Pay again with the same bank account")
    public void the_merchant_registers_with_DTU_Pay_again_with_the_same_bank_account() {
        try {
            dtupay.register(merchant);
        } catch (Exception ex) {
            this.e = ex;
        }
    }



    @When("the merchant initiates a payment for {int} kr and another payment of {int} by the customer at the same time")
    public void the_merchant_initiates_a_payment_for_kr_and_another_payment_of_by_the_customer_at_the_same_time(int i, int i2) throws InterruptedException {
        PaymentThread p1 = new PaymentThread(merchant.getBankAccountID(), tokens.removeFirst(), i, dtupay);
        PaymentThread p2 = new PaymentThread(merchant.getBankAccountID(), tokens.removeFirst(), i2, dtupay);
        p1.run();
        p2.run();
        p1.join();
        p2.join();
        if (p1.getEx() != null) this.e = p1.getEx();
        if (p2.getEx() != null) this.e = p2.getEx();
    }

    @Then("the payment is not successful")
    public void the_payment_is_not_successful() {
        assertNotNull(this.e);
    }

    @When("the merchant initiates a payment for {int} kr with a made up token")
    public void the_merchant_initiates_a_payment_for_kr_with_a_made_up_token(int amount) {
        try {
            dtupay.pay(amount, UUID.randomUUID(), merchant.getBankAccountID());
        } catch (Exception e) {
            this.e = e;
        }
    }

    @Then("the merchant ineitiates a payment for {int} kr by the customer with the same token")
    public void the_merchant_ineitiates_a_payment_for_kr_by_the_customer_with_the_same_token(int amount) {
        try {
            dtupay.pay(amount, usedToken, merchant.getBankAccountID());
        } catch (Exception e) {
            this.e = e;
        }
    }

    @Then("the existing {int} token\\(s) remains the same")
    public void the_existing_tokens_remains_the_same(int count) {
        assertArrayEquals(tmpTokens.toArray(), tokens.toArray());
        assertEquals(tokens.size(), count);
    }

    @When("the customer request for {int} token")
    public void the_customer_request_for_token(int count) {
        try {
            tokens = dtupay.requestTokens(customer.getId(), count);
        } catch (Exception e) {
            this.e = e;
        }
    }


    @Then("a list containing {int} payment\\(s) is received")
    public void a_list_containing_payments_is_received(int count) {
        System.out.println(paymentsByMerchants.stream().findFirst());
        assertEquals(count, paymentsByMerchants.size());
    }


    @When("the merchant gets the report for themselves")
    public void the_merchant_gets_the_report_for_themselves() {
        try {
            ArrayList<PaymentMerchant> payments = dtupay.getReportMerchant(merchant);
            System.out.println(payments);

        } catch (Exception e) {
            this.e = e;
        }
    }



    @After
    public void unregister() throws BankServiceException_Exception {
        
        if (customer.getId() != null) dtupay.unregister(customer.getId().toString());
        if (merchant.getId() != null) dtupay.unregister(merchant.getId().toString());

        for (String account : accounts) {
            bank.retireAccount(account);
        }
        accounts = new ArrayList<>();
    }


}

class PaymentThread extends Thread{
    private String merchantID;
    private UUID token;
    private int amount;
    private DtuPay service;
    private Exception ex;
    public PaymentThread(String MID, UUID T, int amount, DtuPay service){
        this.merchantID = MID;
        this.token = T;
        this.amount = amount;
        this.service = service;
    }
    public void run(){
        try {
            service.pay(amount,token,merchantID);
        } catch (Exception e) {
            e=ex;
        }
    }
    public Exception getEx() {
        return ex;
    }
}