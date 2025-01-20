package userService;

import java.util.ArrayList;
import java.util.UUID;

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

	private MessageQueue queue;

	public UserService(MessageQueue queue) {
		this.queue = queue;
		this.queue.addHandler(CUSTOMER_REG_REQ, this::policyRegisterCustomer);
		this.queue.addHandler(MERCHANT_REG_REQ, this::policyRegisterMerchant);
		this.queue.addHandler(UNREGISTER_REQ, this::unregister);
		this.queue.addHandler(TOKEN_REQ, this::checkCustomerId);
		this.queue.addHandler(TOKEN_TO_CUSTOMER_RES, this::retrieveBankAccountID);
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

	public void retrieveBankAccountID(Event ev){
		String customerId = ev.getArgument(0, String.class);
		CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		String bankAccountId = registeredUsers.stream().filter(u -> (u.getId().toString().equals(customerId))).findFirst().get().getBankAccountID();
		Event event = new Event(CUSTOMER_BANK_ACCOUNT_RETRIEVED, new Object[]{bankAccountId, correlationId});
		queue.publish(event);
	}

	
	public void registerUser(User user, CorrelationId correlationId) {
		user.setId(UUID.randomUUID());
		registeredUsers.add(user);
		String topic = (user instanceof Customer) ? CUSTOMER_REG_RES : MERCHANT_REG_RES;
		Event event = new Event(topic, new Object[] {user.getId().toString(), correlationId});
		queue.publish(event);
		
	}

    public void policyRegisterMerchant(Event ev) {
		System.out.println("Registeres loser count before mercahtn registation" + registeredUsers.size());
		Merchant merchant = ev.getArgument(0, Merchant.class);
		System.out.println("DEBUG: MERCHANT_REG_REQ RECEIVED" + merchant.getBankAccountID());
        CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		registerUser(merchant, correlationId);
		System.out.println("Registeres loser count after mercahtn registation" + registeredUsers.size());
    }

	public void unregister(Event ev) {
		
		String idString = ev.getArgument(0, String.class);
		UUID id = UUID.fromString(idString);
		CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		registeredUsers.removeIf(u -> (u.getId().equals(id)));
		Event event = new Event(UNREGISTER_RES, new Object[] {correlationId});
		queue.publish(event);
	}

    // public void checkCustomerId(Event ev) {
	// 	
    //     String customerId = ev.getArgument(0, String.class);
    //     CorrelationId correlationId = ev.getArgument(2, CorrelationId.class);
    //     boolean isCustomerRegistered = registeredUsers.stream().filter(u -> (u.getId().toString().equals(customerId))).toArray().length > 0;
        
	// 	boolean customerExists = registeredUsers.stream()
    //     .filter(u -> u.getId().toString().equals(customerId))
    //     .findFirst()
    //     .isPresent();

	// 	if(!isCustomerRegistered) {
    //         Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse("CustomerNotRegistered", "Customer does not exist"), correlationId });
	// 		queue.publish(event);
	// 		return;
    //     } 

    //     Event event = new Event(CUSTOMER_EXIST_TOKEN, new Object[] {correlationId});
	// 	queue.publish(event);
    // }

	public void checkCustomerId(Event ev) {
		
		String customerId = ev.getArgument(0, String.class);

		CorrelationId correlationId = ev.getArgument(2, CorrelationId.class);
		
		boolean isCustomerRegistered = registeredUsers.stream()
			.filter(u -> u.getId().toString().equals(customerId))
			.findFirst()
			.isPresent();
		
		if(!isCustomerRegistered) {
			System.out.println("DEBUG: Requested ID: "+customerId+" . Existing ID is :" +registeredUsers.getFirst().getBankAccountID());
			Event event = new Event(EXCEPTION_EVENT, 
				new Object[] {new ExceptionResponse("CustomerNotRegistered", "Customer does not exist"), correlationId });
			queue.publish(event);
			return;
		} 
	
		// Only send back correlationId - TokenService has the rest stored
		Event event = new Event(CUSTOMER_EXIST_TOKEN, new Object[] {correlationId});
		queue.publish(event);
	}
}
