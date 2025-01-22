package DTUPay.server;

import java.math.BigDecimal;

public record AmountMessage(CorrelationId correlationId, BigDecimal amount) {}