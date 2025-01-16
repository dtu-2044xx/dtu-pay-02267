package paymentService;

import java.util.UUID;

public record PaymentReq(Integer amount, UUID customerToken, String merchantAccountID) {}
