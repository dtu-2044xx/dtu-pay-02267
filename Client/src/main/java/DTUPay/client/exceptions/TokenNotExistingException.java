package DTUPay.client.exceptions;

import DTUPay.client.helpers.DtuPayBaseException;
import DTUPay.client.helpers.ErrorType;

public class TokenNotExistingException extends DtuPayBaseException {
    public TokenNotExistingException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.TOKEN_NOT_EXISTING;
    }
}
