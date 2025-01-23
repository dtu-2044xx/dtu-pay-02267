package tokenService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import messaging.Event;
import messaging.MessageQueue;
import tokenService.dto.AmountMsg;
import tokenService.dto.CorrelationId;
import tokenService.dto.ExceptionResponse;
import tokenService.dto.StringListMsg;
import tokenService.dto.StringMsg;
import tokenService.dto.TokenReq;
import tokenService.helpers.ErrorType;

public class TokenService {
	private Map<CorrelationId, TokenReq> onGoingTokenRequests = new ConcurrentHashMap<>();
	private HashMap<UUID, String> tokenMap = new HashMap<>();
	private HashMap<UUID, String> usedTokenMap = new HashMap<>();
	private static final String TOKEN_RES = "TokensCompleted";
	private static final String TOKEN_TO_CUSTOMER_REQ = "TokenToCustomerRequested.#";
	private static final String TOKEN_TO_CUSTOMER_RES = "TokenToCustomerCompleted.Logged";
	private static final String TOKEN_NUM_REQ = "TokenAmountRequested";
	private static final String EXCEPTION_EVENT = "ExceptionOcurred";
	private static final String CUSTOMER_EXIST_TOKEN = "CustomerExistToken";

	private MessageQueue queue;

	public TokenService(MessageQueue queue) {
		this.queue = queue;
		this.queue.addHandler(TOKEN_NUM_REQ, this::policyRequestTokens);
		this.queue.addHandler(CUSTOMER_EXIST_TOKEN, this::policyCustomerExist);
		this.queue.addHandler(TOKEN_TO_CUSTOMER_REQ, this::tokenToCustomer);
	}

	public void requestTokens(TokenReq req, CorrelationId correlationId) {
		ArrayList<UUID> tokens = createTokens(req.count);
		ArrayList<String> tokensStrings = new ArrayList<>();
        for (UUID token: tokens) this.tokenMap.put(token, req.customerID);
        for (UUID token: tokens) tokensStrings.add(token.toString());
		StringListMsg tokenMsg = new StringListMsg(correlationId, tokensStrings);
		Event event = new Event(TOKEN_RES, tokenMsg);
		queue.publish(event);
	}

	public void policyRequestTokens(Event ev) {
		AmountMsg msg = ev.getArgument(0, AmountMsg.class);
		Integer count = msg.amount().intValue();
		CorrelationId correlationId = msg.correlationId();
		
		if (count < 1 || count > 5) {
			Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse(ErrorType.INVALID_NUMBER_OF_TOKENS_REQUESTED, "Invalid number of tokens requested"), correlationId});
			queue.publish(event);
			return;
		}

		TokenReq tokenReq = new TokenReq();
		tokenReq.count = count;
		policy(tokenReq, correlationId);
	}
	/**
		@author Miklos (s240069)
	*/ 
	public void policyCustomerExist(Event ev) {
		StringMsg msg = ev.getArgument(0, StringMsg.class);
		CorrelationId correlationId = msg.correlationId();
		TokenReq tokenReq = new TokenReq();
		tokenReq.isCustomerRegistered = true;
		tokenReq.customerID = msg.msg();
		if (Collections.frequency(tokenMap.values(), msg.msg()) > 1 ) {
			Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse(ErrorType.USER_HAS_ENOUGH_TOKENS, "User has enough tokens"), correlationId });
			queue.publish(event);
			return;
		}
		policy(tokenReq, correlationId);
	}
	
	private ArrayList<UUID> createTokens(int count) {
        ArrayList<UUID> tokens = new ArrayList<>();
        for (int i = 0; i < count; i++) tokens.add(UUID.randomUUID());
        return tokens;
    }

	/**
		@author Miklos (s240069)
	*/ 
	public void tokenToCustomer(Event ev) {
		StringMsg msg = ev.getArgument(0, StringMsg.class);
		UUID customerToken = msg.msg() == null ? null : UUID.fromString(msg.msg());
		CorrelationId correlationId = msg.correlationId();
		
		if(usedTokenMap.containsKey(customerToken)) {
			Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse(ErrorType.TOKEN_USED_TWICE, "Customer token is already used"),correlationId });
			queue.publish(event);
			return;
		}
		
		String customerAccountId = tokenMap.get(customerToken);
		if(customerAccountId == null) {
			Event event = new Event(EXCEPTION_EVENT, new Object[] {new ExceptionResponse(ErrorType.TOKEN_NOT_EXISTING, "Unknown customer token was used for the payment"),correlationId });
			queue.publish(event);
			return;
		}

		usedTokenMap.put(customerToken, customerAccountId);
		Event event = new Event(TOKEN_TO_CUSTOMER_RES, new StringMsg(correlationId, customerAccountId));
		queue.publish(event);
	}
	/**
		@author Miklos (s240069)
	*/ 
	private synchronized void policy(TokenReq tokenReq, CorrelationId correlationId) {
		if (!onGoingTokenRequests.containsKey(correlationId)) onGoingTokenRequests.put(correlationId, new TokenReq());
		TokenReq onGoingTokenRequest = onGoingTokenRequests.get(correlationId);
		if (tokenReq.count != null) onGoingTokenRequest.count = tokenReq.count;
		if (tokenReq.customerID != null) onGoingTokenRequest.customerID = tokenReq.customerID;
		if (tokenReq.isCustomerRegistered != null) onGoingTokenRequest.isCustomerRegistered = tokenReq.isCustomerRegistered;
		if (onGoingTokenRequest.isReady()) {
			requestTokens(onGoingTokenRequest, correlationId);
			onGoingTokenRequests.remove(correlationId);
		}
	}
}
