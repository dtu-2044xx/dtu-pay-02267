package paymentService;

public class PaymentReq {
    public Integer amount;
    public String customerAccountID;
    public String merchantAccountID;

    public boolean isReady() {
        return (amount != null && customerAccountID != null && merchantAccountID != null);
    }
}
