package DTUPay.client;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentManager(BigDecimal amount, UUID token, UUID merchantId, UUID customerId) implements ReportPaymentType {
    
}
