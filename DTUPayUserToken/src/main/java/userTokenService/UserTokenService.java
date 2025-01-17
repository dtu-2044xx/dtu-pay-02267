package userTokenService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

import messaging.Event;
import messaging.MessageQueue;

public class UserTokenService {

	private ArrayList<User> registeredUsers = new ArrayList<>();
	private HashMap<UUID, String> tokenMap = new HashMap<>();
	private HashMap<UUID, String> usedTokenMap = new HashMap<>();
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
	private static final String EXCEPTION_EVENT = "ExceptionOcurred";

	private MessageQueue queue;

	public UserTokenService(MessageQueue queue) {
		this.queue = queue;
		this.queue.addHandler(CUSTOMER_REG_REQ, this::policyRegisterCustomer);
		this.queue.addHandler(MERCHANT_REG_REQ, this::policyRegisterMerchant);
		this.queue.addHandler(UNREGISTER_REQ, this::unregister);
		this.queue.addHandler(TOKEN_REQ, this::requestTokens);
		this.queue.addHandler(TOKEN_TO_CUSTOMER_REQ, this::tokenToCustomer);
	}

	public void policyRegisterCustomer(Event ev) {
        CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		Customer customer = ev.getArgument(0, Customer.class);
		boolean bankAccountIsAlreadyRegistred = registeredUsers.stream().filter(u -> (u.getBankAccountID().equals(customer.getBankAccountID()))).toArray().length > 0;
		if (bankAccountIsAlreadyRegistred) {
			Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse("InvalidRegistration", "Bank account already registered at DTU Pay"),correlationId });
			queue.publish(event);
		} else {
			registerUser(customer, correlationId);
		}
    }
	
	public void registerUser(User user, CorrelationId correlationId) {
		user.setId(UUID.randomUUID());
		registeredUsers.add(user);
		String topic = (user instanceof Customer) ? CUSTOMER_REG_RES : MERCHANT_REG_RES;
		Event event = new Event(topic, new Object[] {user.getId().toString(), correlationId});
		queue.publish(event);
	}

    public void policyRegisterMerchant(Event ev) {
		Merchant merchant = ev.getArgument(0, Merchant.class);
        CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		registerUser(merchant, correlationId);
    }

	public void unregister(Event ev) {
		String idString = ev.getArgument(0, String.class);
		UUID id = UUID.fromString(idString);
		CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		registeredUsers.removeIf(u -> (u.getId().equals(id)));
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
		UUID customerToken = ev.getArgument(0, UUID.class);
		CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		String usedToken = usedTokenMap.get(customerToken);
		
		if(usedToken != null) {
			Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse("TokenUsedTwice", "Customer token is already used"),correlationId });
			queue.publish(event);
			return;
		}
		
		String customerAccountId = tokenMap.get(customerToken);
		if(customerAccountId == null) {
			Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse("TokenNotExising", "Unknown customer token was used for the payment"),correlationId });
			queue.publish(event);
			return;
		}

		usedTokenMap.put(customerToken, customerAccountId);
		Event event = new Event(TOKEN_TO_CUSTOMER_RES, new Object[] {customerAccountId, correlationId});
		queue.publish(event);
	}
}
