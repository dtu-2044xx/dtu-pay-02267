package behaviourtests;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import messaging.Event;
import messaging.MessageQueue;
import userService.CorrelationId;
import userService.Customer;
import userService.Merchant;
import userService.UserService;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.mockito.ArgumentCaptor;

public class UserServiceSteps {
    MessageQueue queue = mock(MessageQueue.class);
    UserService service = new UserService(queue);
    private CorrelationId correlationId;

    @When("a {string} event is received with some correlation id")
    public void aEventIsReceivedWithSomeCorrelationId(String eventName) {
        if (eventName.equals("CustomerRegistrationRequested")) {
            Customer customer = new Customer();
            assertNull(customer.getId());
            correlationId = CorrelationId.randomId();
            Event event = new Event(eventName, new Object[]{customer, correlationId});
            service.policyRegisterCustomer(event);
        } else {
            Merchant merchant = new Merchant();
            assertNull(merchant.getId());
            correlationId = CorrelationId.randomId();
            Event event = new Event(eventName, new Object[]{merchant, correlationId});
            service.policyRegisterMerchant(event);
        }
    }

    @Then("the {string} event is sent with the same correlation id")
    public void theEventIsSentWithTheSameCorrelationId(String eventName) {
        ArgumentCaptor<Event> argument = ArgumentCaptor.forClass(Event.class);
        verify(queue).publish(argument.capture());
        assertEquals(eventName, argument.getValue().getType());
        String id = argument.getValue().getArgument(0, String.class);
        assertNotNull(id);
        assertNotEquals("", id);
        CorrelationId actualCorrelationId = argument.getValue().getArgument(1, CorrelationId.class);
        assertEquals(correlationId, actualCorrelationId);
    }
}
