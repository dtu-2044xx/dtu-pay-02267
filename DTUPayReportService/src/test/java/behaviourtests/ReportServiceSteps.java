package behaviourtests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import messaging.Event;
import messaging.MessageQueue;
import reportService.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

import org.mockito.ArgumentCaptor;

public class ReportServiceSteps {
    private MessageQueue queue = mock(MessageQueue.class);
    private ReportService service = new ReportService(queue);
    private CorrelationId correlationId;
    private UUID merchantId;
    private UUID customerId;
    private UUID token;
    private BigDecimal amount;
    private ArrayList<String> customerLog;
    private ArrayList<String> merchantLog;
    private ArrayList<String> managerLog;

    @When("a {string} event is received with some correlation id")
    public void aEventIsReceivedWithSomeCorrelationId(String eventName) {
        if (eventName.equals("PAYMENT_REQ")) {
            this.correlationId = CorrelationId.randomId();
            this.amount = new BigDecimal(10.0);
            AmountMessage amountMessage = new AmountMessage(this.correlationId, this.amount);
            Event event = new Event(eventName, new Object[] { amountMessage });
            service.eventPolicy(event);
        } else if (eventName.equals("CustomerReportReq")) {
            this.correlationId = CorrelationId.randomId();
            StringMsg stringMsg = new StringMsg(this.correlationId, this.customerId.toString());
            Event event = new Event(eventName, new Object[] { stringMsg });
            service.getCustomerReport(event);
        } else if (eventName.equals("MerchantReportReq")) {
            this.correlationId = CorrelationId.randomId();
            System.out.println("Test");
            StringMsg stringMsg = new StringMsg(this.correlationId, this.merchantId.toString());
            Event event = new Event(eventName, new Object[]{stringMsg});
            service.getMerchantReport(event);
        }else if (eventName.equals("ManagerReportReq")) {
        this.correlationId = CorrelationId.randomId();
        StringMsg stringMsg = new StringMsg(this.correlationId, this.merchantId.toString());
        Event event = new Event(eventName, new Object[]{stringMsg});
        service.getManagerReport(event);
    }
    }
    
    @When("a {string} event is received with the same correlation id")
    public void aEventIsReceivedWithTheSameCorrelationId(String eventName) {
        if (eventName.equals("GET_USER_BANK_ACCOUNT_REQ")) {
            this.merchantId = UUID.randomUUID();
            StringMsg stringMsg = new StringMsg(this.correlationId, this.merchantId.toString());
            Event event = new Event(eventName, new Object[] { stringMsg });
            service.eventPolicy(event);
        } else if (eventName.equals("TOKEN_TO_CUSTOMER_REQ")) {
            this.token = UUID.randomUUID();
            StringMsg stringMsg = new StringMsg(this.correlationId, this.token.toString());
            Event event = new Event(eventName, new Object[] { stringMsg });
            service.eventPolicy(event);
        } else if (eventName.equals("Customer_id_from_token")) {
            this.customerId = UUID.randomUUID();
            StringMsg stringMsg = new StringMsg(this.correlationId, this.customerId.toString());
            Event event = new Event(eventName, new Object[] { stringMsg });
            service.eventPolicy(event);
        } else if (eventName.equals("Payment_successful")) {
            Event event = new Event(eventName, new Object[] { this.correlationId });
            service.eventPolicy(event);
        }
    }

    @Then("a {string} event is sent with the same correlation id")
    public void aEventIsSentWithTheSameCorrelationId(String eventName) {
        if (eventName.equals("Paymentlogged")) {
            ArgumentCaptor<Event> argument = ArgumentCaptor.forClass(Event.class);
            verify(queue, atLeastOnce()).publish(argument.capture());
            List<Event> arguments = argument.getAllValues();
            assertEquals(eventName, arguments.get(0).getType());
            CorrelationId actualCorrelationId = arguments.get(0).getArgument(0, CorrelationId.class);
            assertEquals(this.correlationId, actualCorrelationId);
        } else if (eventName.equals("ReportFetched")) {
            ArgumentCaptor<Event> argument = ArgumentCaptor.forClass(Event.class);
            verify(queue, atLeastOnce()).publish(argument.capture());
            List<Event> arguments = argument.getAllValues();
            assertEquals(eventName, arguments.get(1).getType());
            StringListMsg stringListMsg = arguments.get(1).getArgument(0, StringListMsg.class);
            CorrelationId actualCorrelationId = stringListMsg.correlationId();
            assertEquals(this.correlationId, actualCorrelationId);

            this.customerLog = stringListMsg.strings();

        } else if (eventName.equals("MerchantReportFetched")) {
            ArgumentCaptor<Event> argument = ArgumentCaptor.forClass(Event.class);
            verify(queue, atLeastOnce()).publish(argument.capture());
            List<Event> arguments = argument.getAllValues();
            assertEquals(eventName, arguments.get(1).getType());
            StringListMsg stringListMsg = arguments.get(1).getArgument(0, StringListMsg.class);
            CorrelationId actualCorrelationId = stringListMsg.correlationId();
            assertEquals(this.correlationId, actualCorrelationId);

            this.merchantLog = stringListMsg.strings();
        } else if (eventName.equals("ManagerReportFetched")) {
        ArgumentCaptor<Event> argument = ArgumentCaptor.forClass(Event.class);
        verify(queue, atLeastOnce()).publish(argument.capture());
        List<Event> arguments = argument.getAllValues();
        assertEquals(eventName, arguments.get(1).getType());
        StringListMsg stringListMsg = arguments.get(1).getArgument(0, StringListMsg.class);
        CorrelationId actualCorrelationId = stringListMsg.correlationId();
        assertEquals(this.correlationId, actualCorrelationId);

        this.managerLog = stringListMsg.strings();
    }
    }

    @Then("the report contains the correct payment details")
    public void theReportContainsTheCorrectPaymentDetails() {
        String expected = "Used token " + this.token.toString() + " to pay " + this.amount.toString() + " to merchant " + this.merchantId.toString();
        assertEquals(expected,this.customerLog.getFirst());
    }


    @And("the report contains the list of all payments made to the merchant")
    public void theReportContainsTheListOfAllPaymentsMadeToTheMerchant() {
        String expected = "Received " + this.amount.toString() + " from token " + this.token.toString();
        assertEquals(expected,this.merchantLog.getFirst());
    }

    @And("the report does not include customer details")
    public void theReportDoesNotIncludeCustomerDetails() {
        assertEquals(false, this.merchantLog.contains(customerId));
    }

    @And("the report includes payment amounts and tokens used")
    public void theReportIncludesPaymentAmountsAndTokensUsed() {
        assertEquals(true, this.merchantLog.toString().contains(this.amount.toString()));
        assertEquals(true, this.merchantLog.toString().contains(this.token.toString()));
    }

    @And("the report contains a summary of all payments")
    public void theReportContainsASummaryOfAllPayments() {
        assertEquals(true, this.managerLog.toString().contains(this.amount.toString()));
        assertEquals(true, this.managerLog.toString().contains(this.customerId.toString()));
        assertEquals(true, this.managerLog.toString().contains(this.merchantId.toString()));
        assertEquals(true, this.managerLog.toString().contains(this.token.toString()));
    }
}
