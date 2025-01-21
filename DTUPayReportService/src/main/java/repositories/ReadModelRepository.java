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
import reportService.*;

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
        CorrelationId correlationId = ev.getArgument(0, CorrelationId.class);
        ReportType reportType = ev.getArgument(1, ReportType.class);
        UUID id = ev.getArgument(2, UUID.class);
        Object[] messageContent = new Object[] {};

        if (!correlations.containsKey(correlationId)) {
            correlations.put(correlationId, new CompletableFuture<>());
        }

        switch (reportType) {

            case CUSTOMER:
                System.out.println(paymentCustomers.get(id));
                messageContent = new Object[] {correlationId, new PaymentMessage<PaymentCustomer>(paymentCustomers.get(id)) };

                break;
            case MERCHANT:
                System.out.println(paymentMerchants.get(id));
                messageContent = new Object[] {correlationId, new PaymentMessage<PaymentMerchant>(paymentMerchants.get(id)) };
                break;
            case MANAGER:

                messageContent = new Object[] {correlationId, new PaymentMessage<PaymentManager>(paymentManagers) };
                break;
        }

        System.out.println(reportType);
        System.out.println(messageContent.length);
        System.out.println(messageContent);
        Event event = new Event(REPORT_RES, messageContent);
        System.out.println(event);
        queue.publish(event);
        //correlations.get(correlationId).join();
        correlations.get(correlationId).complete(new UUID[] { id });

    }

    private void apply(Event ev) {
        BigDecimal amount = ev.getArgument(0, BigDecimal.class);
        UUID customerToken = ev.getArgument(1, UUID.class);
        CorrelationId correlationId = ev.getArgument(2, CorrelationId.class);

        if (!correlations.containsKey(correlationId)) {
            correlations.put(correlationId, new CompletableFuture<>());
        }
        System.out.println(correlations.get(correlationId));
        UUID[] ids = correlations.get(correlationId).join();
        UUID customerId = ids[0];
        UUID merchantId = ids[1];

        ArrayList<PaymentCustomer> paymentByCustomer = paymentCustomers.getOrDefault(customerId,
                new ArrayList<PaymentCustomer>());
        paymentByCustomer.add(new PaymentCustomer(amount, customerToken, merchantId));
        paymentCustomers.put(customerId, paymentByCustomer);

        System.out.println("Payment by customer: " + paymentByCustomer);
        ArrayList<PaymentMerchant> paymentByMerchant = paymentMerchants.getOrDefault(merchantId,
                new ArrayList<PaymentMerchant>());
        paymentByMerchant.add(new PaymentMerchant(amount, customerToken));
        paymentMerchants.put(merchantId, paymentByMerchant);
        System.out.println("Payment by merchant: " + paymentByMerchant);

        PaymentManager paymentByManager = new PaymentManager(amount, customerToken, merchantId, customerId);
        paymentManagers.add(paymentByManager);
        System.out.println("Payment by manager: " + paymentByManager);
        //correlations.get(correlationId).complete(new UUID[] { customerId, merchantId });
        correlations.get(correlationId).join();

    }
}
