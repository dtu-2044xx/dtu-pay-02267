package DTUPay.server.exceptions;

import DTUPay.server.helpers.DtuPayBaseException;
import DTUPay.server.helpers.ErrorType;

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
