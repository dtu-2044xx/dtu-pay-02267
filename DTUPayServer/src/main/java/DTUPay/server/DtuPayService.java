package DTUPay.server;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import DTUPay.server.exceptions.CustomerNotRegisteredException;
import DTUPay.server.exceptions.InvalidFetchReportException;
import DTUPay.server.exceptions.InvalidNumberOfTokensRequestedException;
import DTUPay.server.exceptions.InvalidRegistrationException;
import DTUPay.server.exceptions.TokenNotExisingException;
import DTUPay.server.exceptions.TokenUsedTwiceException;
import DTUPay.server.exceptions.UnknownException;
import DTUPay.server.exceptions.UnknownIDException;
import DTUPay.server.exceptions.UnknownMerchantException;
import DTUPay.server.exceptions.UserHasEnoughTokensException;
import DTUPay.server.helpers.DtuPayBaseException;
import DTUPay.server.helpers.ErrorType;
import messaging.*;

public class DtuPayService {
    private Map<CorrelationId, CompletableFuture<Object>> correlations = new ConcurrentHashMap<>();
    private MessageQueue queue;
    private static final String CUSTOMER_REG_REQ = "CustomerRegistrationRequested";
    private static final String MERCHANT_REG_REQ = "MerchantRegistrationRequested";
    private static final String CUSTOMER_REG_RES = "CustomerRegistrationCompleted";
    private static final String MERCHANT_REG_RES = "MerchantRegistrationCompleted";
    private static final String DEREGISTER_REQ = "DeregistrationRequested";
    private static final String DEREGISTER_RES = "DeregistrationCompleted";
    private static final String TOKEN_REQ = "TokensRequested";
    private static final String TOKEN_NUM_REQ = "TokenAmountRequested";
    private static final String TOKEN_RES = "TokensCompleted";
    private static final String TOKEN_TO_CUSTOMER_REQ = "TokenToCustomerRequested.Logged";
    private static final String PAYMENT_REQ = "PaymentRequested.Logged";
    private static final String Paymentlogged = "Paymentlogged";
    private static final String EXCEPTION_EVENT = "ExceptionOcurred";
    private static final String GET_USER_BANK_ACCOUNT_REQ = "GetUserBankAccountRequested.Logged";
    private static final String MerchantReportReq = "MerchantReportReq";
    private static final String CustomerReportReq = "CustomerReportReq";
    private static final String ManagerReportReq = "ManagerReportReq";
    private static final String REPORT_FETCHED = "ReportFetched";
    private static final HashMap<ErrorType, Class<? extends Exception>> exceptionMap = new HashMap<>();

    public DtuPayService(MessageQueue queue) {
        this.queue = queue;
        queue.addHandler(CUSTOMER_REG_RES, this::handleRegistrationComplete);
        queue.addHandler(MERCHANT_REG_RES, this::handleRegistrationComplete);
        queue.addHandler(DEREGISTER_RES, this::handleDeregistration);
        queue.addHandler(TOKEN_RES, this::handleTokensReceived);
        queue.addHandler(EXCEPTION_EVENT, this::handleException);
        queue.addHandler(Paymentlogged, this::handlePayment);
        queue.addHandler(REPORT_FETCHED, this::handleReport);
        initExceptionMap();
    }

    private void initExceptionMap() {
        exceptionMap.put(ErrorType.INVALID_REGISTRATION, InvalidRegistrationException.class);
        exceptionMap.put(ErrorType.TOKEN_NOT_EXISTING, TokenNotExisingException.class);
        exceptionMap.put(ErrorType.TOKEN_USED_TWICE, TokenUsedTwiceException.class);
        exceptionMap.put(ErrorType.CUSTOMER_NOT_REGISTERED, CustomerNotRegisteredException.class);
        exceptionMap.put(ErrorType.USER_HAS_ENOUGH_TOKENS, UserHasEnoughTokensException.class);
        exceptionMap.put(ErrorType.INVALID_NUMBER_OF_TOKENS_REQUESTED, InvalidNumberOfTokensRequestedException.class);
        exceptionMap.put(ErrorType.UNKNOWN_MERCHANT, UnknownMerchantException.class);
    }

    public String register(Customer customer) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(CUSTOMER_REG_REQ, new CustomerMsg(correlationId, customer));
        queue.publish(event);

        return (String) correlations.get(correlationId).join();
    }

    public String register(Merchant merchant) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(MERCHANT_REG_REQ, new MerchantMsg(correlationId, merchant));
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
            correlations.get(correlationId).completeExceptionally(mapToDomainException(er));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void pay(BigDecimal amount, UUID customerToken, String merchantId) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());

        Event event = new Event(TOKEN_TO_CUSTOMER_REQ, new StringMsg(correlationId, customerToken.toString()));
        queue.publish(event);

        event = new Event(GET_USER_BANK_ACCOUNT_REQ, new StringMsg(correlationId, merchantId));
        queue.publish(event);

        event = new Event(PAYMENT_REQ, new Object[] { new AmountMessage(correlationId, amount) });
        queue.publish(event);
        correlations.get(correlationId).join();
    }

    public void handlePayment(Event ev) {
        CorrelationId correlationId = ev.getArgument(0, CorrelationId.class);
        correlations.get(correlationId).complete(new Object());
    }

    public ArrayList<UUID> requestTokens(String customerAccountID, int count) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event countevent = new Event(TOKEN_NUM_REQ, new Object[] {new AmountMessage(correlationId,BigDecimal.valueOf(count))});
        queue.publish(countevent);
        Event event = new Event(TOKEN_REQ, new StringMsg(correlationId, customerAccountID));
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

    public void deregister(String id) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(DEREGISTER_REQ, new StringMsg(correlationId, id));

        queue.publish(event);
        correlations.get(correlationId).join();
    }

    public void handleDeregistration(Event ev) {
        CorrelationId correlationId = ev.getArgument(0, CorrelationId.class);
        correlations.get(correlationId).complete("");
    }

    public void handleReport(Event ev) {
        StringListMsg stringListMsg = ev.getArgument(0, StringListMsg.class);
        CorrelationId correlationId = stringListMsg.correlationId();
        correlations.get(correlationId).complete(stringListMsg);
    }

    public ArrayList<String> requestReport(ReportType reportType, UUID userId) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        String userIdString = userId == null ? null : userId.toString();
        StringMsg stringMsg = new StringMsg(correlationId, userIdString);
        String topic = null;
        switch (reportType) {
            case MERCHANT:
                topic = MerchantReportReq;
                break;
            case CUSTOMER:
                topic = CustomerReportReq;
                break;
            case MANAGER:
                topic = ManagerReportReq;
                break;
        }
        Event event = new Event(topic, stringMsg);
        queue.publish(event);
        StringListMsg result = (StringListMsg) correlations.get(correlationId).join();
        return result.strings();
    }

    private DtuPayBaseException mapToDomainException(ExceptionResponse resp) {
        switch (resp.exceptionType()) {
            case UNKNOWN_ID:
                return new UnknownIDException(resp.errorMessage());

            case TOKEN_NOT_EXISTING:
                return new TokenNotExisingException(resp.errorMessage());

            case TOKEN_USED_TWICE:
                return new TokenUsedTwiceException(resp.errorMessage());

            case INVALID_REGISTRATION:
                return new InvalidRegistrationException(resp.errorMessage());

            case INVALID_FETCH_REPORT_EXCEPTION:
                return new InvalidFetchReportException(resp.errorMessage());

            case USER_HAS_ENOUGH_TOKENS:
                return new UserHasEnoughTokensException(resp.errorMessage());

            case INVALID_NUMBER_OF_TOKENS_REQUESTED:
                return new InvalidNumberOfTokensRequestedException(resp.errorMessage());

            case UNKNOWN_MERCHANT:
                return new UnknownMerchantException(resp.errorMessage());

            case CUSTOMER_NOT_REGISTERED:
                return new CustomerNotRegisteredException(resp.errorMessage());

            default:
                // fallback for error types not explicitly handled
                return new UnknownException(resp.errorMessage());
        }
    }
}
