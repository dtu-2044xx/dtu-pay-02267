// The author of each scenario wrote the necessary implementation for their steps.
package behaviourtests;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import messaging.Event;
import messaging.MessageQueue;
import tokenService.TokenService;
import tokenService.dto.AmountMsg;
import tokenService.dto.CorrelationId;
import tokenService.dto.ExceptionResponse;
import tokenService.dto.StringListMsg;
import tokenService.dto.StringMsg;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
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
    public void the_desired_amount_of_tokens_to_request_is(int count) {
        this.count = count;
    }

    @When("a(n) {string} event is received with some correlation id")
    public void an_event_is_received_with_some_correlation_id(String eventName) {
        this.correlationId = CorrelationId.randomId();
        if (eventName.equals("TokenAmountRequested")) {
            if (this.useRandomCustomerAccountID) this.customerAccountID = UUID.randomUUID().toString();
            Event event = new Event(eventName, new StringMsg(this.correlationId, this.customerAccountID));
            service.policyCustomerExist(event);

            event = new Event(eventName, new AmountMsg(this.correlationId, BigDecimal.valueOf(this.count)));
            service.policyRequestTokens(event);
        } else if (eventName.contains("TokenToCustomerRequested")) {
            String token = this.tokenToUse == null ? null : this.tokenToUse.toString();
            Event event = new Event(eventName, new StringMsg(this.correlationId, token));
            service.tokenToCustomer(event);
        }
    }

    @Then("a(n) {string} event is sent with the same correlation id")
    public void an_event_is_sent_with_the_same_correlation_id(String eventName) {
        this.argument = ArgumentCaptor.forClass(Event.class);
        verify(queue, atLeastOnce()).publish(this.argument.capture());
        assertEquals(eventName, this.argument.getValue().getType());
        CorrelationId actualCorrelationId = null;
        if (eventName.equals("TokensCompleted"))
            actualCorrelationId = this.argument.getValue().getArgument(0, StringListMsg.class).correlationId();
        else if (eventName.equals("ExceptionOcurred"))
            actualCorrelationId = this.argument.getValue().getArgument(1, CorrelationId.class);
        else if (eventName.equals("TokenToCustomerCompleted.Logged")) {
            StringMsg msg = this.argument.getValue().getArgument(0, StringMsg.class);
            actualCorrelationId = msg.correlationId();
            this.returnedAccountID = msg.msg();
        }
        assertEquals(this.correlationId, actualCorrelationId);
    }

    @Then("the event contains the created tokens")
    public void the_event_contains_tokens() {
        StringListMsg eventMsg = this.argument.getValue().getArgument(0, StringListMsg.class);
        ArrayList<String> tokens = eventMsg.strings();
        assertEquals(this.count, tokens.size());
        for (int i = 0; i < this.count; i++) {
            assertNotNull(tokens.get(i));
            assertNotEquals("", tokens.get(i));
        }
        this.tokenToUse = UUID.fromString(tokens.get(0));
    }

    @Then("the error type is {string} and message is {string}")
    public void the_error_type_is_and_message_is(String errorType, String errorMsg) {
        ExceptionResponse exceptionResponse = this.argument.getValue().getArgument(0, ExceptionResponse.class);
        assertEquals(errorType, exceptionResponse.exceptionType().toString());
        assertEquals(errorMsg, exceptionResponse.errorMessage());
    }

    @When("the customer requesting tokens is the same as before")
    public void the_customer_requesting_tokens_is_the_same_as_before() {
        this.useRandomCustomerAccountID = false;
    }

    @Then("the returned account ID is not null or empty")
    public void the_returned_account_ID_is_not_null_or_empty() {
        assertNotNull(this.returnedAccountID);
        assertNotEquals("", this.returnedAccountID);
    }
}
