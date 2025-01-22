package paymentService;

import java.math.BigDecimal;

public record AmountMessage(CorrelationId correlationId, BigDecimal amount) {}