package pl.fitness.domain.model.access;

import java.time.LocalDateTime;

public record AccessEntry(
        Integer id,
        int clientId,
        LocalDateTime attemptedAt,
        boolean granted
) {

    public AccessEntry(
            int clientId,
            LocalDateTime attemptedAt,
            boolean granted
    ) {
        this(null, clientId, attemptedAt, granted);
    }
}
