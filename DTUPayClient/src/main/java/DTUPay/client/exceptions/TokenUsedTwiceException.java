package DTUPay.client.exceptions;

import DTUPay.client.helpers.DtuPayBaseException;
import DTUPay.client.helpers.ErrorType;

/**
	@author Miklos (s240069)
*/ 
public class TokenUsedTwiceException extends DtuPayBaseException {
    public TokenUsedTwiceException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.TOKEN_USED_TWICE;
    }
}
