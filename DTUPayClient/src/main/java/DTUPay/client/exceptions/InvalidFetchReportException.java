package DTUPay.client.exceptions;

public class InvalidFetchReportException extends RuntimeException{

    public InvalidFetchReportException(String errorMessage) {
        super(errorMessage);
    }
}
