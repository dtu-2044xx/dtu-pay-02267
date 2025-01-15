package DTUPay.server;

import java.util.UUID;

public record Payment(Integer amount, UUID customerToken, String merchantAccountId) {}
