package DTUPay.server;

public class Customer extends User {
    public Customer() {
    }

    public Customer(dtu.ws.fastmoney.User user, String customerAccountID) {
        super(user, customerAccountID);
    }
}
