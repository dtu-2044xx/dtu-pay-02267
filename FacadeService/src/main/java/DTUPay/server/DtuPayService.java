package DTUPay.server;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;

import DTUPay.server.dto.AmountMsg;
import DTUPay.server.dto.CorrelationId;
import DTUPay.server.dto.Customer;
import DTUPay.server.dto.CustomerMsg;
import DTUPay.server.dto.ExceptionResponse;
import DTUPay.server.dto.Merchant;
import DTUPay.server.dto.MerchantMsg;
import DTUPay.server.dto.StringListMsg;
import DTUPay.server.dto.StringMsg;
import DTUPay.server.exceptions.CustomerNotRegisteredException;
import DTUPay.server.exceptions.InvalidNumberOfTokensRequestedException;
import DTUPay.server.exceptions.InvalidRegistrationException;
import DTUPay.server.exceptions.TokenNotExisingException;
import DTUPay.server.exceptions.TokenUsedTwiceException;
import DTUPay.server.exceptions.UnknownMerchantException;
import DTUPay.server.exceptions.UserHasEnoughTokensException;
import DTUPay.server.helpers.DtuPayBaseException;
import DTUPay.server.helpers.ReportType;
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
    private static final String PAYMENT_REQ = "Pay.PaymentRequested.Logged";
    private static final String Paymentlogged = "Paymentlogged";
    private static final String EXCEPTION_EVENT = "ExceptionOcurred";
    private static final String GET_MERCHANT_BANK_ACCOUNT_REQ = "GetMerchantBankAccountRequested.Logged";
    private static final String MerchantReportReq = "MerchantReportReq";
    private static final String CustomerReportReq = "CustomerReportReq";
    private static final String ManagerReportReq = "ManagerReportReq";
    private static final String REPORT_FETCHED = "ReportFetched";

    public DtuPayService(MessageQueue queue) {
        this.queue = queue;
        queue.addHandler(CUSTOMER_REG_RES, this::handleRegistrationComplete);
        queue.addHandler(MERCHANT_REG_RES, this::handleRegistrationComplete);
        queue.addHandler(DEREGISTER_RES, this::handleDeregistration);
        queue.addHandler(TOKEN_RES, this::handleTokensReceived);
        queue.addHandler(EXCEPTION_EVENT, this::handleException);
        queue.addHandler(Paymentlogged, this::handlePayment);
        queue.addHandler(REPORT_FETCHED, this::handleReport);
    }

    /**
        @author Steven (s243874)
        */ 
        public String register(Customer customer) {
            CorrelationId correlationId = CorrelationId.randomId();
            correlations.put(correlationId, new CompletableFuture<>());
            Event event = new Event(CUSTOMER_REG_REQ, new CustomerMsg(correlationId, customer));
            queue.publish(event);

        return joinAndUnwrap(correlations.get(correlationId), String.class);
    }

    /**
        @author Steven (s243874)
	*/ 
    public String register(Merchant merchant) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(MERCHANT_REG_REQ, new MerchantMsg(correlationId, merchant));
        queue.publish(event);

        return joinAndUnwrap(correlations.get(correlationId), String.class);
    }

    /**
		@author Miklos (s240069)
	*/ 
    public void handleRegistrationComplete(Event ev) {
        StringMsg msg = ev.getArgument(0, StringMsg.class);
        String id = msg.msg();
        CorrelationId correlationId = msg.correlationId();
        correlations.get(correlationId).complete(id);
    }

    /**
		@author Steven (s243874)
	*/ 
    public void handleException(Event ev) {
        CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
        ExceptionResponse er = ev.getArgument(0, ExceptionResponse.class);
        try {
            correlations.get(correlationId).completeExceptionally(mapToDomainException(er));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
		@author Peter (s204484)
		@author Gustav (s204490)
	*/ 
    public void pay(BigDecimal amount, UUID customerToken, String merchantId) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());

        Event event = new Event(TOKEN_TO_CUSTOMER_REQ, new StringMsg(correlationId, customerToken.toString()));
        queue.publish(event);

        event = new Event(GET_MERCHANT_BANK_ACCOUNT_REQ, new StringMsg(correlationId, merchantId));
        queue.publish(event);

        event = new Event(PAYMENT_REQ, new Object[] { new AmountMsg(correlationId, amount) });
        queue.publish(event);
        joinAndUnwrap(correlations.get(correlationId), Object.class);
    }

    /**
		@author Peter (s204484)
		@author Gustav (s204490)
	*/ 
    public void handlePayment(Event ev) {
        CorrelationId correlationId = ev.getArgument(0, CorrelationId.class);
        correlations.get(correlationId).complete(new Object());
    }

    /**
		@author Mathias (s204480)
	*/ 
    public ArrayList<UUID> requestTokens(String customerAccountID, int count) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event countevent = new Event(TOKEN_NUM_REQ, new Object[] {new AmountMsg(correlationId,BigDecimal.valueOf(count))});
        queue.publish(countevent);
        Event event = new Event(TOKEN_REQ, new StringMsg(correlationId, customerAccountID));
        queue.publish(event);

        StringListMsg tokenMsg = joinAndUnwrap(correlations.get(correlationId), StringListMsg.class);
        ArrayList<UUID> tokens = new ArrayList<>();
        for (String tokenString : tokenMsg.strings()) tokens.add(UUID.fromString(tokenString));
        return tokens;
    }

    /**
		@author Mathias (s204480)
	*/ 
    public void handleTokensReceived(Event ev) {
        StringListMsg tokenMsg = ev.getArgument(0, StringListMsg.class);
        CorrelationId correlationId = tokenMsg.correlationId();
        correlations.get(correlationId).complete(tokenMsg);
    }

     /**
        @author Miklos (s240069)
	*/ 
    public void deregister(String id) {
        CorrelationId correlationId = CorrelationId.randomId();
        correlations.put(correlationId, new CompletableFuture<>());
        Event event = new Event(DEREGISTER_REQ, new StringMsg(correlationId, id));

        queue.publish(event);
        joinAndUnwrap(correlations.get(correlationId), Object.class);
    }

     /**
        @author Miklos (s240069)
	*/ 
    public void handleDeregistration(Event ev) {
        CorrelationId correlationId = ev.getArgument(0, CorrelationId.class);
        correlations.get(correlationId).complete("");
    }

     /**
		@author Jakup (s240364)
	*/ 
    public void handleReport(Event ev) {
        StringListMsg stringListMsg = ev.getArgument(0, StringListMsg.class);
        CorrelationId correlationId = stringListMsg.correlationId();
        correlations.get(correlationId).complete(stringListMsg);
    }

     /**
		@author Jakup (s240364)
	*/ 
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
        StringListMsg result = joinAndUnwrap(correlations.get(correlationId), StringListMsg.class);
        return result.strings();
    }

    /**
		@author Miklos (s240069)
	*/ 
    private DtuPayBaseException mapToDomainException(ExceptionResponse resp) {
        switch (resp.exceptionType()) {
            case TOKEN_NOT_EXISTING:
                return new TokenNotExisingException(resp.errorMessage());
            case TOKEN_USED_TWICE:
                return new TokenUsedTwiceException(resp.errorMessage());
            case INVALID_REGISTRATION:
                return new InvalidRegistrationException(resp.errorMessage());
            case USER_HAS_ENOUGH_TOKENS:
                return new UserHasEnoughTokensException(resp.errorMessage());
            case INVALID_NUMBER_OF_TOKENS_REQUESTED:
                return new InvalidNumberOfTokensRequestedException(resp.errorMessage());
            case UNKNOWN_MERCHANT:
                return new UnknownMerchantException(resp.errorMessage());
            case CUSTOMER_NOT_REGISTERED:
                return new CustomerNotRegisteredException(resp.errorMessage());
            case null:
                throw new RuntimeException("ExceptionResponse does not have an ErrorType");
        }
    }
    
    /**
		@author Miklos (s240069)
        @ref Chatgpt 4.0
	*/ 
    private <T> T joinAndUnwrap(CompletableFuture<Object> future, Class<T> clazz) {
        try {
            Object result = future.join(); 
            return clazz.cast(result);    
        } catch (CompletionException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof DtuPayBaseException base) {
                throw base;
            }
            throw ex;
        }
    }
}
