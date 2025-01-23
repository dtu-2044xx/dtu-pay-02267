package reportService.entities;

import java.math.BigDecimal;
import java.util.UUID;

public class PaymentLog {
    public BigDecimal amount;
    public UUID token;
    public UUID merchantId;
    public UUID customerId;
    public boolean success = false;

    public boolean isReady() {
        return (amount != null
                && token != null
                && merchantId != null
                && customerId != null
                && success);
    }
}
