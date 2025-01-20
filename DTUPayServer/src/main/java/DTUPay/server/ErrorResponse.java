package DTUPay.server;

enum ErrorType {
    UNKNOWN_ID,
    TOKEN_NOT_EXISTING,
    TOKEN_USED_TWICE,
    INVALID_REGISTRATION
}

public record ErrorResponse(ErrorType errorType, String message) {}
