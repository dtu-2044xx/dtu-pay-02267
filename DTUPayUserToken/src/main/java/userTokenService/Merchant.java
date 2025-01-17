package userTokenService;

public class Merchant extends User {
    public Merchant() {
    }

    public Merchant(dtu.ws.fastmoney.User user, String merchantAccountID) {
        super(user, merchantAccountID);
    }
}
