package behaviourtests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.mockito.ArgumentCaptor;

import dtu.ws.fastmoney.BankService;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import messaging.Event;
import messaging.MessageQueue;
import paymentService.AmountMessage;
import paymentService.CorrelationId;
import paymentService.PaymentService;
import paymentService.StringMsg;

public class PayServiceSteps {
    private MessageQueue queue = mock(MessageQueue.class);
    private BankService bank = mock(BankService.class);
    private PaymentService service = new PaymentService(queue, bank);
    private CorrelationId receivedCorrelationId;

    @When("a {string} event is received with some correlation id")
    public void aEventIsReceivedWithSomeCorrelationId(String eventName) {
        receivedCorrelationId = CorrelationId.randomId();
        if (eventName.equals("PaymentRequested")) {
            Event event = new Event(eventName,
                    new Object[] { new AmountMessage(receivedCorrelationId, BigDecimal.valueOf(1.0)) });
            service.eventPolicy(event);
        }
    }

    @When("a {string} event is received with the same correlation id")
    public void aEventIsReceivedWithTheSameCorrelationId(String eventName) {
        if (eventName.equals("CustomerBankAccountRetrieved")) {
            Event event = new Event(eventName, new Object[] { new StringMsg(receivedCorrelationId, "customerAccountId")});
            service.eventPolicy(event);
        } else if (eventName.equals("UserBankAccountRetrieved")) {
            Event event = new Event(eventName, new Object[] { new StringMsg(receivedCorrelationId, "merchantAccountId")});
            service.eventPolicy(event);
        }
    }

    @Then("a {string} event is sent with the same correlation id")
    public void aEventIsSentWithTheSameCorrelationId(String eventName) {
        ArgumentCaptor<Event> argument = ArgumentCaptor.forClass(Event.class);
        verify(queue, atLeast(1)).publish(argument.capture());
        List<Event> arguments = argument.getAllValues();
        assertEquals(eventName, arguments.get(0).getType());
        CorrelationId sentCorrelationId = arguments.get(0).getArgument(0, CorrelationId.class);
        assertEquals(receivedCorrelationId, sentCorrelationId);
    }
}
