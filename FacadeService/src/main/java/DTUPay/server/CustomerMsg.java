package DTUPay.server;

public record CustomerMsg(CorrelationId correlationId, Customer customer) {}
