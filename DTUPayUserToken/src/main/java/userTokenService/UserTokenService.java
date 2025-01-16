package userTokenService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

import messaging.Event;
import messaging.MessageQueue;

import dtu.ws.fastmoney.*;

public class UserTokenService {

	private BankService bank =  new BankServiceService().getBankServicePort();

	private HashMap<String, User> registeredUsers = new HashMap<>();
	private HashMap<UUID, String> tokenMap = new HashMap<>();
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
	private MessageQueue queue;

	public UserTokenService(MessageQueue queue) {
		this.queue = queue;
		this.queue.addHandler(CUSTOMER_REG_REQ, this::registerCustomer);
		this.queue.addHandler(MERCHANT_REG_REQ, this::registerMerchant);
		this.queue.addHandler(UNREGISTER_REQ, this::unregister);
		this.queue.addHandler(TOKEN_REQ, this::requestTokens);
		this.queue.addHandler(TOKEN_TO_CUSTOMER_REQ, this::tokenToCustomer);
	}

	public void registerCustomer(Event ev) {
        CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		Customer customer = ev.getArgument(0, Customer.class);
		User user = new User();
		user.setCprNumber(customer.getCprNumber());
		user.setFirstName(customer.getFirstName());
		user.setLastName(customer.getLastName());
		registeredUsers.put(customer.getAccountID(), user);
        Event event = new Event(CUSTOMER_REG_RES, new Object[] {customer.getAccountID(), correlationId});
		queue.publish(event);
    }

    public void registerMerchant(Event ev) {
		Merchant merchant = ev.getArgument(0, Merchant.class);
        CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		User user = new User();
		user.setCprNumber(merchant.getCprNumber());
		user.setFirstName(merchant.getFirstName());
		user.setLastName(merchant.getLastName());
		registeredUsers.put(merchant.getAccountID(), user);
        Event event = new Event(MERCHANT_REG_RES, new Object[] {merchant.getAccountID(), correlationId});
		queue.publish(event);
    }

	public void unregister(Event ev) {
		String id = ev.getArgument(0, String.class);
		CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		registeredUsers.remove(id);
		Event event = new Event(UNREGISTER_RES, new Object[] {correlationId});
		queue.publish(event);
	}

	public void requestTokens(Event ev) {
		String customerAccountID = ev.getArgument(0, String.class);
		int count = ev.getArgument(1, Integer.class);
		CorrelationId correlationId = ev.getArgument(2, CorrelationId.class);
		ArrayList<UUID> tokens = createTokens(count);
        for (UUID token: tokens) this.tokenMap.put(token, customerAccountID);
		TokenMsg tokenMsg = new TokenMsg(tokens);
		Event event = new Event(TOKEN_RES, new Object[] {tokenMsg, correlationId});
		queue.publish(event);
	}
	
	private ArrayList<UUID> createTokens(int count) {
        ArrayList<UUID> tokens = new ArrayList<>();
        for (int i = 0; i < count; i++) tokens.add(UUID.randomUUID());
        return tokens;
    }

	public void tokenToCustomer(Event ev) {
		try {
			System.out.println("CUST" + bank.getAccountByCprNumber("030757-4422"));
			System.out.println("MERCH" + bank.getAccountByCprNumber("131764-3047"));
		} catch (BankServiceException_Exception e) {
			System.out.println(e);
		}
		CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		UUID customerToken = ev.getArgument(0, UUID.class);
		System.out.println("Token: " + customerToken);
		String customerAccountId = tokenMap.get(customerToken);
		System.out.println("AccountID: " + customerAccountId);
		Event event = new Event(TOKEN_TO_CUSTOMER_RES, new Object[] {customerAccountId, correlationId});
		queue.publish(event);
	}
}
