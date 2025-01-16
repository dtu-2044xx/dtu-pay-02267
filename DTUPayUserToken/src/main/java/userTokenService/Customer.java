package userTokenService;

import java.io.Serializable;

import dtu.ws.fastmoney.User;

public class Customer extends User implements Serializable {
    private String accountID;

    public Customer() {}
    public Customer(User user, String accountID) {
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
