package reportService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import messaging.Event;
import messaging.MessageQueue;

public class ReportService {
    private MessageQueue queue;

    private Map<CorrelationId, PaymentLog> onGoingLogs = new ConcurrentHashMap<>();
    private Map<UUID, ArrayList<PaymentCustomer>> paymentCustomers = new HashMap<>();
    private Map<UUID, ArrayList<PaymentMerchant>> paymentMerchants = new HashMap<>();
    private ArrayList<PaymentManager> paymentManagers = new ArrayList<>();

    private static final String PAYMENT_REQ = "PaymentRequested";
    private static final String GET_USER_BANK_ACCOUNT_REQ = "GetUserBankAccountRequested";
    private static final String TOKEN_TO_CUSTOMER_REQ = "TokenToCustomerRequested";
    private static final String TOKEN_TO_CUSTOMER_RES = "TokenToCustomerCompleted";
    private static final String PAYMENT_RES = "PaymentCompleted";
    private static final String CustomerReportReq = "CustomerReportReq";
    private static final String MerchantReportReq = "MerchantReportReq";
    private static final String ManagerReportReq = "ManagerReportReq";

    private static final String Paymentlogged = "Paymentlogged";
    private static final String ReportFetched = "ReportFetched";
    private static final String MerchantReportFetched = "MerchantReportFetched";
    private static final String ManagerReportFetched = "ManagerReportFetched";

    public ReportService(MessageQueue queue) {
        this.queue = queue;
        this.queue.addHandler(PAYMENT_REQ, this::eventPolicy);
        this.queue.addHandler(GET_USER_BANK_ACCOUNT_REQ, this::eventPolicy);
        this.queue.addHandler(TOKEN_TO_CUSTOMER_REQ, this::eventPolicy);
        this.queue.addHandler(TOKEN_TO_CUSTOMER_RES, this::eventPolicy);
        this.queue.addHandler(PAYMENT_RES, this::eventPolicy);
        this.queue.addHandler(CustomerReportReq, this::getCustomerReport);
        this.queue.addHandler(MerchantReportReq, this::getMerchantReport);
        this.queue.addHandler(ManagerReportReq, this::getManagerReport);
    }

    public void eventPolicy(Event ev) {
        syncedEventHandler(ev);
    }

    public void getCustomerReport(Event ev) {
        StringMsg stringMsg = ev.getArgument(0, StringMsg.class);
        CorrelationId correlationId = stringMsg.correlationId();
        UUID customerId = UUID.fromString(stringMsg.msg());
        ArrayList<String> logs = new ArrayList<>();
        ArrayList<PaymentCustomer> customerLogs = paymentCustomers.get(customerId);

        for (PaymentCustomer log : customerLogs) {
            logs.add("Used token " + log.token().toString() + " to pay " + log.amount().toString() + " to merchant " + log.merchantId().toString());
        }
        
        StringListMsg stringListMsg = new StringListMsg(correlationId, logs);
        Event event = new Event(ReportFetched, stringListMsg);
        queue.publish(event);
    }


    public void getMerchantReport(Event ev) {
        StringMsg stringMsg = ev.getArgument(0, StringMsg.class);
        CorrelationId correlationId = stringMsg.correlationId();
        UUID id = UUID.fromString(stringMsg.msg());
        ArrayList<String> logs = new ArrayList<>();
        ArrayList<PaymentMerchant> merchantLogs = paymentMerchants.get(id);

        for (PaymentMerchant log : merchantLogs) {
            logs.add("Received " + log.amount().toString() + " from token " + log.token().toString());

        }

        StringListMsg stringListMsg = new StringListMsg(correlationId, logs);
        Event event = new Event(MerchantReportFetched, new Object[]{stringListMsg});
        queue.publish(event);
    }

    public void getManagerReport(Event ev) {
        StringMsg stringMsg = ev.getArgument(0, StringMsg.class);
        CorrelationId correlationId = stringMsg.correlationId();
        UUID id = UUID.fromString(stringMsg.msg());
        ArrayList<String> logs = new ArrayList<>();
        ArrayList<PaymentManager> managerLogs = paymentManagers;

        for (PaymentManager log : managerLogs) {
            logs.add(
                    "Transaction: Customer " + log.customerId() +
                            " paid " + log.amount().toString() +
                            " to Merchant " + log.merchantId() +
                            " using Token " + log.token().toString()
            );
        }

        StringListMsg stringListMsg = new StringListMsg(correlationId, logs);
        Event event = new Event(ManagerReportFetched, new Object[]{stringListMsg});
        queue.publish(event);
    }


    private synchronized void syncedEventHandler(Event ev) {
        CorrelationId correlationId = null;
        PaymentLog paymentLog = new PaymentLog();

        switch (ev.getType()) {
            case PAYMENT_REQ:
                AmountMessage amountMessage = ev.getArgument(0, AmountMessage.class);
                correlationId = amountMessage.correlationId();
                paymentLog = onGoingLogs.putIfAbsent(correlationId, new PaymentLog());
                if (paymentLog == null) {
                    paymentLog = onGoingLogs.get(correlationId);
                }
                paymentLog.amount = amountMessage.amount();
                break;
            case GET_USER_BANK_ACCOUNT_REQ:
                StringMsg stringMsg = ev.getArgument(0, StringMsg.class);
                correlationId = stringMsg.correlationId();
                paymentLog = onGoingLogs.putIfAbsent(correlationId, new PaymentLog());
                if (paymentLog == null) {
                    paymentLog = onGoingLogs.get(correlationId);
                }
                try {
                    paymentLog.merchantId = UUID.fromString(stringMsg.msg());
                } catch (IllegalArgumentException e) {
                    // An unknown merchant ID was likely given, meaning the payment won't be logged
                }
                break;
            case TOKEN_TO_CUSTOMER_REQ:
                StringMsg stringMsg2 = ev.getArgument(0, StringMsg.class);
                correlationId = stringMsg2.correlationId();
                paymentLog = onGoingLogs.putIfAbsent(correlationId, new PaymentLog());
                if (paymentLog == null) {
                    paymentLog = onGoingLogs.get(correlationId);
                }
                paymentLog.token = UUID.fromString(stringMsg2.msg());
                break;
            case TOKEN_TO_CUSTOMER_RES:
                StringMsg stringMsg3 = ev.getArgument(0, StringMsg.class);
                correlationId = stringMsg3.correlationId();
                paymentLog = onGoingLogs.putIfAbsent(correlationId, new PaymentLog());
                if (paymentLog == null) {
                    paymentLog = onGoingLogs.get(correlationId);
                }
                paymentLog.customerId = UUID.fromString(stringMsg3.msg());
                break;
            case PAYMENT_RES:
                correlationId = ev.getArgument(0, CorrelationId.class);
                paymentLog = onGoingLogs.putIfAbsent(correlationId, new PaymentLog());
                if (paymentLog == null) {
                    paymentLog = onGoingLogs.get(correlationId);
                }
                paymentLog.success = true;
                break;
        }

        if (paymentLog.isReady()) {
            onGoingLogs.remove(correlationId);
            logPayment(paymentLog, correlationId);
        }
    }

    private void logPayment(PaymentLog paymentLog, CorrelationId correlationId) {

        ArrayList<PaymentCustomer> paymentByCustomer = paymentCustomers.getOrDefault(paymentLog.customerId,
                new ArrayList<PaymentCustomer>());
        paymentByCustomer.add(new PaymentCustomer(paymentLog.amount, paymentLog.token, paymentLog.merchantId));
        paymentCustomers.put(paymentLog.customerId, paymentByCustomer);

        ArrayList<PaymentMerchant> paymentByMerchant = paymentMerchants.getOrDefault(paymentLog.merchantId,
                new ArrayList<PaymentMerchant>());
        paymentByMerchant.add(new PaymentMerchant(paymentLog.amount, paymentLog.token));
        paymentMerchants.put(paymentLog.merchantId, paymentByMerchant);

        PaymentManager paymentByManager = new PaymentManager(paymentLog.amount, paymentLog.token, paymentLog.merchantId,
                paymentLog.customerId);
        paymentManagers.add(paymentByManager);

        Event event = new Event(Paymentlogged, correlationId);
        queue.publish(event);
    }
}
