package DTUPay.server;

import DTUPay.server.helpers.ErrorType;

public record ErrorResponse(ErrorType errorType, String message) {}
