package DTUPay.server;

import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.CompletionException;

import org.eclipse.microprofile.openapi.annotations.Operation;

import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import messaging.implementations.RabbitMqQueue;

@Path("/dtu-pay")
public class DtuPayResource {

    @Singleton
    private DtuPayService service = new DtuPayService(new RabbitMqQueue("rabbitMq"));

    @Path("/customers")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Registers a customer")
    public Response register(Customer customer) {

        try{
            return Response.status(Response.Status.OK)
            .entity(service.register(customer))
            .type(MediaType.TEXT_PLAIN)
            .build();
        }catch(Exception e){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity(new ErrorResponse(ErrorType.INVALID_REGISTRATION, e.getMessage()))
            .type(MediaType.APPLICATION_JSON)
            .build();
        }
    }

    @Path("/merchants")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Registers a merchant")
    public Response register(Merchant merchant) {
        try{
            return Response.status(Response.Status.OK)
            .entity(service.register(merchant))
            .type(MediaType.TEXT_PLAIN)
            .build();
        }catch(Exception e){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity(new ErrorResponse(ErrorType.INVALID_REGISTRATION, e.getMessage()))
            .type(MediaType.APPLICATION_JSON)
            .build();
        }
    }

    @Path("/payments")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Makes a payment")
    public Response pay(Payment payment) {
        try {
            service.pay(payment.amount(), payment.customerToken(), payment.merchantAccountId());
            return Response.status(Response.Status.OK)
                    .build();
        }  catch (CompletionException e) {
            ErrorType errorType = null; 
            String errorMessage = e.getMessage();       
            if (errorMessage.contains("TokenNotExisingException")) errorType = ErrorType.TOKEN_NOT_EXISTING;
            else if (errorMessage.contains("TokenUsedTwiceException")) errorType = ErrorType.TOKEN_USED_TWICE;
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(errorType, e.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }

    @Path("/tokens/{customerAccountID}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Request Tokens")
    public ArrayList<UUID> requestTokens(@PathParam("customerAccountID") String customerAccountID, @QueryParam("count") int count) {
        return service.requestTokens(customerAccountID, count);
    }

    @DELETE
    @Operation(summary = "Unregisters a user")
    public void unregister(@PathParam("id") String id) {
        service.unregister(id);
    }
}
