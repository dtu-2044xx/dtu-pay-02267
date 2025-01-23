package DTUPay.server.exceptions;

import DTUPay.server.helpers.DtuPayBaseException;
import DTUPay.server.helpers.ErrorType;

public class UnknownMerchantException extends DtuPayBaseException {
    public UnknownMerchantException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.UNKNOWN_MERCHANT;
    }
}
