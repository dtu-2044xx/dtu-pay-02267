package DTUPay.client;

import DTUPay.client.helpers.ErrorType;

public record ErrorResponse(ErrorType errorType, String message) {}
