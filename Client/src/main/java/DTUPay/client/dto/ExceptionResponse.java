package DTUPay.client.dto;

import DTUPay.client.helpers.ErrorType;

public record ExceptionResponse(ErrorType exceptionType, String errorMessage) {}