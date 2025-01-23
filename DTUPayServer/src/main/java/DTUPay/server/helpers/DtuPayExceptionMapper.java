package DTUPay.server.helpers;

import DTUPay.server.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class DtuPayExceptionMapper implements ExceptionMapper<DtuPayBaseException> {
    @Override
    public Response toResponse(DtuPayBaseException ex) {
        ErrorResponse err = new ErrorResponse(ex.errorType(), ex.getMessage());
        return Response
                .status(Response.Status.BAD_REQUEST)
                .entity(err)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}