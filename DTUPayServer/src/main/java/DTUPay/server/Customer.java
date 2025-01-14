package DTUPay.server;

import dtu.ws.fastmoney.User;

public record Customer(User user, String accountID) {

}
