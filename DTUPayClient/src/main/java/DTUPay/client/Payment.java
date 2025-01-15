package DTUPay.client;

import java.util.UUID;

public record Payment(Integer amount, UUID customerToken, String merchantAccountId) {}
