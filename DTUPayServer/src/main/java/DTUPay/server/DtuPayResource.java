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
    @Produces(MediaType.TEXT_PLAIN)
    public String register(Customer customer) {
        return service.register(customer);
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
    public Response pay(Payment payment) {
        service.pay(payment.amount(), payment.customerToken(), payment.merchantAccountId());
        return Response.status(Response.Status.OK).build();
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
