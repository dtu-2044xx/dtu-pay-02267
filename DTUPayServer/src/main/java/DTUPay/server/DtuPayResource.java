package DTUPay.server;

import java.util.UUID;
import java.util.concurrent.CompletionException;

import org.eclipse.microprofile.openapi.annotations.Operation;

import DTUPay.server.helpers.ErrorType;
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
            service.pay(payment.amount(), payment.customerToken(), payment.merchantId());
            return Response.status(Response.Status.OK)
                    .build();
        }  catch (CompletionException e) {
            ErrorType errorType = null; 
            String errorMessage = e.getMessage();       
            if (errorMessage.contains("TokenNotExisingException")) errorType = ErrorType.TOKEN_NOT_EXISTING;
            else if (errorMessage.contains("TokenUsedTwiceException")) errorType = ErrorType.TOKEN_USED_TWICE;
            else if (errorMessage.contains("UnknownMerchant")) errorType = ErrorType.UNKNOWN_MERCHANT;
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(errorType, e.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }

    @Path("/tokens")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Request Tokens")
    public Response requestTokens(TokenPost request) {
        try {
            return Response.status(Response.Status.OK).entity(service.requestTokens(request.customerId(), request.count())).build();
        } 
        catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
            .entity(new ErrorResponse(ErrorType.USER_HAS_ENOUGH_TOKENS, e.getMessage()))
            .type(MediaType.APPLICATION_JSON)
            .build();
        }
    }

    @Path("/reports/customers/{userId}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Fetch Reports")
    public Response requestReportCustomers(@PathParam("userId") UUID customerAccountID) {
        try {
            return Response.status(Response.Status.OK).entity(service.requestReport(ReportType.CUSTOMER, customerAccountID)).build();
        }
        catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(ErrorType.USER_HAS_ENOUGH_TOKENS, e.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }

    @Path("/reports/merchants/{userId}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Fetch Reports")
    public Response requestReportMerchants(@PathParam("userId") UUID customerAccountID) {
        try {
            return Response.status(Response.Status.OK).entity(service.requestReport(ReportType.MERCHANT, customerAccountID)).build();
        }
        catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(ErrorType.USER_HAS_ENOUGH_TOKENS, e.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }

    @Path("/reports/managers")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Fetch Reports")
    public Response requestReportManagers() { // todo: renmae
        try {
            return Response.status(Response.Status.OK).entity(service.requestReport(ReportType.MANAGER, null)).build();
        }
        catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(ErrorType.USER_HAS_ENOUGH_TOKENS, e.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }

    @Path("/customers")
    @DELETE
    @Operation(summary = "Deregisters a customer")
    public void deregisterCustomer(@PathParam("id") String id) {
        service.deregister(id);
    }

    @Path("/merchants")
    @DELETE
    @Operation(summary = "Deregisters a merchant")
    public void deregisterMerchant(@PathParam("id") String id) {
        service.deregister(id);
    }
}
