package DTUPay.client;

import DTUPay.client.helpers.ErrorType;

public record ExceptionResponse(ErrorType exceptionType, String errorMessage) {}