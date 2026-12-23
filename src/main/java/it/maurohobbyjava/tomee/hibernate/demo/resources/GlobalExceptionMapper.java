 package it.maurohobbyjava.tomee.hibernate.demo.resources;

import it.maurohobbyjava.tomee.hibernate.demo.exception.DatiPersonaNonValidiException;
import it.maurohobbyjava.tomee.hibernate.demo.exception.PersonaNotFoundException;
import jakarta.json.bind.JsonbException;
import jakarta.json.stream.JsonParsingException;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.RollbackException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable ex) {
        ConstraintViolationException cve = findCause(ex, ConstraintViolationException.class);
        if (cve != null) {
            List<ApiErrorResponse.FieldViolation> violations = cve.getConstraintViolations()
                    .stream()
                    .map(this::toViolation)
                    .sorted(Comparator.comparing(ApiErrorResponse.FieldViolation::campo))
                    .toList();
            return json(Response.Status.BAD_REQUEST, ApiErrorResponse.validation(violations));
        }

        PersonaNotFoundException pnf = findCause(ex, PersonaNotFoundException.class);
        if (pnf != null) {
            return json(Response.Status.NOT_FOUND,
                    ApiErrorResponse.of(404, "Not Found", pnf.getMessage()));
        }

        NotFoundException nfe = findCause(ex, NotFoundException.class);
        if (nfe != null) {
            return json(Response.Status.NOT_FOUND,
                    ApiErrorResponse.of(404, "Not Found", nfe.getMessage()));
        }

        DatiPersonaNonValidiException invalid = findCause(ex, DatiPersonaNonValidiException.class);
        if (invalid != null) {
            return json(Response.Status.BAD_REQUEST,
                    ApiErrorResponse.of(400, "Bad Request", invalid.getMessage()));
        }

        JsonParsingException jpe = findCause(ex, JsonParsingException.class);
        JsonbException jbe = findCause(ex, JsonbException.class);
        if (jpe != null || jbe != null) {
            Throwable src = jpe != null ? jpe : jbe;
            LOG.log(Level.FINE, "Payload JSON non valido o troncato", src);

            String detail = sanitizeJsonDetail(src);
            ApiErrorResponse body = new ApiErrorResponse(
                    400,
                    "Malformed JSON",
                    "Payload JSON non valido o troncato",
                    Instant.now(),
                    List.of(new ApiErrorResponse.FieldViolation("payload", detail))
            );
            return json(Response.Status.BAD_REQUEST, body);
        }

        ProcessingException pe = findCause(ex, ProcessingException.class);
        if (pe != null) {
            LOG.log(Level.WARNING, "Errore di elaborazione richiesta JAX-RS", pe);
            return json(Response.Status.BAD_REQUEST,
                    ApiErrorResponse.of(400, "Bad Request", "Richiesta non elaborabile o corpo non valido"));
        }

        if (findCause(ex, RollbackException.class) != null || findCause(ex, PersistenceException.class) != null) {
            LOG.log(Level.WARNING, "Errore di persistenza o rollback JTA", ex);
            return json(Response.Status.CONFLICT,
                    ApiErrorResponse.of(409, "Persistence Conflict", "Operazione rifiutata per vincolo o conflitto dati"));
        }

        WebApplicationException wae = findCause(ex, WebApplicationException.class);
        if (wae != null) {
            Response original = wae.getResponse();
            int status = original != null ? original.getStatus() : 500;
            String reason = original != null && original.getStatusInfo() != null
                    ? original.getStatusInfo().getReasonPhrase()
                    : "HTTP Error";
            String message = (wae.getMessage() != null && !wae.getMessage().isBlank())
                    ? wae.getMessage()
                    : reason;
            return Response.status(status)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(ApiErrorResponse.of(status, reason, message))
                    .build();
        }

        LOG.log(Level.SEVERE, "Errore non gestito", ex);
        return json(Response.Status.INTERNAL_SERVER_ERROR,
                ApiErrorResponse.of(500, "Internal Server Error", "Errore interno del server"));
    }

    private String sanitizeJsonDetail(Throwable src) {
        boolean verbose = Boolean.getBoolean("app.error.verbose");
        String raw = src.getMessage();
        if (verbose && raw != null && !raw.isBlank()) {
            return raw.length() > 200 ? raw.substring(0, 200) + "..." : raw;
        }
        if (raw != null && raw.contains("End of file hit too early")) {
            return "JSON troncato prima della chiusura";
        }
        return "Sintassi JSON non valida o struttura non attesa";
    }

    private Response json(Response.Status status, ApiErrorResponse body) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build();
    }

    private ApiErrorResponse.FieldViolation toViolation(ConstraintViolation<?> v) {
        String path = v.getPropertyPath() != null ? v.getPropertyPath().toString() : "";
        int lastDot = path.lastIndexOf('.');
        String campo = lastDot >= 0 ? path.substring(lastDot + 1) : path;
        return new ApiErrorResponse.FieldViolation(campo, v.getMessage());
    }

    private <T extends Throwable> T findCause(Throwable root, Class<T> type) {
        Set<Throwable> visited = new HashSet<>();
        Throwable current = root;
        while (current != null && visited.add(current)) {
            if (type.isInstance(current)) {
                return type.cast(current);
            }
            current = current.getCause();
        }
        return null;
    }
}