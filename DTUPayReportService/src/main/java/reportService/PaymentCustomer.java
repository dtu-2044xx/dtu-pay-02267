package reportService;

import java.util.UUID;

public record PaymentCustomer(int amount, UUID token, UUID merchantId) {
    
}
