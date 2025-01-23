package DTUPay.server.helpers;

import DTUPay.server.dto.ExceptionResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;


/**
    @author Miklos (s240069)
*/ 
@Provider
public class DtuPayExceptionMapper implements ExceptionMapper<DtuPayBaseException> {
    @Override
    public Response toResponse(DtuPayBaseException ex) {
        ExceptionResponse exception = new ExceptionResponse(ex.errorType(), ex.getMessage());
        return Response
            .status(Response.Status.BAD_REQUEST)
            .entity(exception)
            .type(MediaType.APPLICATION_JSON)
            .build();
    }
}