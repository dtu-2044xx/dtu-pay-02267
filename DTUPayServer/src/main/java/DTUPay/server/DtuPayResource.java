package DTUPay.server;

import java.util.ArrayList;
import java.util.UUID;

import dtu.ws.fastmoney.BankServiceException_Exception;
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
    public Response register(Customer customer) {

        try{
            return Response.status(Response.Status.OK)
            .entity(service.register(customer))
            .type(MediaType.TEXT_PLAIN)
            .build();
        }catch(Exception e){
            return Response.status(Response.Status.BAD_REQUEST)
            .entity(e.getMessage())
            .type(MediaType.TEXT_PLAIN)
            .build();
        }
    }

    @Path("/merchants")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.TEXT_PLAIN)
    public String register(Merchant merchant) {
        return service.register(merchant);
    }

    @Path("/payments")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response pay(Payment payment) throws BankServiceException_Exception {
        try {
            service.pay(payment.amount(), payment.customerToken(), payment.merchantAccountId());
            return Response.status(Response.Status.OK)
                    .build();
        } catch (UnknownIDException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(ErrorType.UNKNOWN_ID, e.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        } catch (TokenUsedTwiceException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(ErrorType.TOKEN_USED_TWICE, e.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
        catch (TokenNotExisingException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(ErrorType.TOKEN_NOT_EXISTING, e.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }

    @Path("/tokens/{customerAccountID}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public ArrayList<UUID> requestTokens(@PathParam("customerAccountID") String customerAccountID, @QueryParam("count") int count) {
        return service.requestTokens(customerAccountID, count);
    }

    @DELETE
    public void unregister(@PathParam("id") String id) {
        service.unregister(id);
    }
}
