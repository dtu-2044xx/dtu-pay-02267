package DTUPay.server;

import java.util.UUID;

import org.eclipse.microprofile.openapi.annotations.Operation;

import DTUPay.server.dto.Customer;
import DTUPay.server.dto.Merchant;
import DTUPay.server.dto.Payment;
import DTUPay.server.dto.TokenPost;
import DTUPay.server.helpers.ReportType;
import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import messaging.implementations.RabbitMqQueue;

@Path("/dtu-pay")
public class DtuPayResource {

    @Singleton
    private DtuPayService service = new DtuPayService(new RabbitMqQueue("rabbitMq"));

    /**
       @author Miklos (s240069)
    */ 
    @Path("/customers")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Registers a customer")
    public Response register(Customer customer) {
        return Response.status(Response.Status.OK)
            .entity(service.register(customer))
            .type(MediaType.TEXT_PLAIN)
            .build();
    }

    /**
        @author Miklos (s240069)
    */ 
    @Path("/merchants")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Registers a merchant")
    public Response register(Merchant merchant) {
        return Response.status(Response.Status.OK)
        .entity(service.register(merchant))
        .type(MediaType.TEXT_PLAIN)
        .build();
    }
    
    /**
        @author Peter (s204484)
    */ 
    @Path("/payments")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Makes a payment")
    public Response pay(Payment payment) {
        service.pay(payment.amount(), payment.customerToken(), payment.merchantId());
        return Response.status(Response.Status.OK)
                .build();
    }

    /**
		@author Mathias (s204480)
	*/ 
    @Path("/tokens")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Request Tokens")
    public Response requestTokens(TokenPost request) {
        return Response.status(Response.Status.OK).entity(service.requestTokens(request.customerId(), request.count())).build();
    }

    /**
		@author Jakup (s240364)
	*/
    @Path("/reports/customers/{userId}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Fetch Reports")
    public Response requestReportCustomers(@PathParam("userId") UUID customerAccountID) {
        return Response.status(Response.Status.OK).entity(service.requestReport(ReportType.CUSTOMER, customerAccountID)).build();
    }
    
    /**
        @author Jakup (s240364)
    */
    @Path("/reports/merchants/{userId}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Fetch Reports")
    public Response requestReportMerchants(@PathParam("userId") UUID customerAccountID) {
        return Response.status(Response.Status.OK).entity(service.requestReport(ReportType.MERCHANT, customerAccountID)).build();
    }
    
    /**
        @author Gustav (s204490)
    */
    @Path("/reports/managers")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Fetch Reports")
    public Response requestReportManagers() { // todo: renmae
        return Response.status(Response.Status.OK).entity(service.requestReport(ReportType.MANAGER, null)).build();
    }
    
    /**
       @author Steven (s243874)
    */
    @Path("/customers")
    @DELETE
    @Operation(summary = "Deregisters a customer")
    public void deregisterCustomer(@PathParam("id") String id) {
        service.deregister(id);
    }
    
    /**
       @author Steven (s243874)
    */
    @Path("/merchants")
    @DELETE
    @Operation(summary = "Deregisters a merchant")
    public void deregisterMerchant(@PathParam("id") String id) {
        service.deregister(id);
    }
}
