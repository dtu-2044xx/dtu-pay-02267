package DTUPay.server.dto;

import DTUPay.server.helpers.ErrorType;

public record ExceptionResponse(ErrorType exceptionType, String errorMessage) {}