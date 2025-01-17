package DTUPay.server;

public record PaymentReq(Integer amount, String customerAccountID, String merchantAccountID) {}
