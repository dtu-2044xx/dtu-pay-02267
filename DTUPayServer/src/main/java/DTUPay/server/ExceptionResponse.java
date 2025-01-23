package DTUPay.server;

import DTUPay.server.helpers.ErrorType;

public record ExceptionResponse(ErrorType exceptionType, String errorMessage) {}