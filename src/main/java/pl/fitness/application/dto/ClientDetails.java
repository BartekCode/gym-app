package pl.fitness.application.dto;

import pl.fitness.domain.model.client.ClientStatus;

public record ClientDetails(
        Long id,
        String firstName,
        String lastName,
        String email,
        ClientStatus clientStatus
) {}
