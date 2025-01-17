package DTUPay.client;

import java.util.UUID;
import java.io.Serializable;

public class User extends dtu.ws.fastmoney.User implements Serializable {
    private String bankAccountID;
    private UUID id;

    public User() {
    }

    public User(dtu.ws.fastmoney.User user, String bankAccountID) {
        this.setCprNumber(user.getCprNumber());
        this.setFirstName(user.getFirstName());
        this.setLastName(user.getLastName());
        this.bankAccountID = bankAccountID;
        this.id = UUID.randomUUID();
    }

    public String getBankAccountID() {
        return this.bankAccountID;
    }

    public void setBankAccountID(String accountID) {
        this.bankAccountID = accountID;
    }

    public UUID getId() {
        return this.id;
    }

    // Should never be used, but is required for JSON serialization.
    public void setId(UUID id) {
        this.id = id;
    }

    public dtu.ws.fastmoney.User getFMUser() {
        dtu.ws.fastmoney.User u = new dtu.ws.fastmoney.User();
        u.setCprNumber(this.cprNumber);
        u.setFirstName(this.firstName);
        u.setLastName(this.lastName);
        return u;
    }
}
