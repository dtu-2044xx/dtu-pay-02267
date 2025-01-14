package DTUPay.server;

import java.util.ArrayList;

import dtu.ws.fastmoney.BankServiceException_Exception;
import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/dtu-pay")
public class DtuPayResource {

    @Singleton
    private DtuPayService service = new DtuPayService();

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
    public Response pay(Payment payment) throws BankServiceException_Exception {
        try {
            service.pay(payment.amount(), payment.customerAccountId(), payment.merchantAccountId());
            return Response.status(Response.Status.OK)
                    .build();
        } catch (UnknownIDException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .type(MediaType.TEXT_PLAIN)
                    .build();
        }
    }

    @Path("/payments")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public ArrayList<Payment> getListOfPayments() {
        return service.getListOfPayments();
    }

    @DELETE
    public void unregister(@PathParam("id") String id) {
        service.unregister(id);
    }

}
