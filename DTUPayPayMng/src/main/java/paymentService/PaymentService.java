package paymentService;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import messaging.Event;
import messaging.MessageQueue;

import dtu.ws.fastmoney.BankService;
import dtu.ws.fastmoney.BankServiceException_Exception;

public class PaymentService {
	private BankService bank;
	private Map<CorrelationId, PaymentReq> onGoingPayments = new ConcurrentHashMap<>();
	private static final String PAYMENT_REQ = "PaymentRequested.Logged";
	private static final String PAYMENT_RES = "PaymentCompleted.Logged";

	private static final String CUSTOMER_BANK_ACCOUNT_RETRIEVED = "CustomerBankAccountRetrieved";
	private static final String MERCHANT_BANK_ACCOUNT_RETRIEVED = "MerchantBankAccountRetrieved";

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
		CorrelationId correlationId = null;
		if (ev.getType().equals(PAYMENT_REQ))
			correlationId = ev.getArgument(0, AmountMessage.class).correlationId();
		else if (ev.getType().equals(CUSTOMER_BANK_ACCOUNT_RETRIEVED) || ev.getType().equals(MERCHANT_BANK_ACCOUNT_RETRIEVED))
			correlationId = ev.getArgument(0, StringMsg.class).correlationId();
		if (!onGoingPayments.containsKey(correlationId)) onGoingPayments.put(correlationId, new PaymentReq());
		PaymentReq paymentReq = onGoingPayments.get(correlationId);
		if (ev.getType().equals(PAYMENT_REQ))
			paymentReq.amount = ev.getArgument(0, AmountMessage.class).amount();
		else if (ev.getType().equals(CUSTOMER_BANK_ACCOUNT_RETRIEVED))
			paymentReq.customerAccountID = ev.getArgument(0, StringMsg.class).msg();
		else if (ev.getType().equals(MERCHANT_BANK_ACCOUNT_RETRIEVED))
			paymentReq.merchantAccountID = ev.getArgument(0, StringMsg.class).msg();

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
		Event event = new Event(PAYMENT_RES, correlationId);
		queue.publish(event);
	}
}
