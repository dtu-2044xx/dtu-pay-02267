package userTokenService;

import java.io.Serializable;

import dtu.ws.fastmoney.User;
import lombok.Data;

@Data
public class CustomerMsg  implements Serializable{
    private static final long serialVersionUID = 9023333981284806610L;
    public User user;
    public String accountID;
} 