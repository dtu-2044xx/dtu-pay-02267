package DTUPay.client;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentMerchant(BigDecimal amount, UUID token) implements ReportPaymentType {
    
}
