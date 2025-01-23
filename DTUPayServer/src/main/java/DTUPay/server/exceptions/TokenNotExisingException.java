package DTUPay.server.exceptions;

import DTUPay.server.helpers.DtuPayBaseException;
import DTUPay.server.helpers.ErrorType;


public class TokenNotExisingException extends DtuPayBaseException {
    public TokenNotExisingException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.TOKEN_NOT_EXISTING;
    }
}
