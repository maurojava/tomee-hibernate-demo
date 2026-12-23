package it.maurohobbyjava.tomee.hibernate.demo.resources;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Provider
@Produces(MediaType.APPLICATION_JSON)
public class ConstraintViolationExceptionMapper
        implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException ex) {
        List<String> violations = ex.getConstraintViolations().stream()
                .map(this::formatViolation)
                .sorted(Comparator.naturalOrder())
                .toList();

        ErrorResponse payload = new ErrorResponse(
                "Bad Request",
                "Errore di validazione sui dati inviati",
                Response.Status.BAD_REQUEST.getStatusCode(),
                Instant.now().toString(),
                violations
        );

        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(payload)
                .build();
    }

    private String formatViolation(ConstraintViolation<?> violation) {
        String path = violation.getPropertyPath() != null
                ? violation.getPropertyPath().toString()
                : "";
        String field = extractLeafProperty(path);
        return field.isBlank()
                ? violation.getMessage()
                : field + ": " + violation.getMessage();
    }

    private String extractLeafProperty(String path) {
        int lastDot = path.lastIndexOf('.');
        return lastDot >= 0 ? path.substring(lastDot + 1) : path;
    }

    @JsonbPropertyOrder({"error", "message", "status", "timestamp", "violations"})
    public record ErrorResponse(
            String error,
            String message,
            int status,
            String timestamp,
            List<String> violations
    ) {}
}