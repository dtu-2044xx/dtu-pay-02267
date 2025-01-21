package paymentService;

import java.math.BigDecimal;
import java.util.UUID;

public class PaymentReq {
    public BigDecimal amount;
    public String customerAccountID;
    public String merchantUserId;
    public String merchantAccountID;
    public UUID token;

    public boolean isReady() {
        return (amount != null 
             && customerAccountID != null 
             && merchantAccountID != null 
             && token != null);
    }
}
