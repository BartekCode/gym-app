package pl.fitness.application.dto;

public record RegisterClient(
        String firstName,
        String lastName,
        String email,
        String password
) {
}
