package DTUPay.server;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import messaging.*;

public class DtuPayService {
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
    private static final String TOKEN_TO_CUSTOMER_REQ = "TokenToCustomerRequested";
    private static final String TOKEN_TO_CUSTOMER_RES = "TokenToCustomerCompleted";
    private static final String PAYMENT_REQ = "PaymentRequested";
	private static final String PAYMENT_RES = "PaymentCompleted";
    private static final String EXCEPTION_EVENT = "ExceptionOcurred";
    private static final HashMap<String, Class<? extends Exception>> exceptionMap = new HashMap<>();

    public DtuPayService(MessageQueue queue) {
        this.queue = queue;
        queue.addHandler(CUSTOMER_REG_RES, this::handleRegistrationComplete);
        queue.addHandler(MERCHANT_REG_RES, this::handleRegistrationComplete);
        queue.addHandler(UNREGISTER_RES, this::handleUnregistration);
        queue.addHandler(TOKEN_RES, this::handleTokensReceived);
        queue.addHandler(TOKEN_TO_CUSTOMER_RES, this::handleTokenToCustomer);
        queue.addHandler(EXCEPTION_EVENT, this::handleException);
        queue.addHandler(PAYMENT_RES, this::handlePayment);
        initExceptionMap();
    }

    private void initExceptionMap(){
        exceptionMap.put("InvalidRegistration", InvalidRegistrationException.class);
        
    }

    public String register(Customer customer) throws InvalidRegistrationException{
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

    public void handleException(Event ev){
        CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
        ExceptionResponse er = ev.getArgument(0,ExceptionResponse.class);
        try {
            correlations.get(correlationId).completeExceptionally(exceptionMap.get(er.exceptionType()).getConstructor(String.class).newInstance(er.errorMessage()));
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public void pay(Integer amount, UUID customerToken, String merchantAccountId) throws UnknownIDException, TokenNotExisingException, TokenUsedTwiceException {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(TOKEN_TO_CUSTOMER_REQ, new Object[] {customerToken, correlationId});
        queue.publish(event);
        TokenValidationResponse response = (TokenValidationResponse) correlations.get(correlationId).join();
        
        if(response.customerAccountId() == null) {
            throw new TokenNotExisingException("Unknown customer token was used for the payment");
        }
        if(response.isUsedTwice()) {
            throw new TokenUsedTwiceException("Customer token is already used");
        }

        correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        event = new Event(PAYMENT_REQ, new Object[] {new PaymentReq(amount, response.customerAccountId(), merchantAccountId), correlationId});
        queue.publish(event);
        correlations.get(correlationId).join();
    }
    
    public void handleTokenToCustomer(Event ev) {
        String customerAccountId = ev.getArgument(0, String.class);
        CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
        Boolean tokenIsUsedTwice = ev.getArgument(2, Boolean.class);
        correlations.get(correlationId).complete(new TokenValidationResponse(customerAccountId, tokenIsUsedTwice));
    }

    public void handlePayment(Event ev) {
        CorrelationId correlationId = ev.getArgument(0, CorrelationId.class);
        correlations.get(correlationId).complete(new Object());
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
