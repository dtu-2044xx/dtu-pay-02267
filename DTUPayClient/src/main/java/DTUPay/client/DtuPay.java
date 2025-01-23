package DTUPay.client;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.UUID;

import DTUPay.client.exceptions.InvalidFetchReportException;
import DTUPay.client.exceptions.InvalidRegistrationException;
import DTUPay.client.exceptions.TokenNotExistingException;
import DTUPay.client.exceptions.TokenUsedTwiceException;
import DTUPay.client.exceptions.UnknownIDException;
import DTUPay.client.exceptions.UnknownMerchantException;
import DTUPay.client.exceptions.UserHasEnoughTokensException;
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

    public ArrayList<String> getReportMerchant(Merchant user) {
        Response response = target.path("/dtu-pay/reports/merchants/" + user.getId()).request().get();
        if(response.getStatus() == Response.Status.BAD_REQUEST.getStatusCode()) {
            throw new InvalidFetchReportException(response.readEntity(ErrorResponse.class).message());
        }
        return response.readEntity(new GenericType<ArrayList<String>>(){});
    }

    public ArrayList<String> getReportCustomer(Customer user) {
        Response response = target.path("/dtu-pay/reports/customers/" + user.getId()).request().get();
        if(response.getStatus() == Response.Status.BAD_REQUEST.getStatusCode()) {
            throw new InvalidFetchReportException(response.readEntity(ErrorResponse.class).message());
        }
        return response.readEntity(new GenericType<ArrayList<String>>(){});
    }

    public ArrayList<String> getReportManager() {
        Response response = target.path("/dtu-pay/reports/managers").request().get();
        if(response.getStatus() == Response.Status.BAD_REQUEST.getStatusCode()) {
            throw new InvalidFetchReportException(response.readEntity(ErrorResponse.class).message());
        }
        return response.readEntity(new GenericType<ArrayList<String>>(){});
    }

    public String register(Customer customer) {
        Response response = target.path("/dtu-pay/customers").request()
                .post(Entity.entity(customer, MediaType.APPLICATION_JSON));
        if (response.getStatus() == Response.Status.BAD_REQUEST.getStatusCode()) {
            throw new InvalidRegistrationException(response.readEntity(ErrorResponse.class).message());
        }
        return response.readEntity(String.class);
    }

    public String register(Merchant merchant) {
        Response response = target.path("/dtu-pay/merchants").request()
                .post(Entity.entity(merchant, MediaType.APPLICATION_JSON));
        if (response.getStatus() == Response.Status.BAD_REQUEST.getStatusCode()) {
            throw new InvalidRegistrationException(response.readEntity(ErrorResponse.class).message());
        }

        return response.readEntity(String.class);
    }

    public void pay(BigDecimal amount, UUID customerToken, String merchantId) {
        Payment payment = new Payment(amount, customerToken, merchantId);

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

    public void deregister(Customer customer) {
        target.path("/dtu-pay/reports/customers/" + customer.getId().toString()).request().delete();
    }

    public void deregister(Merchant merchant) {
        target.path("/dtu-pay/reports/merchants/" + merchant.getId().toString()).request().delete();
    }

    public ArrayList<UUID> requestTokens(UUID customerID, int count) {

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
