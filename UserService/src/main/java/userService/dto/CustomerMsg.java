package userService.dto;

import userService.entities.Customer;

public record CustomerMsg(CorrelationId correlationId, Customer customer) {}
