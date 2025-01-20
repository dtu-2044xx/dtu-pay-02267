package repositories;

import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.HashMap;

import messaging.MessageQueue;
import messaging.Event;

import reportService.PaymentCustomer;
import reportService.PaymentCustomerMessage;
import reportService.PaymentManager;
import reportService.PaymentManagerMessage;
import reportService.PaymentMerchant;
import reportService.PaymentMerchantMessage;

public class ReadModelRepository {
    private Map<String, ArrayList<PaymentCustomer>> paymentCustomers = new HashMap<>();
    private Map<String, ArrayList<PaymentMerchant>> paymentMerchants = new HashMap<>();
    private ArrayList<PaymentManager> paymentManagers = new ArrayList<>();

    private static final String PAYMENTS_TO_LOG_EVENT = "PaymentToLogEvent";
    private static final String REPORT_REQ = "REPORT_REQ";
    private static final String REPORT_RES = "REPORT_RES";

    private MessageQueue queue;

    public ReadModelRepository(MessageQueue queue) {
        this.queue = queue;
        this.queue.addHandler(PAYMENTS_TO_LOG_EVENT, this::apply);
        this.queue.addHandler(REPORT_REQ, this::getReport);
    }

    enum ReportType {
        CUSTOMER,
        MERCHANT,
        MANAGER
    }

    private void getReport(Event ev) {
        ReportType reportType = ev.getArgument(0, ReportType.class);
        String id = ev.getArgument(1, String.class);
        Object[] messageContent = new Object[] {};

        switch (reportType) {
            case CUSTOMER:
                messageContent = new Object[] { new PaymentCustomerMessage(paymentCustomers.get(id)) };
                break;
            case MERCHANT:
                messageContent = new Object[] { new PaymentMerchantMessage(paymentMerchants.get(id)) };
                break;
            case MANAGER:
                messageContent = new Object[] { new PaymentManagerMessage(paymentManagers) };
                break;
        }

        Event event = new Event(REPORT_RES, messageContent);
        queue.publish(event);
    }

    private void apply(Event ev) {
        Integer amount = ev.getArgument(0, Integer.class);
        String merchantId = ev.getArgument(1, String.class);
        UUID customerToken = ev.getArgument(2, UUID.class);
        String customerId = ev.getArgument(3, String.class);

        ArrayList<PaymentCustomer> paymentByCustomer = paymentCustomers.getOrDefault(customerId,
                new ArrayList<PaymentCustomer>());
        paymentByCustomer.add(new PaymentCustomer(amount, customerToken, merchantId));
        paymentCustomers.put(customerId, paymentByCustomer);

        ArrayList<PaymentMerchant> paymentByMerchant = paymentMerchants.getOrDefault(merchantId,
                new ArrayList<PaymentMerchant>());
        paymentByMerchant.add(new PaymentMerchant(amount, customerToken));
        paymentMerchants.put(merchantId, paymentByMerchant);

        PaymentManager paymentByManager = new PaymentManager(amount, customerToken, merchantId, customerId);
        paymentManagers.add(paymentByManager);
    }
}
