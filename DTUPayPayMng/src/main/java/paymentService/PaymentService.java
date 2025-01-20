package paymentService;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import messaging.Event;
import messaging.MessageQueue;

import dtu.ws.fastmoney.BankService;
import dtu.ws.fastmoney.BankServiceException_Exception;
import dtu.ws.fastmoney.BankServiceService;

public class PaymentService {

	private BankService bank =  new BankServiceService().getBankServicePort();
	private Map<CorrelationId, PaymentReq> onGoingPayments = new ConcurrentHashMap<>();
	private static final String PAYMENT_REQ = "PaymentRequested";
	private static final String PAYMENT_RES = "PaymentCompleted";
	private static final String PAYMENTS_TO_LOG_EVENT = "PaymentToLogEvent";

	private static final String CUSTOMER_BANK_ACCOUNT_RETRIEVED = "CustomerBankAccountRetrieved";
	private MessageQueue queue;

	public PaymentService(MessageQueue queue) {
		this.queue = queue;
		this.queue.addHandler(PAYMENT_REQ, this::policyPaymentRequest);
		this.queue.addHandler(CUSTOMER_BANK_ACCOUNT_RETRIEVED, this::policyTokenToCustomerResponse);
		
	}

	public void policyTokenToCustomerResponse(Event ev) {
		String customerAccountId = ev.getArgument(0, String.class);
		CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		PaymentReq paymentReq = new PaymentReq();
		paymentReq.customerAccountID = customerAccountId;
		System.out.println("DEBUG: customer ID FROM REQUEST " + customerAccountId);
		policy(paymentReq, correlationId);
	}
	
	public void policyPaymentRequest(Event ev) {
		String merchantAccountId = ev.getArgument(0, String.class);
		Integer amount = ev.getArgument(1, Integer.class);
		CorrelationId correlationId = ev.getArgument(2, CorrelationId.class);
		PaymentReq paymentReq = new PaymentReq();
		paymentReq.amount = amount;
		paymentReq.merchantAccountID = merchantAccountId;
		policy(paymentReq, correlationId);
		System.out.println("DEBUG: mERCHANT ID FROM REQUEST " + merchantAccountId);
	}
	
	private synchronized void policy(PaymentReq paymentReq, CorrelationId correlationId) {
		if (onGoingPayments.containsKey(correlationId)) {
			PaymentReq onGoingPaymentReq = onGoingPayments.get(correlationId);
			if (paymentReq.amount != null) onGoingPaymentReq.amount = paymentReq.amount;
			if (paymentReq.merchantAccountID != null) onGoingPaymentReq.merchantAccountID = paymentReq.merchantAccountID;
			if (paymentReq.customerAccountID != null) onGoingPaymentReq.customerAccountID = paymentReq.customerAccountID;
			System.out.println("DEBUG: amount " + paymentReq.amount);
			System.out.println("DEBUG: merchantAccountID " + paymentReq.merchantAccountID);
			System.out.println("DEBUG: customerAccountID " + paymentReq.customerAccountID);
			if (onGoingPaymentReq.isReady()) {
				
				onGoingPayments.remove(correlationId);
				transfer(onGoingPaymentReq, correlationId);
			}
		} else {
			onGoingPayments.put(correlationId, paymentReq);
		}
	}

	public void transfer(PaymentReq paymentReq, CorrelationId correlationId) {
		try {
			bank.transferMoneyFromTo(paymentReq.customerAccountID, paymentReq.merchantAccountID, new BigDecimal(paymentReq.amount), "-");
		} catch (BankServiceException_Exception e) {}
		Event event = new Event(PAYMENT_RES, new Object[] {correlationId});
		queue.publish(event);
		event = new Event(PAYMENTS_TO_LOG_EVENT, new Object[] {paymentReq.amount, paymentReq.merchantAccountID, UUID.randomUUID(), paymentReq.customerAccountID});

		queue.publish(event);
	}
}
