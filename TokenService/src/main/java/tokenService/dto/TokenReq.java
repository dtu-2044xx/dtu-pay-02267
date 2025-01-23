package tokenService.dto;

public class TokenReq {
    public Integer count;
    public String customerID;
    public Boolean isCustomerRegistered;

    public boolean isReady() {
        return (count != null && customerID != null && isCustomerRegistered != null);
    }
}
