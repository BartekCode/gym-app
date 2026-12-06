package pl.fitness.application.dto;

public record UpdateClient(
        Integer clientId,
        String firstName,
        String lastName,
        String email
) {}
