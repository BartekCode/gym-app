package pl.fitness.application.dto;

import java.time.LocalDateTime;

public record AccessEntryView(
        long id,
        long clientId,
        LocalDateTime attemptedAt,
        boolean granted
) {}
