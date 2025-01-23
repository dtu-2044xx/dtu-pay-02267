package reportService.entities;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentMerchant(BigDecimal amount, UUID token) {
    
}
