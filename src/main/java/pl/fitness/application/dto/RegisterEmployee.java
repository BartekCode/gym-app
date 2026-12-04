package pl.fitness.application.dto;

public record RegisterEmployee(
        String firstName,
        String lastName,
        String email,
        String password
) {}
