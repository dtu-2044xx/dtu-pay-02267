package reportService;

import java.util.UUID;

public record PaymentManager(int amount, UUID token, UUID merchantId, UUID customerId) {
    
}
