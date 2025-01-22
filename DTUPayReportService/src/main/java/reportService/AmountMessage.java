package reportService;

import java.math.BigDecimal;

public record AmountMessage(CorrelationId correlationId, BigDecimal amount) {}