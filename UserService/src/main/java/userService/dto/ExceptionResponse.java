package userService.dto;

import userService.helpers.ErrorType;

public record ExceptionResponse(ErrorType exceptionType, String errorMessage) {}