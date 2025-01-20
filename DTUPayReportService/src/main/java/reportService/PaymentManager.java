package reportService;

import java.util.UUID;

public record PaymentManager(int amount, UUID token, String merchantId, String customerId) {
    
}
