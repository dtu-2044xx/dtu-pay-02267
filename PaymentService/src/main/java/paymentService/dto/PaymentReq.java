package paymentService.dto;

import java.math.BigDecimal;

public class PaymentReq {
    public BigDecimal amount;
    public String customerAccountID;
    public String merchantAccountID;

    public boolean isReady() {
        return (amount != null 
             && customerAccountID != null 
             && merchantAccountID != null);
    }
}
