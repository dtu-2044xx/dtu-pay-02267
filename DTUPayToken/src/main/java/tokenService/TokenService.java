package tokenService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import messaging.Event;
import messaging.MessageQueue;

public class TokenService {
	private Map<CorrelationId, TokenReq> onGoingTokenRequests = new ConcurrentHashMap<>();
	private HashMap<UUID, String> tokenMap = new HashMap<>();
	private HashMap<UUID, String> usedTokenMap = new HashMap<>();
	private static final String TOKEN_REQ = "TokensRequested";
	private static final String TOKEN_RES = "TokensCompleted";
	private static final String TOKEN_TO_CUSTOMER_RES = "TokenToCustomerCompleted";
	private static final String TOKEN_TO_CUSTOMER_REQ = "TokenToCustomerRequested";
	private static final String EXCEPTION_EVENT = "ExceptionOcurred";
	private static final String CUSTOMER_EXIST_TOKEN = "CustomerExistToken";

	private MessageQueue queue;

	public TokenService(MessageQueue queue) {
		this.queue = queue;
		this.queue.addHandler(TOKEN_REQ, this::policyRequestTokens);
		this.queue.addHandler(CUSTOMER_EXIST_TOKEN, this::policyCustomerExist);
		this.queue.addHandler(TOKEN_TO_CUSTOMER_REQ, this::tokenToCustomer);
	}
	

	public void requestTokens(TokenReq req, CorrelationId correlationId) {
		ArrayList<UUID> tokens = createTokens(req.count);
        for (UUID token: tokens) this.tokenMap.put(token, req.customerID);
		TokenMsg tokenMsg = new TokenMsg(tokens);
		Event event = new Event(TOKEN_RES, new Object[] {tokenMsg, correlationId});
		queue.publish(event);
		
	}

	public void policyRequestTokens(Event ev) {
		
		String customerId = ev.getArgument(0, String.class);
		
		Integer count = ev.getArgument(1, Integer.class);
		
		CorrelationId correlationId = ev.getArgument(2, CorrelationId.class);
		
		TokenReq tokenReq = new TokenReq();
		tokenReq.customerID = customerId;
		tokenReq.count = count;
		System.out.println("DEBUG: tokenReq" + tokenReq.hashCode());
		System.out.println("DEBUG: correlationId" + correlationId);
		policy(tokenReq, correlationId);
	}

	public void policyCustomerExist(Event ev) {
		
		CorrelationId correlationId = ev.getArgument(0, CorrelationId.class);
		TokenReq tokenReq = new TokenReq();
		tokenReq.isCustomerRegistered = true;
		System.out.println("DEBUG: tokenReq" + tokenReq.hashCode());
		System.out.println("DEBUG: correlationId" + correlationId);
		policy(tokenReq, correlationId);
	}
	
	private ArrayList<UUID> createTokens(int count) {
        ArrayList<UUID> tokens = new ArrayList<>();
        for (int i = 0; i < count; i++) tokens.add(UUID.randomUUID());
        return tokens;
    }

	public void tokenToCustomer(Event ev) {
		
		UUID customerTokenid = ev.getArgument(0, UUID.class);
		CorrelationId correlationId = ev.getArgument(1, CorrelationId.class);
		String usedToken = usedTokenMap.get(customerTokenid);
		
		if(usedToken != null) {
			Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse("TokenUsedTwice", "Customer token is already used"),correlationId });
			queue.publish(event);
			return;
		}
		
		String customerAccountId = tokenMap.get(customerTokenid);
		if(customerAccountId == null) {
			Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse("TokenNotExising", "Unknown customer token was used for the payment"),correlationId });
			queue.publish(event);
			return;
		}

		usedTokenMap.put(customerTokenid, customerAccountId);
		Event event = new Event(TOKEN_TO_CUSTOMER_RES, new Object[] {customerAccountId, correlationId});
		queue.publish(event);
	}

	private synchronized void policy(TokenReq tokenReq, CorrelationId correlationId) {
		System.out.println("DEBUG: onGoingTokenRequests" + onGoingTokenRequests.toString());
		if (onGoingTokenRequests.containsKey(correlationId)) {
			

			TokenReq onGoingTokenRequest = onGoingTokenRequests.get(correlationId);
			if (tokenReq.count != null) onGoingTokenRequest.count = tokenReq.count;
			if (tokenReq.customerID != null) onGoingTokenRequest.customerID = tokenReq.customerID;
			if (tokenReq.isCustomerRegistered != null) onGoingTokenRequest.isCustomerRegistered = tokenReq.isCustomerRegistered;
			System.out.println("DEBUG: customerID " + onGoingTokenRequest.customerID);
			System.out.println("DEBUG: count " + onGoingTokenRequest.count);
			System.out.println("DEBUG: isCUstomerRegistered " + onGoingTokenRequest.isCustomerRegistered);
			if (onGoingTokenRequest.isReady()) {
				
				requestTokens(onGoingTokenRequest, correlationId);
				onGoingTokenRequests.remove(correlationId);
			}
		} else {
			onGoingTokenRequests.put(correlationId, tokenReq);
		}
	}
}
