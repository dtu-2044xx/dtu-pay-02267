package DTUPay.server.dto;

public record CustomerMsg(CorrelationId correlationId, Customer customer) {}
