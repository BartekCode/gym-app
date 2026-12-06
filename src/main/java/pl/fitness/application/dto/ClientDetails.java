package pl.fitness.application.dto;

import pl.fitness.domain.model.client.ClientStatus;

public record ClientDetails(
        Integer id,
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
        return Integer.compare(this.id, o.id);
    }
}
