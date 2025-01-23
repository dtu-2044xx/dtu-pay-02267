package DTUPay.server.helpers;
/**
	@author Miklos (s240069)
*/ 
public abstract class DtuPayBaseException extends RuntimeException {
    public DtuPayBaseException(String errorMessage) {
        super(errorMessage);
    }

    public abstract ErrorType errorType();
}
