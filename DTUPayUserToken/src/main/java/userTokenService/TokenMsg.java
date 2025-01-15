package userTokenService;

import java.io.Serializable;
import java.util.UUID;

import lombok.Data;

@Data
public class TokenMsg implements Serializable{
    private static final long serialVersionUID = 9023333988374808320L;
    public UUID one;
    public UUID two;
    public UUID three;
    public UUID four;
    public UUID five;
}
