package pl.fitness.application.dto;

import java.time.LocalDateTime;

public record AccessEntryView(
        int id,
        int clientId,
        LocalDateTime attemptedAt,
        boolean granted
) {}
