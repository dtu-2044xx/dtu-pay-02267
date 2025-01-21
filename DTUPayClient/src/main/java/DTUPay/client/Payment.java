package DTUPay.client;

import java.math.BigDecimal;
import java.util.UUID;

public record Payment(BigDecimal amount, UUID customerToken, String merchantAccountId) {}
