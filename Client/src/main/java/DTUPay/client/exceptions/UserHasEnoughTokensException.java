package DTUPay.client.exceptions;

import DTUPay.client.helpers.DtuPayBaseException;
import DTUPay.client.helpers.ErrorType;

public class UserHasEnoughTokensException extends DtuPayBaseException {
    public UserHasEnoughTokensException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.USER_HAS_ENOUGH_TOKENS;
    }
}
