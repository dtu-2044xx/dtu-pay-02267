package DTUPay.client;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.UUID;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

public class DtuPay {

    private Client client = ClientBuilder.newClient();
    private WebTarget target = client.target("http://localhost:8080");

    public DtuPay() {}

    public ArrayList<PaymentMerchant> getReportMerchant(Merchant user) throws InvalidFetchReportException{
        Response response = target.path("/dtu-pay/reports/merchants/" + user.getId()).request().get();
        if(response.getStatus() == Response.Status.BAD_REQUEST.getStatusCode()) {
            throw new InvalidFetchReportException(response.readEntity(ErrorResponse.class).message());
        }
        return response.readEntity(new GenericType<ArrayList<PaymentMerchant>>(){});
    }

    public ArrayList<PaymentCustomer> getReportCustomer(Customer user) throws InvalidFetchReportException{
        Response response = target.path("/dtu-pay/reports/customers/" + user.getId()).request().get();
        System.out.println(response.getStatus());
        if(response.getStatus() == Response.Status.BAD_REQUEST.getStatusCode()) {
            throw new InvalidFetchReportException(response.readEntity(ErrorResponse.class).message());
        }
        return response.readEntity(new GenericType<ArrayList<PaymentCustomer>>(){});
    }

    public ArrayList<PaymentManager> getReportManager() throws InvalidFetchReportException{
        Response response = target.path("/dtu-pay/reports/managers").request().get();
        System.out.println(response.getStatus());
        if(response.getStatus() == Response.Status.BAD_REQUEST.getStatusCode()) {
            throw new InvalidFetchReportException(response.readEntity(ErrorResponse.class).message());
        }
        return response.readEntity(new GenericType<ArrayList<PaymentManager>>(){});
    }

    public String register(Customer customer) throws InvalidRegistrationException {
        Response response = target.path("/dtu-pay/customers").request()
                .post(Entity.entity(customer, MediaType.APPLICATION_JSON));
        if (response.getStatus() == Response.Status.BAD_REQUEST.getStatusCode()) {
            throw new InvalidRegistrationException(response.readEntity(ErrorResponse.class).message());
        }
        return response.readEntity(String.class);
    }

    public String register(Merchant merchant) throws InvalidRegistrationException {
        Response response = target.path("/dtu-pay/merchants").request()
                .post(Entity.entity(merchant, MediaType.APPLICATION_JSON));
        if (response.getStatus() == Response.Status.BAD_REQUEST.getStatusCode()) {
            throw new InvalidRegistrationException(response.readEntity(ErrorResponse.class).message());
        }

        return response.readEntity(String.class);
    }

    public void pay(BigDecimal amount, UUID customerToken, String merchantAccountID) throws UnknownIDException, TokenNotExistingException, TokenUsedTwiceException, UnknownMerchantException {
        Payment payment = new Payment(amount, customerToken, merchantAccountID);

        Response response = target.path("/dtu-pay/payments").request()
                .post(Entity.entity(payment, MediaType.APPLICATION_JSON));
        
        if (response.getStatus() == Response.Status.BAD_REQUEST.getStatusCode()) {
            ErrorResponse error = response.readEntity(ErrorResponse.class);
            switch (error.errorType()) {
                case UNKNOWN_ID:
                    throw new UnknownIDException(error.message());
                case TOKEN_NOT_EXISTING:
                    throw new TokenNotExistingException(error.message());
                case TOKEN_USED_TWICE:
                    throw new TokenUsedTwiceException(error.message());
                case UNKNOWN_MERCHANT:
                    throw new UnknownMerchantException(error.message());
                default:
                    throw new UnknownIDException("Unknown error occurred");
            }
        }
    }

    public void unregister(Customer customer) {
        target.path("/dtu-pay/reports/customers/" + customer.getId().toString()).request().delete();
    }

    public void unregister(Merchant merchant) {
        target.path("/dtu-pay/reports/merchants/" + merchant.getId().toString()).request().delete();
    }

    public ArrayList<UUID> requestTokens(UUID customerID, int count) throws UserHasEnoughTokensException {

        TokenPost tokenPost = new TokenPost(customerID.toString(), count);
        Response response = target.path("/dtu-pay/tokens")
        .request()
        .post(Entity.entity(tokenPost, MediaType.APPLICATION_JSON));

        if (response.getStatus() == Response.Status.BAD_REQUEST.getStatusCode()) {
            throw new UserHasEnoughTokensException(response.readEntity(ErrorResponse.class).message());
        }

        return response.readEntity(new GenericType<ArrayList<UUID>>(){});
    }
}
