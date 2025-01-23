package paymentService;

import java.math.BigDecimal;

public record AmountMsg(CorrelationId correlationId, BigDecimal amount) {}