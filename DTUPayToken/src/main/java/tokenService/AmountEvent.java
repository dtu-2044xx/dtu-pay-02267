package tokenService;

import java.math.BigDecimal;

public record AmountEvent(CorrelationId correlationId, BigDecimal amount) {}