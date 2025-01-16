package userTokenService;

import java.io.Serializable;

import dtu.ws.fastmoney.User;

public class Merchant extends User implements Serializable {
    private String accountID;

    public Merchant() {}
    public Merchant(User user, String accountID) {
        this.setCprNumber(user.getCprNumber());
        this.setFirstName(user.getFirstName());
        this.setLastName(user.getLastName());
        this.accountID = accountID;
    }

    public String getAccountID() {
        return this.accountID;
    }
    public void setAccountID(String accountID) {
        this.accountID = accountID;
    }
}

