package DTUPay.server;

enum ErrorType {
    UNKNOWN_ID,
    TOKEN_NOT_EXISTING,
    TOKEN_USED_TWICE,
    INVALID_REGISTRATION,
    USER_HAS_ENOUGH_TOKENS,
    UNKNOWN_MERCHANT
}

public record ErrorResponse(ErrorType errorType, String message) {}
