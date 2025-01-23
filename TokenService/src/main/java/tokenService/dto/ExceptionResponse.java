package tokenService.dto;

import tokenService.helpers.ErrorType;

/**
    @author Miklos (s240069)
*/ 

public record ExceptionResponse(ErrorType exceptionType, String errorMessage) {}