package paymentService;

import java.util.UUID;

public class PaymentReq {
    public Integer amount;
    public String customerAccountID;
    public String merchantAccountID;
    public UUID token;

    public boolean isReady() {
        return (amount != null && customerAccountID != null && merchantAccountID != null);
    }
}
