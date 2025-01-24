package DTUPay.client;

import io.cucumber.java.en.*;
import io.cucumber.java.After;

import static org.junit.Assert.*;

import dtu.ws.fastmoney.*;

import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.UUID;

import DTUPay.client.dto.Customer;
import DTUPay.client.dto.Merchant;
import DTUPay.client.dto.User;
import DTUPay.client.exceptions.CustomerNotRegisteredException;
import DTUPay.client.exceptions.InvalidNumberOfTokensRequestedException;
import DTUPay.client.exceptions.InvalidRegistrationException;
import DTUPay.client.exceptions.TokenNotExistingException;
import DTUPay.client.exceptions.TokenUsedTwiceException;
import DTUPay.client.exceptions.UnknownMerchantException;
import DTUPay.client.exceptions.UserHasEnoughTokensException;
import DTUPay.client.helpers.DtuPayBaseException;

public class DTUPaySteps {
    private BankService bank = new BankServiceService().getBankServicePort();
    private DtuPay dtupay = new DtuPay();
    private UUID usedToken;
    private Customer customer = new Customer();
    private Merchant merchant = new Merchant();
    private ArrayList<UUID> tokens = new ArrayList<>();
    private ArrayList<UUID> tmpTokens = new ArrayList<>();
    private ArrayList<String> accounts = new ArrayList<>();
    private ArrayList<String> report;
    private Exception e;
    private dtu.ws.fastmoney.User customerBankUser = new dtu.ws.fastmoney.User();
    private dtu.ws.fastmoney.User merchantBankUser = new dtu.ws.fastmoney.User();

    @Given("a customer with name {string}, last name {string}, and CPR {string}")
    public void aCustomerWithNameLastNameAndCPR(String firstName, String lastName, String cpr) {
        customerBankUser.setFirstName(firstName);
        customerBankUser.setLastName(lastName);
        customerBankUser.setCprNumber(cpr);
    }

    public void retire_cpr_if_it_exists(String cpr) {
        try {
            String id = bank.getAccountByCprNumber(cpr).getId();
            bank.retireAccount(id);
        } catch (BankServiceException_Exception e) {}
    }

    @Given("the customer is registered with the bank with an initial balance of {bigdecimal} kr")
    public void theCustomerIsRegisteredWithTheBankWithAnInitialBalanceOfKr(BigDecimal amount) throws BankServiceException_Exception {
        retire_cpr_if_it_exists(customerBankUser.getCprNumber());
        String customerAccountID = bank.createAccountWithBalance(customerBankUser, amount);
        customer.setBankAccountID(customerAccountID);
        accounts.add(customerAccountID);
    }

    public void register(User user) {
        try {
            String id = null;
            if (user instanceof Customer) id = dtupay.register((Customer) user);
            else if (user instanceof Merchant) id = dtupay.register((Merchant) user);
            user.setId(UUID.fromString(id));
        } catch (Exception e) {
            this.e = e;
        }
    }

    @Given("the customer is registered with DTU Pay using their bank account")
    @When("the customer registers with DTU Pay again with the same bank account")
    public void register_customer() {
        register(customer);
    }

    @Given("a merchant with name {string}, last name {string}, and CPR {string}")
    public void aMerchantWithNameLastNameAndCPR(String firstName, String lastName, String cpr) {
        merchantBankUser.setFirstName(firstName);
        merchantBankUser.setLastName(lastName);
        merchantBankUser.setCprNumber(cpr);
    }

    @Given("the merchant is registered with the bank with an initial balance of {bigdecimal} kr")
    public void theMerchantIsRegisteredWithTheBankWithAnInitialBalanceOfKr(BigDecimal amount) throws BankServiceException_Exception {
        retire_cpr_if_it_exists(merchantBankUser.getCprNumber());
        String merchantAccountID = bank.createAccountWithBalance(merchantBankUser, amount);
        merchant.setBankAccountID(merchantAccountID);
        accounts.add(merchantAccountID);
    }

    @Given("the merchant is registered with DTU Pay using their bank account")
    @When("the merchant registers with DTU Pay again with the same bank account")
    public void register_merchant() {
        register(merchant);
    }

    /**
        @author Miklos (s240069)
    */ 
    @When("the merchant initiates a payment for {bigdecimal} kr by the customer")
    public void theMerchantInitiatesAPaymentForKrByTheCustomer(BigDecimal amount) {
        this.usedToken = tokens.removeFirst();
        make_payment(amount, this.usedToken, merchant.getId().toString());
    }

    public void make_payment(BigDecimal amount, UUID token, String merchantID) {
        try {
            dtupay.pay(amount, token, merchantID);
        } catch (Exception e) {
            this.e = e;
        }
    }

    @Then("the payment is successful")
    public void thePaymentIsSuccessful() {
        assertNull(this.e);
    }

    /**
        @author Miklos (s240069)
    */ 
    @Then("the balance of the customer at the bank is {bigdecimal} kr")
    public void theBalanceOfTheCustomerAtTheBankIsKr(BigDecimal amount) throws BankServiceException_Exception {
        assertEquals(amount, bank.getAccount(customer.getBankAccountID()).getBalance());
    }

    @Then("the balance of the merchant at the bank is {bigdecimal} kr")
    public void theBalanceOfTheMerchantAtTheBankIsKr(BigDecimal amount) throws BankServiceException_Exception {
        assertEquals(amount, bank.getAccount(merchant.getBankAccountID()).getBalance());
    }


    /**
        @author Miklos (s240069)
    */ 
    @Given("the customer has {int} token(s)")
    @When("the customer requests {int} token(s)")
    public void the_customer_has_token(int count) {
        try {
            tokens = dtupay.requestTokens(customer.getId(), count);
            tmpTokens = tokens;
            assertEquals(count, tokens.size());
        } catch (Exception e) {
            this.e = e;
        }
    }

    @Given("a customer with unknown id")
    public void a_customer_with_unkown_id() {
        this.customer.setId(UUID.randomUUID());
    }

    /**
        @author Miklos (s240069)
    */ 
    @Then("an error message is given saying {string} of type {string}")
    public void an_error_message_is_given_saying(String message, String errorType) {
        assertTrue(e.getMessage().endsWith(message));
        switch (errorType) {
            case "TOKEN_NOT_EXISTING" -> 
                assertTrue(e instanceof TokenNotExistingException);
            case "TOKEN_USED_TWICE" -> 
                assertTrue(e instanceof TokenUsedTwiceException);
            case "INVALID_REGISTRATION" -> 
                assertTrue(e instanceof InvalidRegistrationException);
            case "USER_HAS_ENOUGH_TOKENS" -> 
                assertTrue(e instanceof UserHasEnoughTokensException);
            case "INVALID_NUMBER_OF_TOKENS_REQUESTED" -> 
                assertTrue(e instanceof InvalidNumberOfTokensRequestedException);
            case "UNKNOWN_MERCHANT" -> 
                assertTrue(e instanceof UnknownMerchantException);
            case "CUSTOMER_NOT_REGISTERED" -> 
                assertTrue(e instanceof CustomerNotRegisteredException);
        }
        assertTrue(errorType.equals(((DtuPayBaseException) e).errorType().toString()));
    }

    @When("the customer requests a report of payments")
    public void theCustomerRequestsAReportOfPayments() {
        reports("customer");
    }

    public void reports(String role) {
        try {
            if ("customer".equals(role)) this.report = dtupay.getReportCustomer(this.customer);
            else if ("manager".equals(role)) this.report = dtupay.getReportManager();
            else if ("merchant".equals(role)) this.report = dtupay.getReportMerchant(this.merchant);
        } catch (Exception e) {
            this.e = e;
        }
    }

    @When("the merchant requests a report of payments")
    public void the_merchant_requests_a_report_of_payments() {
        reports("merchant");
    }

    @Then("a list containing {int} payment(s) is received")
    public void a_list_containing_payments_is_received(int count) {
        assertEquals(count, report.size());
    }

    @When("the merchant initiates a payment for {bigdecimal} kr and another payment of {bigdecimal} by the customer at the same time")
    public void the_merchant_initiates_a_payment_for_kr_and_another_payment_of_by_the_customer_at_the_same_time(
            BigDecimal amount1, BigDecimal amount2) throws InterruptedException {
        PaymentThread p1 = new PaymentThread(merchant.getId().toString(), tokens.removeFirst(), amount1, dtupay);
        PaymentThread p2 = new PaymentThread(merchant.getId().toString(), tokens.removeFirst(), amount2, dtupay);
        p1.run();
        p2.run();
        p1.join();
        p2.join();
        if (p1.getEx() != null)
            this.e = p1.getEx();
        if (p2.getEx() != null)
            this.e = p2.getEx();
    }

    /**
        @author Miklos (s240069)
    */ 
    @Then("the payment is not successful")
    public void the_payment_is_not_successful() {
        assertNotNull(this.e);
    }

    @When("the merchant initiates a payment for {bigdecimal} kr with a made up token")
    public void the_merchant_initiates_a_payment_for_kr_with_a_made_up_token(BigDecimal amount) {
        make_payment(amount, UUID.randomUUID(), merchant.getId().toString());
    }

    /**
        @author Miklos (s240069)
    */ 
    @Then("the merchant initiates a payment for {bigdecimal} kr by the customer with the same token")
    public void the_merchant_initiates_a_payment_for_kr_by_the_customer_with_the_same_token(BigDecimal amount) {
        make_payment(amount, usedToken, merchant.getId().toString());
    }

    @Then("the existing {int} token(s) remain(s) the same")
    public void the_existing_tokens_remains_the_same(int count) {
        assertArrayEquals(tmpTokens.toArray(), tokens.toArray());
        assertEquals(tokens.size(), count);
    }

    /**
        @author Miklos (s240069)
    */ 
    @When("an unknown merchant with ID {string} initiates a payment for {bigdecimal} kr by the customer")
    public void an_unknown_merchant_with_ID_initiates_a_payment_for_kr_by_the_customer(String merchantId, BigDecimal amount) {
        usedToken = tokens.removeFirst();
        make_payment(amount, usedToken, merchantId);
    }

    @And("the payment amount is {bigdecimal} kr")
    public void thePaymentAmountIsKr(BigDecimal amount) {
        assertTrue(this.report.getFirst().contains(amount.toString()));
    }
    
    @And("the token is the same as the one the customer received")
    public void theTokenIsTheSameAsTheOneTheCustomerReceived() {
        assertTrue(this.report.getFirst().contains(usedToken.toString()));
    }
    
    @And("the merchant ID corresponds to the merchant receiving the payment")
    public void theMerchantIDCorrespondsToTheMerchantReceivingThePayment() {
        assertTrue(this.report.getFirst().contains(merchant.getId().toString()));
    }

    @When("the manager requests a report of payments")
    public void theManagerRequestsAReportOfPayments() {
        reports("manager");
    }
    @Then("a list containing more than {int} payment is received")
    public void aListContainingMoreThanPaymentIsReceived(Integer amount) {
        assertTrue(this.report.size() > amount);
    }

    @After
    public void deregister() throws BankServiceException_Exception {
        if (customer.getId() != null) dtupay.deregister(customer);
        if (merchant.getId() != null) dtupay.deregister(merchant);
        for (String account : accounts) bank.retireAccount(account);
        accounts = new ArrayList<>();
    }
}

class PaymentThread extends Thread {
    private String merchantID;
    private UUID token;
    private BigDecimal amount;
    private DtuPay service;
    private Exception ex;

    public PaymentThread(String MID, UUID T, BigDecimal amount, DtuPay service) {
        this.merchantID = MID;
        this.token = T;
        this.amount = amount;
        this.service = service;
    }

    public void run() {
        try {
            service.pay(amount, token, merchantID);
        } catch (Exception e) {
            e = ex;
        }
    }

    public Exception getEx() {
        return ex;
    }
}