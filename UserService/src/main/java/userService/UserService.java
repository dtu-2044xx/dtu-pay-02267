package userService;

import java.util.ArrayList;
import java.util.UUID;

import messaging.Event;
import messaging.MessageQueue;
import userService.dto.CorrelationId;
import userService.dto.CustomerMsg;
import userService.dto.ExceptionResponse;
import userService.dto.MerchantMsg;
import userService.dto.StringMsg;
import userService.entities.Customer;
import userService.entities.Merchant;
import userService.entities.User;
import userService.helpers.ErrorType;

public class UserService {

	private ArrayList<User> registeredUsers = new ArrayList<>();
	private static final String CUSTOMER_REG_REQ = "CustomerRegistrationRequested";
	private static final String MERCHANT_REG_REQ = "MerchantRegistrationRequested";
	private static final String CUSTOMER_REG_RES = "CustomerRegistrationCompleted";
	private static final String MERCHANT_REG_RES = "MerchantRegistrationCompleted";
	private static final String DEREGISTER_REQ = "DeregistrationRequested";
	private static final String TOKEN_TO_CUSTOMER_RES = "TokenToCustomerCompleted.#";
	private static final String DEREGISTER_RES = "DeregistrationCompleted";
	private static final String TOKEN_REQ = "TokensRequested";
	private static final String CUSTOMER_EXIST_TOKEN = "CustomerExistToken";
	private static final String EXCEPTION_EVENT = "ExceptionOcurred";
	private static final String CUSTOMER_BANK_ACCOUNT_RETRIEVED = "Pay.CustomerBankAccountRetrieved";
	private static final String GET_MERCHANT_BANK_ACCOUNT_REQ = "GetMerchantBankAccountRequested.#";
    private static final String MERCHANT_BANK_ACCOUNT_RETRIEVED = "Pay.MerchantBankAccountRetrieved";

	private MessageQueue queue;

	/**
		@author Miklos (s240069)
	*/ 
	public UserService(MessageQueue queue) {
		this.queue = queue;
		this.queue.addHandler(CUSTOMER_REG_REQ, this::policyRegisterCustomer);
		this.queue.addHandler(MERCHANT_REG_REQ, this::policyRegisterMerchant);
		this.queue.addHandler(DEREGISTER_REQ, this::deregister);
		this.queue.addHandler(TOKEN_REQ, this::checkCustomerId);
		this.queue.addHandler(TOKEN_TO_CUSTOMER_RES, this::retrieveCustomerBankAccountID);
		this.queue.addHandler(GET_MERCHANT_BANK_ACCOUNT_REQ, this::retrieveMerchantBankAccountID);
	}

	public void policyRegisterCustomer(Event ev) {
		CustomerMsg customerMsg = ev.getArgument(0, CustomerMsg.class);
        CorrelationId correlationId = customerMsg.correlationId();
		Customer customer = customerMsg.customer();
		boolean bankAccountIsAlreadyRegistred = registeredUsers.stream().filter(u -> (u.getBankAccountID().equals(customer.getBankAccountID()))).toArray().length > 0;
		if (bankAccountIsAlreadyRegistred) {
			Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse(ErrorType.INVALID_REGISTRATION, "Bank account already registered at DTU Pay"), correlationId });
			queue.publish(event);
		} else {
			registerUser(customer, correlationId);
		}
    }

	public void retrieveCustomerBankAccountID(Event ev){
		StringMsg msg = ev.getArgument(0, StringMsg.class);
		CorrelationId correlationId = msg.correlationId();
		String customerId = msg.msg();
		String bankAccountId = registeredUsers.stream().filter(u -> (u.getId().toString().equals(customerId))).findFirst().get().getBankAccountID();
		Event event = new Event(CUSTOMER_BANK_ACCOUNT_RETRIEVED, new StringMsg(correlationId, bankAccountId));
		queue.publish(event);
	}

	public void registerUser(User user, CorrelationId correlationId) {
		user.setId(UUID.randomUUID());
		registeredUsers.add(user);
		String topic = (user instanceof Customer) ? CUSTOMER_REG_RES : MERCHANT_REG_RES;
		Event event = new Event(topic, new StringMsg(correlationId, user.getId().toString()));
		queue.publish(event);
		
	}

	/**
		@author Miklos (s240069)
	*/ 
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
					new ExceptionResponse(ErrorType.UNKNOWN_MERCHANT, "Unknown merchant id was used for the payment."),
					correlationId
				}
			);
			queue.publish(errorEvt);
			return;
		}
	
		String bankAccountId = user.getBankAccountID();
		Event responseEvt = new Event(
			MERCHANT_BANK_ACCOUNT_RETRIEVED, new StringMsg(correlationId, bankAccountId));
		queue.publish(responseEvt);
	}

    public void policyRegisterMerchant(Event ev) {
		MerchantMsg  merchantMsg = ev.getArgument(0, MerchantMsg.class);
        CorrelationId correlationId = merchantMsg.correlationId();
		Merchant merchant = merchantMsg.merchant();
		boolean bankAccountIsAlreadyRegistred = registeredUsers.stream().filter(u -> (u.getBankAccountID().equals(merchant.getBankAccountID()))).toArray().length > 0;
		if (bankAccountIsAlreadyRegistred) {
			Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse(ErrorType.INVALID_REGISTRATION, "Bank account already registered at DTU Pay"), correlationId});
			queue.publish(event);
		} else {
			registerUser(merchant, correlationId);
		}
    }

	public void deregister(Event ev) {
		StringMsg msg = ev.getArgument(0, StringMsg.class);
		String idString = msg.msg();
		UUID id = UUID.fromString(idString);
		CorrelationId correlationId = msg.correlationId();
		registeredUsers.removeIf(u -> (u.getId().equals(id)));
		Event event = new Event(DEREGISTER_RES, correlationId);
		queue.publish(event);
	}

	/**
		@author Miklos (s240069)
	*/ 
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
				new Object[] {new ExceptionResponse(ErrorType.CUSTOMER_NOT_REGISTERED, "Customer does not exist"), correlationId });
			queue.publish(event);
			return;
		} 
	
		Event event = new Event(CUSTOMER_EXIST_TOKEN, new StringMsg(correlationId, customerId));
		queue.publish(event);
	}
}