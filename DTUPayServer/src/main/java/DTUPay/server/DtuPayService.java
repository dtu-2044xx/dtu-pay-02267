package DTUPay.server;

import java.math.BigDecimal;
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
    private static final String TOKEN_NUM_REQ = "TokenAmountRequested";
    private static final String TOKEN_RES = "TokensCompleted";
    private static final String TOKEN_TO_CUSTOMER_REQ = "TokenToCustomerRequested";
    private static final String TOKEN_TO_CUSTOMER_RES = "TokenToCustomerCompleted";
    private static final String PAYMENT_REQ = "PaymentRequested";
    private static final String PAYMENT_RES = "PaymentCompleted";
    private static final String EXCEPTION_EVENT = "ExceptionOcurred";

    private static final String REPORT_REQ = "REPORT_REQ";
    private static final String REPORT_RES = "REPORT_RES";
    private static final String GET_USER_BANK_ACCOUNT_REQ = "GetUserBankAccountRequested";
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
        queue.addHandler(REPORT_RES, this::handleReport);
        initExceptionMap();
    }

    private void initExceptionMap() {
        exceptionMap.put("InvalidRegistration", InvalidRegistrationException.class);
        exceptionMap.put("TokenNotExising", TokenNotExisingException.class);
        exceptionMap.put("TokenUsedTwice", TokenUsedTwiceException.class);
        exceptionMap.put("CustomerNotRegistered", CustomerNotRegisteredException.class);
        exceptionMap.put("UserHasEnoughTokens", UserHasEnoughTokensException.class);
        exceptionMap.put("InvalidNumberOfTokensRequested", InvalidNumberOfTokensRequestedException.class);
        exceptionMap.put("UnknownMerchant", UnknownMerchantException.class);
    }

    public String register(Customer customer) throws InvalidRegistrationException {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(CUSTOMER_REG_REQ, new Object[] {new CustomerMsg(correlationId, customer)});
        queue.publish(event);

        return (String) correlations.get(correlationId).join();
    }

    public String register(Merchant merchant) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(MERCHANT_REG_REQ, new Object[] {new MerchantMsg(correlationId, merchant)});
        queue.publish(event);

        return (String) correlations.get(correlationId).join();
    }

    public void handleRegistrationComplete(Event ev) {
        StringMsg msg = ev.getArgument(0, StringMsg.class);
        String id = msg.msg();
        CorrelationId correlationId = msg.correlationId();
        correlations.get(correlationId).complete(id);
    }

    public void handleException(Event ev) {
        CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
        ExceptionResponse er = ev.getArgument(0, ExceptionResponse.class);
        try {
            correlations.get(correlationId).completeExceptionally(
                    exceptionMap.get(er.exceptionType()).getConstructor(String.class).newInstance(er.errorMessage()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void pay(BigDecimal amount, UUID customerToken, String merchantId) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());

        Event event = new Event(TOKEN_TO_CUSTOMER_REQ, new Object[] { new StringMsg(correlationId, customerToken.toString())});
        queue.publish(event);

        event = new Event(GET_USER_BANK_ACCOUNT_REQ, new Object[] { new StringMsg(correlationId, merchantId)});
        queue.publish(event);

        event = new Event(PAYMENT_REQ, new Object[] { correlationId, amount, customerToken });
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
        Event countevent = new Event(TOKEN_NUM_REQ, new Object[] {new AmountMessage(correlationId,BigDecimal.valueOf(count)),customerAccountID});
        queue.publish(countevent);
        Event event = new Event(TOKEN_REQ, new Object[] {new StringMsg(correlationId, customerAccountID)});
        queue.publish(event);

        StringListMsg tokenMsg = (StringListMsg) correlations.get(correlationId).join();
        ArrayList<UUID> tokens = new ArrayList<>();
        for (String tokenString : tokenMsg.strings()) tokens.add(UUID.fromString(tokenString));
        return tokens;
    }

    public void handleTokensReceived(Event ev) {
        StringListMsg tokenMsg = ev.getArgument(0, StringListMsg.class);
        CorrelationId correlationId = tokenMsg.correlationId();
        correlations.get(correlationId).complete(tokenMsg);
    }

    public void unregister(String id) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(UNREGISTER_REQ, new Object[] { id, correlationId });

        queue.publish(event);
        correlations.get(correlationId).join();
    }

    public void handleUnregistration(Event ev) {
        CorrelationId correlationId = ev.getArgument(0, CorrelationId.class);
        correlations.get(correlationId).complete("");
    }

    public void handleReport(Event ev) {
        System.out.println("_______");
        System.out.println(ev);
        System.out.println("_________");
        CorrelationId correlationId = ev.getArgument(0, CorrelationId.class);
        correlations.get(correlationId).complete(ev.getArgument(1, PaymentMessage.class));
    }

    public ArrayList<?> requestReport(ReportType reportType, UUID userId) {

        System.out.println(reportType);
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(REPORT_REQ, new Object[] { correlationId, reportType, userId });
        queue.publish(event);
        Object result = correlations.get(correlationId).join();

        System.out.println(result.getClass());
        PaymentMessage<?> message = (PaymentMessage<?>) result;
        System.out.println(message.payments());
        System.out.println(message);

        return message.payments();
    }
}
