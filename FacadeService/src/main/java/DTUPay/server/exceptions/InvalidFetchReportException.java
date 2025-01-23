package DTUPay.server.exceptions;

import DTUPay.server.helpers.DtuPayBaseException;
import DTUPay.server.helpers.ErrorType;

public class InvalidFetchReportException extends DtuPayBaseException {
    public InvalidFetchReportException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.INVALID_FETCH_REPORT_EXCEPTION;
    }
}
