package tokenService;

import tokenService.helpers.ErrorType;

public record ExceptionResponse(ErrorType exceptionType, String errorMessage) {}