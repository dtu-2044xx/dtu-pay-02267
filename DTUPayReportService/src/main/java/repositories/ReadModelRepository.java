package repositories;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;

import messaging.MessageQueue;
import messaging.Event;
import reportService.CorrelationId;
import reportService.PaymentCustomer;
import reportService.PaymentCustomerMessage;
import reportService.PaymentManager;
import reportService.PaymentManagerMessage;
import reportService.PaymentMerchant;
import reportService.PaymentMerchantMessage;

public class ReadModelRepository {
    private Map<UUID, ArrayList<PaymentCustomer>> paymentCustomers = new HashMap<>();
    private Map<UUID, ArrayList<PaymentMerchant>> paymentMerchants = new HashMap<>();
    private ArrayList<PaymentManager> paymentManagers = new ArrayList<>();
    private Map<CorrelationId, CompletableFuture<UUID[]>> correlations = new ConcurrentHashMap<>();

    private static final String PAYMENTS_TO_LOG_EVENT = "PaymentToLogEvent";
    private static final String REPORT_REQ = "REPORT_REQ";
    private static final String REPORT_RES = "REPORT_RES";
    private static final String ACCOUNT_TO_USER_ID_RES = "ACCOUNT_TO_USER_ID_RES";

    private MessageQueue queue;

    public ReadModelRepository(MessageQueue queue) {
        this.queue = queue;
        this.queue.addHandler(PAYMENTS_TO_LOG_EVENT, this::apply);
        this.queue.addHandler(REPORT_REQ, this::getReport);
        this.queue.addHandler(ACCOUNT_TO_USER_ID_RES, this::accountToUserId);
    }

    enum ReportType {
        CUSTOMER,
        MERCHANT,
        MANAGER
    }

    private void accountToUserId(Event ev) {
        UUID customerAccountId = ev.getArgument(0, UUID.class);
        UUID merchantAccountId = ev.getArgument(1, UUID.class);
        CorrelationId correlationId = ev.getArgument(2, CorrelationId.class);
        if (!correlations.containsKey(correlationId)) {
            correlations.put(correlationId, new CompletableFuture<>());
        }
        correlations.get(correlationId).complete(new UUID[] { customerAccountId, merchantAccountId });

    }

    private void getReport(Event ev) {
        ReportType reportType = ev.getArgument(0, ReportType.class);
        UUID id = ev.getArgument(1, UUID.class);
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
        BigDecimal amount = ev.getArgument(0, BigDecimal.class);
        UUID customerToken = ev.getArgument(1, UUID.class);
        CorrelationId correlationId = ev.getArgument(2, CorrelationId.class);
        if (!correlations.containsKey(correlationId)) {
            correlations.put(correlationId, new CompletableFuture<>());
        }
        UUID[] ids = correlations.get(correlationId).join();
        UUID customerId = ids[0];
        UUID merchantId = ids[1];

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
