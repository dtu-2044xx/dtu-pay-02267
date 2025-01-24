// The author of each scenario wrote the necessary implementation for their steps.
package behaviourtests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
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
import reportService.dto.AmountMsg;
import reportService.dto.CorrelationId;
import reportService.dto.StringListMsg;
import reportService.dto.StringMsg;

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
    private ArrayList<String> report;

    @When("a {string} event is received with some correlation id")
    public void aEventIsReceivedWithSomeCorrelationId(String eventName) {
        this.correlationId = CorrelationId.randomId();
        switch (eventName) {
            case "Pay.PaymentRequested.Logged": {
                this.amount = new BigDecimal(10.0);
                AmountMsg amountMessage = new AmountMsg(this.correlationId, this.amount);
                Event event = new Event(eventName, amountMessage);
                service.eventPolicy(event);
                break;
            }
            case "CustomerReportReq": {
                StringMsg stringMsg = new StringMsg(this.correlationId, this.customerId.toString());
                Event event = new Event(eventName, stringMsg);
                service.getCustomerReport(event);
                break;
            }
            case "MerchantReportReq": {
                StringMsg stringMsg = new StringMsg(this.correlationId, this.merchantId.toString());
                Event event = new Event(eventName, stringMsg);
                service.getMerchantReport(event);
                break;
            }
            case "ManagerReportReq": {
                StringMsg stringMsg = new StringMsg(this.correlationId, null);
                Event event = new Event(eventName, stringMsg);
                service.getManagerReport(event);
                break;
            }
        }
    }

    @When("a {string} event is received with the same correlation id")
    public void aEventIsReceivedWithTheSameCorrelationId(String eventName) {
        switch (eventName) {
            case "GetMerchantBankAccountRequested.Logged": {
                this.merchantId = UUID.randomUUID();
                StringMsg stringMsg = new StringMsg(this.correlationId, this.merchantId.toString());
                Event event = new Event(eventName, stringMsg);
                service.eventPolicy(event);
                break;
            }
            case "TokenToCustomerRequested.Logged": {
                this.token = UUID.randomUUID();
                StringMsg stringMsg = new StringMsg(this.correlationId, this.token.toString());
                Event event = new Event(eventName, stringMsg);
                service.eventPolicy(event);
                break;
            }
            case "TokenToCustomerCompleted.Logged": {
                this.customerId = UUID.randomUUID();
                StringMsg stringMsg = new StringMsg(this.correlationId, this.customerId.toString());
                Event event = new Event(eventName, stringMsg);
                service.eventPolicy(event);
                break;
            }
            case "PaymentCompleted.Logged": {
                Event event = new Event(eventName, this.correlationId);
                service.eventPolicy(event);
            }
        }
    }

    @Then("a {string} event is sent with the same correlation id")
    public void aEventIsSentWithTheSameCorrelationId(String eventName) {
        ArgumentCaptor<Event> argument = ArgumentCaptor.forClass(Event.class);
        verify(queue, atLeastOnce()).publish(argument.capture());
        List<Event> arguments = argument.getAllValues();
        if (eventName.equals("Paymentlogged")) {
            assertEquals(eventName, arguments.get(0).getType());
            CorrelationId actualCorrelationId = arguments.get(0).getArgument(0, CorrelationId.class);
            assertEquals(this.correlationId, actualCorrelationId);
        } else if (eventName.equals("ReportFetched")) {
            assertEquals(eventName, arguments.get(1).getType());
            StringListMsg stringListMsg = arguments.get(1).getArgument(0, StringListMsg.class);
            CorrelationId actualCorrelationId = stringListMsg.correlationId();
            assertEquals(this.correlationId, actualCorrelationId);
            this.report = stringListMsg.strings();
        }
    }

    @Then("the report contains the correct payment details")
    public void theReportContainsTheCorrectPaymentDetails() {
        String expected = "Used token " + this.token.toString() + " to pay " + this.amount.toString() + " to merchant " + this.merchantId.toString();
        assertEquals(expected, this.report.getFirst());
    }

    @And("the report contains the list of all payments made to the merchant")
    public void theReportContainsTheListOfAllPaymentsMadeToTheMerchant() {
        String expected = "Received " + this.amount.toString() + " from token " + this.token.toString();
        assertEquals(expected, this.report.getFirst());
    }

    @And("the report does not include customer details")
    public void theReportDoesNotIncludeCustomerDetails() {
        assertFalse(this.report.contains(customerId.toString()));
    }

    @And("the report includes payment amounts and tokens used")
    public void theReportIncludesPaymentAmountsAndTokensUsed() {
        assertTrue(this.report.toString().contains(this.amount.toString()));
        assertTrue(this.report.toString().contains(this.token.toString()));
    }

    @And("the report contains a summary of all payments")
    public void theReportContainsASummaryOfAllPayments() {
        assertTrue(this.report.toString().contains(this.amount.toString()));
        assertTrue(this.report.toString().contains(this.customerId.toString()));
        assertTrue(this.report.toString().contains(this.merchantId.toString()));
        assertTrue(this.report.toString().contains(this.token.toString()));
    }
}
