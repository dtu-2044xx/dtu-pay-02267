package DTUPay.server;

import dtu.ws.fastmoney.BankService;
import dtu.ws.fastmoney.BankServiceException_Exception;
import dtu.ws.fastmoney.BankServiceService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import messaging.*;

public class DtuPayService {

    private BankService bank = new BankServiceService().getBankServicePort();
    private Map<CorrelationId, CompletableFuture<Object>> correlations = new ConcurrentHashMap<>();
    private MessageQueue queue;
    private static final String CUSTOMER_REG_REQ = "CustomerRegistrationRequested";
	private static final String MERCHANT_REG_REQ = "MerchantRegistrationRequested";
	private static final String CUSTOMER_REG_RES = "CustomerRegistrationCompleted";
	private static final String MERCHANT_REG_RES = "MerchantRegistrationCompleted";
	private static final String UNREGISTER_REQ = "UnregistrationRequested";
	private static final String UNREGISTER_RES = "UnregistrationCompleted";
	private static final String TOKEN_REQ = "TokensRequested";
	private static final String TOKEN_RES = "TokensCompleted";
    private static final String PAYMENT_REQ = "PaymentRequested";
	private static final String PAYMENT_RES = "PaymentCompleted";

    public DtuPayService(MessageQueue queue) {
        this.queue = queue;
        queue.addHandler(CUSTOMER_REG_RES, this::handleRegistrationComplete);
        queue.addHandler(MERCHANT_REG_RES, this::handleRegistrationComplete);
        queue.addHandler(UNREGISTER_RES, this::handleUnregistration);
        queue.addHandler(TOKEN_RES, this::handleTokensReceived);
        queue.addHandler(PAYMENT_RES, this::handlePayment);
    }

    public String register(Customer customer) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(CUSTOMER_REG_REQ, new Object[] {customer, correlationId});
        queue.publish(event);
        return (String) correlations.get(correlationId).join();
    }
    
    public String register(Merchant merchant) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(MERCHANT_REG_REQ, new Object[] {merchant, correlationId});
        queue.publish(event);
        return (String) correlations.get(correlationId).join();
    }
    
    public void handleRegistrationComplete(Event ev) {
        String accountId = ev.getArgument(0, String.class);
        CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
        correlations.get(correlationId).complete(accountId);
    }

    public void pay(Integer amount, UUID customerToken, String merchantAccountId) {
        try {
            System.out.println("Customer: " + bank.getAccountByCprNumber("030757-4422"));
        } catch (BankServiceException_Exception e) {
            System.out.println(e);
        }
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        System.out.println("customerToken: " + customerToken);
        Event event = new Event(PAYMENT_REQ, new Object[] {new PaymentReq(amount, customerToken, merchantAccountId), correlationId});
        System.out.println("Sent Payment Req");
        queue.publish(event);
    }

    public void handlePayment(Event ev) {
        CorrelationId correlationId = ev.getArgument(0, CorrelationId.class);
        correlations.get(correlationId).complete(new Object());
        System.out.println("GOT PAYMENT RES");
    }
    
    public ArrayList<UUID> requestTokens(String customerAccountID, int count) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(TOKEN_REQ, new Object[] {customerAccountID, count, correlationId});
        queue.publish(event);
        TokenMsg tokenMsg = (TokenMsg) correlations.get(correlationId).join();
        return tokenMsg.tokens();
    }
    
    public void handleTokensReceived(Event ev) {
        TokenMsg tokenMsg = ev.getArgument(0, TokenMsg.class);
        CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
        correlations.get(correlationId).complete(tokenMsg);
    }

    public void unregister(String id) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(UNREGISTER_REQ, new Object[] {id, correlationId});
        queue.publish(event);
        correlations.get(correlationId).join();
    }

    public void handleUnregistration(Event ev) {
        CorrelationId correlationId = ev.getArgument(0, CorrelationId.class);
        correlations.get(correlationId).complete("");
    } 
}
