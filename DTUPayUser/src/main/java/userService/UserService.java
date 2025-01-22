package userService;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

import messaging.Event;
import messaging.MessageQueue;

public class UserService {

	private ArrayList<User> registeredUsers = new ArrayList<>();
	private static final String CUSTOMER_REG_REQ = "CustomerRegistrationRequested";
	private static final String MERCHANT_REG_REQ = "MerchantRegistrationRequested";
	private static final String CUSTOMER_REG_RES = "CustomerRegistrationCompleted";
	private static final String MERCHANT_REG_RES = "MerchantRegistrationCompleted";
	private static final String UNREGISTER_REQ = "UnregistrationRequested";
	private static final String TOKEN_TO_CUSTOMER_RES = "TokenToCustomerCompleted";
	private static final String UNREGISTER_RES = "UnregistrationCompleted";
	private static final String TOKEN_REQ = "TokensRequested";
	private static final String CUSTOMER_EXIST_TOKEN = "CustomerExistToken";
	private static final String EXCEPTION_EVENT = "ExceptionOcurred";
	private static final String CUSTOMER_BANK_ACCOUNT_RETRIEVED = "CustomerBankAccountRetrieved";
	private static final String ACCOUNT_TO_USER_ID_REQ = "ACCOUNT_TO_USER_ID_REQ";
	private static final String ACCOUNT_TO_USER_ID_RES = "ACCOUNT_TO_USER_ID_RES";
	private static final String GET_USER_BANK_ACCOUNT_REQ = "GetUserBankAccountRequested";
    private static final String MERCHANT_BANK_ACCOUNT_RETRIEVED = "UserBankAccountRetrieved";

	private MessageQueue queue;

	public UserService(MessageQueue queue) {
		this.queue = queue;
		this.queue.addHandler(CUSTOMER_REG_REQ, this::policyRegisterCustomer);
		this.queue.addHandler(MERCHANT_REG_REQ, this::policyRegisterMerchant);
		this.queue.addHandler(UNREGISTER_REQ, this::unregister);
		this.queue.addHandler(TOKEN_REQ, this::checkCustomerId);
		this.queue.addHandler(TOKEN_TO_CUSTOMER_RES, this::retrieveUserBankAccountID);
		this.queue.addHandler(ACCOUNT_TO_USER_ID_REQ, this::accountToCustomerId);
		this.queue.addHandler(GET_USER_BANK_ACCOUNT_REQ, this::retrieveMerchantBankAccountID);
	}

	public void policyRegisterCustomer(Event ev) {
		CustomerMsg customerMsg = ev.getArgument(0, CustomerMsg.class);
        CorrelationId correlationId = customerMsg.correlationId();
		Customer customer = customerMsg.customer();
		boolean bankAccountIsAlreadyRegistred = registeredUsers.stream().filter(u -> (u.getBankAccountID().equals(customer.getBankAccountID()))).toArray().length > 0;
		if (bankAccountIsAlreadyRegistred) {
			Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse("InvalidRegistration", "Bank account already registered at DTU Pay"),correlationId });
			queue.publish(event);
		} else {
			registerUser(customer, correlationId);
		}
    }

	public void retrieveUserBankAccountID(Event ev){
		StringMsg msg = ev.getArgument(0, StringMsg.class);
		CorrelationId correlationId = msg.correlationId();
		String customerId = msg.msg();
		String bankAccountId = registeredUsers.stream().filter(u -> (u.getId().toString().equals(customerId))).findFirst().get().getBankAccountID();
		Event event = new Event(CUSTOMER_BANK_ACCOUNT_RETRIEVED, new Object[]{ new StringMsg(correlationId, bankAccountId)});
		queue.publish(event);
	}

	
	public void registerUser(User user, CorrelationId correlationId) {
		user.setId(UUID.randomUUID());
		registeredUsers.add(user);
		String topic = (user instanceof Customer) ? CUSTOMER_REG_RES : MERCHANT_REG_RES;
		Event event = new Event(topic, new Object[] {new StringMsg(correlationId, user.getId().toString())});
		queue.publish(event);
		
	}

	public void retrieveMerchantBankAccountID(Event ev) {
		StringMsg msg = ev.getArgument(0, StringMsg.class);
		CorrelationId correlationId = msg.correlationId();
		String userId = msg.msg();
	
		User user = registeredUsers.stream()
			.filter(u -> u.getId().toString().equals(userId))
			.findFirst()
			.orElse(null);
	
		if (user == null) {
			Event errorEvt = new Event(
				EXCEPTION_EVENT,
				new Object[] {
					new ExceptionResponse("UnknownMerchant", "Unknown merchant id was used for the payment."),
					correlationId
				}
			);
			queue.publish(errorEvt);
			return;
		}
	
		String bankAccountId = user.getBankAccountID();
		Event responseEvt = new Event(
			MERCHANT_BANK_ACCOUNT_RETRIEVED,
			new Object[]{new StringMsg(correlationId, bankAccountId)}
		);
		queue.publish(responseEvt);
	}

    public void policyRegisterMerchant(Event ev) {
		MerchantMsg  merchantMsg = ev.getArgument(0, MerchantMsg.class);
        CorrelationId correlationId = merchantMsg.correlationId();
		Merchant merchant = merchantMsg.merchant();
		boolean bankAccountIsAlreadyRegistred = registeredUsers.stream().filter(u -> (u.getBankAccountID().equals(merchant.getBankAccountID()))).toArray().length > 0;
		if (bankAccountIsAlreadyRegistred) {
			Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse("InvalidRegistration", "Bank account already registered at DTU Pay"),correlationId });
			queue.publish(event);
		} else {
			registerUser(merchant, correlationId);
		}
    }

	public void unregister(Event ev) {
		StringMsg msg = ev.getArgument(0, StringMsg.class);
		String idString = msg.msg();
		UUID id = UUID.fromString(idString);
		CorrelationId correlationId = msg.correlationId();
		registeredUsers.removeIf(u -> (u.getId().equals(id)));
		Event event = new Event(UNREGISTER_RES, new Object[] {correlationId});
		queue.publish(event);
	}

	public void checkCustomerId(Event ev) {
		StringMsg msg = ev.getArgument(0, StringMsg.class);
		String customerId = msg.msg();
		CorrelationId correlationId = msg.correlationId();
		boolean isCustomerRegistered = registeredUsers.stream()
			.filter(u -> u.getId().toString().equals(customerId))
			.findFirst()
			.isPresent();
		
		if(!isCustomerRegistered) {
			Event event = new Event(EXCEPTION_EVENT, 
				new Object[] {new ExceptionResponse("CustomerNotRegistered", "Customer does not exist"), correlationId });
			queue.publish(event);
			return;
		} 
	
		Event event = new Event(CUSTOMER_EXIST_TOKEN, new Object[] {new StringMsg(correlationId, customerId)});
		queue.publish(event);
	}

	public void accountToCustomerId(Event ev) {
		String customerAccountId = ev.getArgument(0, String.class);
		String merchantAccountId = ev.getArgument(1, String.class);
		CorrelationId correlationId = ev.getArgument(2, CorrelationId.class);

		User retrievedCustomerUser = registeredUsers.stream().filter(user -> user.getBankAccountID().equals(customerAccountId)).collect(Collectors.toList()).getFirst();
		User retrievedMerchantUser = registeredUsers.stream().filter(user -> user.getBankAccountID().equals(merchantAccountId)).collect(Collectors.toList()).getFirst();
		Event event = new Event(ACCOUNT_TO_USER_ID_RES, new Object[]{retrievedCustomerUser.getId(), retrievedMerchantUser.getId(), correlationId});
		queue.publish(event);
	}
}