package userService;

public record CustomerMsg(CorrelationId correlationId, Customer customer) {}
