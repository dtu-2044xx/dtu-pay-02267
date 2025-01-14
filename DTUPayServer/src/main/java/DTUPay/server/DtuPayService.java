package DTUPay.server;

import dtu.ws.fastmoney.BankService;
import dtu.ws.fastmoney.BankServiceException_Exception;
import dtu.ws.fastmoney.BankServiceService;
import dtu.ws.fastmoney.User;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;

public class DtuPayService {

    private ArrayList<Payment> listOfPayments = new ArrayList<>();
    private HashMap<String, User> registeredUsers = new HashMap<>();
    private BankService bank = new BankServiceService().getBankServicePort();

    public DtuPayService() {
    }

    public String register(Customer customer) {
        registeredUsers.put(customer.accountID(), customer.user());
        return customer.accountID();
    }

    public String register(Merchant merchant) {
        registeredUsers.put(merchant.accountID(), merchant.user());
        return merchant.accountID();
    }

    public void pay(Integer amount, String customerAccountId, String merchantAccountId) throws UnknownIDException, BankServiceException_Exception {

        if (!registeredUsers.containsKey(customerAccountId))
            throw new UnknownIDException("customer with id \"" + customerAccountId + "\" is unknown");
        else if (!registeredUsers.containsKey(merchantAccountId))
            throw new UnknownIDException("merchant with id \"" + merchantAccountId + "\" is unknown");
        bank.transferMoneyFromTo(customerAccountId, merchantAccountId, new BigDecimal(amount), "group-07");
        listOfPayments.add(new Payment(amount, registeredUsers.get(customerAccountId).getFirstName(), registeredUsers.get(merchantAccountId).getFirstName()));

    }

    public ArrayList<Payment> getListOfPayments() {
        return this.listOfPayments;
    }

    public void unregister(String id) {
        registeredUsers.remove(id);
    }

}
