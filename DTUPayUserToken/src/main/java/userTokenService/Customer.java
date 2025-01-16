package userTokenService;

import java.io.Serializable;

import dtu.ws.fastmoney.User;

public record Customer(User user, String accountID) implements Serializable {

}
