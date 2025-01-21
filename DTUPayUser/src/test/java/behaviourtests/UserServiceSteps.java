package behaviourtests;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import messaging.Event;
import messaging.MessageQueue;
import userService.CorrelationId;
import userService.Customer;
import userService.ExceptionResponse;
import userService.Merchant;
import userService.UserService;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.mockito.ArgumentCaptor;

public class UserServiceSteps {
    private MessageQueue queue = mock(MessageQueue.class);
    private UserService service = new UserService(queue);
    private CorrelationId correlationId;
    private String sentId;
    private ExceptionResponse sentExResp;

    @When("a {string} event is received with some correlation id")
    public void aEventIsReceivedWithSomeCorrelationId(String eventName) {
        if (eventName.equals("CustomerRegistrationRequested")) {
            Customer customer = new Customer();
            customer.setBankAccountID("1234");
            assertNull(customer.getId());
            correlationId = CorrelationId.randomId();
            Event event = new Event(eventName, new Object[] { customer, correlationId });
            service.policyRegisterCustomer(event);
        } else {
            Merchant merchant = new Merchant();
            merchant.setBankAccountID("1234");
            assertNull(merchant.getId());
            correlationId = CorrelationId.randomId();
            Event event = new Event(eventName, new Object[] { merchant, correlationId });
            service.policyRegisterMerchant(event);
        }
    }

    @Then("the {string} event is sent with the same correlation id")
    public void theEventIsSentWithTheSameCorrelationId(String eventName) {
        ArgumentCaptor<Event> argument = ArgumentCaptor.forClass(Event.class);
        verify(queue).publish(argument.capture());
        assertEquals(eventName, argument.getValue().getType());
        CorrelationId actualCorrelationId = argument.getValue().getArgument(1, CorrelationId.class);
        assertEquals(correlationId, actualCorrelationId);
        sentId = argument.getValue().getArgument(0, String.class);
    }

    @Then("the sent id is neither null or an empty string")
    public void theSentIdIsNeitherNullOrAnEmptyString() {
        assertNotNull(sentId);
        assertNotEquals("", sentId);
    }

    @Then("a {string} event is sent with the same correlation id")
    public void aEventIsSentWithTheSameCorrelationId(String eventName) {
        ArgumentCaptor<Event> argument = ArgumentCaptor.forClass(Event.class);
        verify(queue, times(2)).publish(argument.capture());
        assertEquals(eventName, argument.getValue().getType());
        CorrelationId actualCorrelationId = argument.getValue().getArgument(1, CorrelationId.class);
        assertEquals(correlationId, actualCorrelationId);
        sentExResp = argument.getValue().getArgument(0, ExceptionResponse.class);
    }
    
    @Then("the error type is {string} and message is {string}")
    public void theErrorTypeIsAndMessageIs(String errorType, String errorMsg) {
        assertEquals(errorType, sentExResp.exceptionType());
        assertEquals(errorMsg, sentExResp.errorMessage());
    }
}
