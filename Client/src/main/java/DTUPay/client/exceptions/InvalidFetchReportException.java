package DTUPay.client.exceptions;

import DTUPay.client.helpers.DtuPayBaseException;
import DTUPay.client.helpers.ErrorType;

public class InvalidFetchReportException extends DtuPayBaseException {
    public InvalidFetchReportException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.INVALID_FETCH_REPORT_EXCEPTION;
    }
}
