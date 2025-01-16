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

	private Map<CorrelationId, CompletableFuture<Object>> correlations = new ConcurrentHashMap<>();
	private static final String PAYMENT_REQ = "PaymentRequested";
	private static final String PAYMENT_RES = "PaymentCompleted";
	private static final String TOKEN_TO_CUSTOMER_REQ = "TokenToCustomerRequested";
	private static final String TOKEN_TO_CUSTOMER_RES = "TokenToCustomerCompleted";
	private MessageQueue queue;

	public PaymentService(MessageQueue queue) {
		this.queue = queue;
		this.queue.addHandler(PAYMENT_REQ, this::handlePayment);
		this.queue.addHandler(TOKEN_TO_CUSTOMER_RES, this::handleTokenToCustomer);
	}

	public void handlePayment(Event ev) {
		PaymentReq paymentReq = ev.getArgument(0, PaymentReq.class);
		CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		correlations.put(correlationId, new CompletableFuture<>());
		Event event = new Event(TOKEN_TO_CUSTOMER_REQ, new Object[] {paymentReq.customerToken(), correlationId});
		System.out.println(paymentReq);
		queue.publish(event);
		String customerAccountID = (String) correlations.get(correlationId).join();
		System.out.println("Continuing to bank" + customerAccountID);
		try {
			System.out.println(bank.getAccountByCprNumber("030757-4422"));
			System.out.println(bank.getAccountByCprNumber("131764-3047"));
			bank.transferMoneyFromTo(customerAccountID, paymentReq.merchantAccountID(), new BigDecimal(paymentReq.amount()), "-");
		} catch (BankServiceException_Exception e) {
			System.out.println(e);
		}
		event = new Event(PAYMENT_RES, new Object[] {correlationId});
		queue.publish(event);
		System.out.println("Sent Payment Res");
	}

	public void handleTokenToCustomer(Event ev) {
		System.out.println("Got Token Res");
        String customerAccountId = ev.getArgument(0, String.class);
        CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
        correlations.get(correlationId).complete(customerAccountId);
    }
}
