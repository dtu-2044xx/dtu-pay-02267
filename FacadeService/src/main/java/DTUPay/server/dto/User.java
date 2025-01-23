package DTUPay.server.dto;

import java.util.UUID;
import java.io.Serializable;
 
public class User implements Serializable {
    private String bankAccountID;
    private UUID id;

    public User() {
    }

    public User(String bankAccountID) {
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
}
