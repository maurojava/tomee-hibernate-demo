package it.maurohobbyjava.tomee.hibernate.demo.resources;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        int status,
        String error,
        String message,
        Instant timestamp,
        List<FieldViolation> violations
) {
    public record FieldViolation(String campo, String messaggio) {
    }

    public static ApiErrorResponse of(int status, String error, String message) {
        return new ApiErrorResponse(status, error, message, Instant.now(), List.of());
    }

    public static ApiErrorResponse validation(List<FieldViolation> violations) {
        return new ApiErrorResponse(
                400,
                "Validation Failed",
                "Uno o più campi non sono validi",
                Instant.now(),
                violations
        );
    }
}