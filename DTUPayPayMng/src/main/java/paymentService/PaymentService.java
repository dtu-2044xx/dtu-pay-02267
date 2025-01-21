package paymentService;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import messaging.Event;
import messaging.MessageQueue;

import dtu.ws.fastmoney.BankService;
import dtu.ws.fastmoney.BankServiceException_Exception;

public class PaymentService {
	private BankService bank;
	private Map<CorrelationId, PaymentReq> onGoingPayments = new ConcurrentHashMap<>();
	private static final String PAYMENT_REQ = "PaymentRequested";
	private static final String PAYMENT_RES = "PaymentCompleted";
	private static final String PAYMENTS_TO_LOG_EVENT = "PaymentToLogEvent";
	private static final String ACCOUNT_TO_USER_ID_REQ = "ACCOUNT_TO_USER_ID_REQ";
	private static final String GET_USER_BANK_ACCOUNT_REQ = "GetUserBankAccountRequested";

	private static final String CUSTOMER_BANK_ACCOUNT_RETRIEVED = "CustomerBankAccountRetrieved";
	private static final String MERCHANT_BANK_ACCOUNT_RETRIEVED = "UserBankAccountRetrieved";

	private MessageQueue queue;

	public PaymentService(MessageQueue queue, BankService bank) {
		this.bank = bank;
		this.queue = queue;
		this.queue.addHandler(PAYMENT_REQ, this::eventPolicy);
		this.queue.addHandler(CUSTOMER_BANK_ACCOUNT_RETRIEVED, this::eventPolicy);
		this.queue.addHandler(MERCHANT_BANK_ACCOUNT_RETRIEVED, this::eventPolicy);
	}

	public void eventPolicy(Event ev) {
		syncedEventHandler(ev);
	}

	private synchronized void syncedEventHandler(Event ev) {
		CorrelationId correlationId = ev.getArgument(0, CorrelationId.class);
		PaymentReq paymentReq = onGoingPayments.putIfAbsent(correlationId, new PaymentReq());
		if (paymentReq == null) {
			paymentReq = onGoingPayments.get(correlationId);
		}
	
		switch (ev.getType()) {
			case PAYMENT_REQ:
				paymentReq.merchantAccountID = ev.getArgument(1, String.class);
				paymentReq.amount = ev.getArgument(2, BigDecimal.class);
				paymentReq.token = ev.getArgument(3, UUID.class);
	
				Event reqEvt = new Event(
					GET_USER_BANK_ACCOUNT_REQ, 
					new Object[]{ correlationId, paymentReq.merchantUserId }
				);
				queue.publish(reqEvt);
				break;
	
			case CUSTOMER_BANK_ACCOUNT_RETRIEVED:
				paymentReq.customerAccountID = ev.getArgument(1, String.class);
				break;
	
			case MERCHANT_BANK_ACCOUNT_RETRIEVED: {
				String bankAcc = ev.getArgument(1, String.class);
				String userId = ev.getArgument(2, String.class);
	
				if (paymentReq.merchantUserId.equals(userId)) {
					paymentReq.merchantAccountID = bankAcc;
				}
				break;
			}
		}
	
		if (paymentReq.isReady()) {
			onGoingPayments.remove(correlationId);
			transfer(paymentReq, correlationId);
		}
	}

	public void transfer(PaymentReq paymentReq, CorrelationId correlationId) {
		try {
			bank.transferMoneyFromTo(paymentReq.customerAccountID, paymentReq.merchantAccountID,
					paymentReq.amount, "-");
		} catch (BankServiceException_Exception e) {
		}
		Event event = new Event(PAYMENT_RES, new Object[] { correlationId });
		queue.publish(event);
		correlationId = CorrelationId.randomId();
		event = new Event(PAYMENTS_TO_LOG_EVENT, new Object[] { paymentReq.amount, paymentReq.token, correlationId });
		queue.publish(event);
		event = new Event(ACCOUNT_TO_USER_ID_REQ,
				new Object[] { paymentReq.customerAccountID, paymentReq.merchantAccountID, correlationId });
		queue.publish(event);
	}
}
