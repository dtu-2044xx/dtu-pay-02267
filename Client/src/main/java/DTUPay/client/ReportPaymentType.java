package DTUPay.client;

import java.math.BigDecimal;
import java.util.UUID;

public interface ReportPaymentType {
    BigDecimal amount();
    UUID token();
}
