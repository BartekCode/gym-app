package pl.fitness.application.dto;

public record UpdateClient(
        Long clientId,
        String firstName,
        String lastName,
        String email
) {}
