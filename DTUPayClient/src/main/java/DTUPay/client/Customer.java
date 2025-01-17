package DTUPay.client;

public class Customer extends User {
    public Customer() {
    }

    public Customer(dtu.ws.fastmoney.User user, String customerAccountID) {
        super(user, customerAccountID);
    }
}
