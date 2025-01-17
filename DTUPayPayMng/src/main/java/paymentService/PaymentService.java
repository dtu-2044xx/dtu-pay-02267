package paymentService;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import messaging.Event;
import messaging.MessageQueue;

import dtu.ws.fastmoney.BankService;
import dtu.ws.fastmoney.BankServiceException_Exception;
import dtu.ws.fastmoney.BankServiceService;

public class PaymentService {

	private BankService bank =  new BankServiceService().getBankServicePort();

	private static final String PAYMENT_REQ = "PaymentRequested";
	private static final String PAYMENT_RES = "PaymentCompleted";
	private MessageQueue queue;

	public PaymentService(MessageQueue queue) {
		this.queue = queue;
		this.queue.addHandler(PAYMENT_REQ, this::handlePayment);
	}

	public void handlePayment(Event ev) {
		PaymentReq paymentReq = ev.getArgument(0, PaymentReq.class);
		CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		try {
			bank.transferMoneyFromTo(paymentReq.customerAccountID(), paymentReq.merchantAccountID(), new BigDecimal(paymentReq.amount()), "-");
		} catch (BankServiceException_Exception e) {}
		Event event = new Event(PAYMENT_RES, new Object[] {correlationId});
		queue.publish(event);
	}
}
