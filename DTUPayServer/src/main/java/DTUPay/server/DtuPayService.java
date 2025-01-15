package DTUPay.server;

import dtu.ws.fastmoney.BankService;
import dtu.ws.fastmoney.BankServiceException_Exception;
import dtu.ws.fastmoney.BankServiceService;
import dtu.ws.fastmoney.User;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class DtuPayService {

    private HashMap<String, User> registeredUsers = new HashMap<>();
    private BankService bank = new BankServiceService().getBankServicePort();
    private HashMap<UUID, String> tokenMap = new HashMap<>();

    public DtuPayService() {}

    public String register(Customer customer) {
        registeredUsers.put(customer.accountID(), customer.user());
        return customer.accountID();
    }

    public String register(Merchant merchant) {
        registeredUsers.put(merchant.accountID(), merchant.user());
        return merchant.accountID();
    }

    public void pay(Integer amount, UUID customerToken, String merchantAccountId) throws UnknownIDException, BankServiceException_Exception {
        String customerAccountId = tokenMap.get(customerToken);
        if (!registeredUsers.containsKey(customerAccountId))
            throw new UnknownIDException("customer with id \"" + customerAccountId + "\" is unknown");
        else if (!registeredUsers.containsKey(merchantAccountId))
            throw new UnknownIDException("merchant with id \"" + merchantAccountId + "\" is unknown");
        bank.transferMoneyFromTo(customerAccountId, merchantAccountId, new BigDecimal(amount), "group-07");
    }

    public ArrayList<UUID> requestTokens(String customerAccountID, int count) {
        ArrayList<UUID> tokens = createTokens(count);
        for (UUID token: tokens) this.tokenMap.put(token, customerAccountID);
        return tokens;
    }

    private ArrayList<UUID> createTokens(int count) {
        ArrayList<UUID> tokens = new ArrayList<>();
        for (int i = 0; i < count; i++) tokens.add(UUID.randomUUID());
        return tokens;
    }

    public void unregister(String id) {
        registeredUsers.remove(id);
    }
}
