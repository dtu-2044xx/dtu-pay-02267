package DTUPay.client;

enum ErrorType {
    UNKNOWN_ID,
    TOKEN_NOT_EXISTING,
    TOKEN_USED_TWICE
}

public record ErrorResponse(ErrorType errorType, String message) {}
