package pl.fitness.application.dto;

import pl.fitness.domain.model.client.ClientStatus;

public record ClientDetails(
        Long id,
        String firstName,
        String lastName,
        String email,
        ClientStatus clientStatus
) implements Comparable<ClientDetails> {

    @Override
    public String toString() {
        return id + " | "
                + firstName + " " + lastName + " | "
                + email + " | "
                + clientStatus;
    }

    @Override
    public int compareTo(ClientDetails o) {
        return Long.compare(this.id, o.id);
    }
}
