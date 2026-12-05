package pl.fitness.domain.model.access;

import java.time.LocalDateTime;

public record AccessEntry(
        Long id,
        long clientId,
        LocalDateTime attemptedAt,
        boolean granted
) {

    public AccessEntry(
            long clientId,
            LocalDateTime attemptedAt,
            boolean granted
    ) {
        this(null, clientId, attemptedAt, granted);
    }
}
