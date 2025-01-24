/*
 * @author Gustav (s204490)
 * @author Peter (s204484)
 * @author Jakup (s240364)
 */
package paymentService;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import messaging.Event;
import messaging.MessageQueue;
import paymentService.dto.AmountMsg;
import paymentService.dto.CorrelationId;
import paymentService.dto.PaymentReq;
import paymentService.dto.StringMsg;
import dtu.ws.fastmoney.BankService;
import dtu.ws.fastmoney.BankServiceException_Exception;

public class PaymentService {
	private BankService bank;
	private Map<CorrelationId, PaymentReq> onGoingPayments = new ConcurrentHashMap<>();
	private static final String PAYMENT_REQ = "Pay.PaymentRequested.Logged";
	private static final String PAYMENT_RES = "PaymentCompleted.Logged";

	private static final String CUSTOMER_BANK_ACCOUNT_RETRIEVED = "Pay.CustomerBankAccountRetrieved";
	private static final String MERCHANT_BANK_ACCOUNT_RETRIEVED = "Pay.MerchantBankAccountRetrieved";
	private static final String FOR_PAYMENT = "Pay.#";

	private MessageQueue queue;

	public PaymentService(MessageQueue queue, BankService bank) {
		this.bank = bank;
		this.queue = queue;
		this.queue.addHandler(FOR_PAYMENT, this::eventPolicy);
	}

	public void eventPolicy(Event ev) {
		syncedEventHandler(ev);
	}

	private synchronized void syncedEventHandler(Event ev) {
		CorrelationId correlationId = null;
		switch (ev.getType()) {
			case PAYMENT_REQ:
				correlationId = ev.getArgument(0, AmountMsg.class).correlationId();
				break;
			case CUSTOMER_BANK_ACCOUNT_RETRIEVED:
			case MERCHANT_BANK_ACCOUNT_RETRIEVED:
				correlationId = ev.getArgument(0, StringMsg.class).correlationId();
				break;
		}
		if (!onGoingPayments.containsKey(correlationId)) onGoingPayments.put(correlationId, new PaymentReq());
		PaymentReq paymentReq = onGoingPayments.get(correlationId);
		switch (ev.getType()) {
			case PAYMENT_REQ:
				paymentReq.amount = ev.getArgument(0, AmountMsg.class).amount();
				break;
			case CUSTOMER_BANK_ACCOUNT_RETRIEVED:
				paymentReq.customerAccountID = ev.getArgument(0, StringMsg.class).msg();
				break;
			case MERCHANT_BANK_ACCOUNT_RETRIEVED:
				paymentReq.merchantAccountID = ev.getArgument(0, StringMsg.class).msg();
				break;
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
		Event event = new Event(PAYMENT_RES, correlationId);
		queue.publish(event);
	}
}
