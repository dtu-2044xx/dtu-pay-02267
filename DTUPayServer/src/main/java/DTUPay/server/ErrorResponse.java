package DTUPay.server;

enum ErrorType {
    UNKNOWN_ID,
    TOKEN_NOT_EXISTING
}

public record ErrorResponse(ErrorType errorType, String message) {}
