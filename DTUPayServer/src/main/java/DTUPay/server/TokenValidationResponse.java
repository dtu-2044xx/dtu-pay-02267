package DTUPay.server;

public record TokenValidationResponse(String customerAccountId, boolean isUsedTwice) {}