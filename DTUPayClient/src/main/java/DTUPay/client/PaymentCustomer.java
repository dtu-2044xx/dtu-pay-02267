package DTUPay.client;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentCustomer(BigDecimal amount, UUID token, UUID merchantId) implements ReportPaymentType{
    
}
