package paymentService;

public record PaymentReq(Integer amount, String customerAccountID, String merchantAccountID) {}
