package behaviourtests;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import messaging.Event;
import messaging.MessageQueue;
import tokenService.TokenService;
import tokenService.AmountMessage;
import tokenService.CorrelationId;
import tokenService.ExceptionResponse;
import tokenService.StringListMsg;
import tokenService.StringMsg;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.UUID;

import org.mockito.ArgumentCaptor;

public class TokenServiceSteps {
    private MessageQueue queue = mock(MessageQueue.class);
    private TokenService service = new TokenService(queue);
    private ArgumentCaptor<Event> argument;
    private String customerAccountID;
    private CorrelationId correlationId;
    private int count;
    private UUID tokenToUse;
    private boolean useRandomCustomerAccountID = true;
    private String returnedAccountID;

    @Given("the desired amount of tokens to request is {int}")
    public void the_count_is(int count) {
        this.count = count;
    }

    @When("a(n) {string} event is received with some correlation id")
    public void anEventIsReceivedWithSomeCorrelationId(String eventName) {
        this.correlationId = CorrelationId.randomId();
        if (eventName.equals("TokenAmountRequested")) {
            if (this.useRandomCustomerAccountID) this.customerAccountID = UUID.randomUUID().toString();

            Event event = new Event(eventName, new Object[] {new StringMsg(this.correlationId,this.customerAccountID)});
            service.policyCustomerExist(event);

            event = new Event(eventName, new Object[] {new AmountMessage(this.correlationId, BigDecimal.valueOf(this.count))});
            service.policyRequestTokens(event);

        }

        else if (eventName.equals("TokenToCustomerRequested")) {
            String token = this.tokenToUse == null ? null : this.tokenToUse.toString();
            Event event = new Event(eventName, new Object[] {new StringMsg(this.correlationId, token)});
            service.tokenToCustomer(event);
        }
    }

    @Then("a(n) {string} event is sent with the same correlation id")
    public void theEventIsSentWithTheSameCorrelationId(String eventName) {
        if (eventName.equals("TokensCompleted")) {
            this.argument = ArgumentCaptor.forClass(Event.class);
            verify(queue, atLeastOnce()).publish(this.argument.capture());
            assertEquals(eventName, this.argument.getValue().getType());
            StringListMsg eventMsg =  this.argument.getValue().getArgument(0, StringListMsg.class);
            CorrelationId actualCorrelationId = eventMsg.correlationId();
            assertEquals(this.correlationId, actualCorrelationId);
        } else if (eventName.equals("ExceptionOcurred")) {
            this.argument = ArgumentCaptor.forClass(Event.class);
            verify(queue, atLeastOnce()).publish(this.argument.capture());
            assertEquals(eventName, this.argument.getValue().getType());
            CorrelationId actualCorrelationId = this.argument.getValue().getArgument(1, CorrelationId.class);
            assertEquals(this.correlationId, actualCorrelationId);    
        }
        else if (eventName.equals("TokenToCustomerCompleted") ) {
            this.argument = ArgumentCaptor.forClass(Event.class);
            verify(queue, atLeastOnce()).publish(this.argument.capture());
            assertEquals(eventName, this.argument.getValue().getType());
            StringMsg msg = this.argument.getValue().getArgument(0, StringMsg.class);
            CorrelationId actualCorrelationId = msg.correlationId();
            assertEquals(this.correlationId, actualCorrelationId);    
            this.returnedAccountID = msg.msg();
        } 
    }

    @Then("the event contains the created tokens")
    public void event_contains_tokens() {
        StringListMsg eventMsg = this.argument.getValue().getArgument(0, StringListMsg.class);
        ArrayList<String> tokens = eventMsg.strings();
        assertEquals(this.count, tokens.size());
        for (int i = 0; i < this.count; i++) assertTrue(tokens.get(i) != null && !"".equals(tokens.get(i).toString()));
        this.tokenToUse = UUID.fromString(tokens.get(0));
    }

    @Then("the error type is {string} and message is {string}")
    public void theErrorTypeIsAndMessageIs(String errorType, String errorMsg) {
        ExceptionResponse exceptionResponse = this.argument.getValue().getArgument(0, ExceptionResponse.class);
        assertEquals(errorType, exceptionResponse.exceptionType());
        assertEquals(errorMsg, exceptionResponse.errorMessage());
    }

    @When("the customer requesting tokens is the same as before")
    public void the_customer_requesting_them_is_the_same_as_before() {
        this.useRandomCustomerAccountID = false;
    }

    @Then("the returned account ID is not null or empty")
    public void the_returned_account_ID_is_not_null_or_empty() {
        assertTrue(this.returnedAccountID != null && !"".equals(this.returnedAccountID));
    }
}
