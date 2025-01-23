package DTUPay.server.exceptions;

import DTUPay.server.helpers.DtuPayBaseException;
import DTUPay.server.helpers.ErrorType;

public class UserHasEnoughTokensException extends DtuPayBaseException {
    public UserHasEnoughTokensException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.USER_HAS_ENOUGH_TOKENS;
    }
}
