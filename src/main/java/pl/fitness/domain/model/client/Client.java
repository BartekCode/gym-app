package pl.fitness.domain.model.client;

import pl.fitness.domain.model.Person;

import java.util.Objects;

public class Client extends Person {
    private Long id;
    private ClientStatus clientStatus;

    public Client(String firstName, String lastName, String email, String password) {
        super(firstName, lastName, email, password);
        this.clientStatus = ClientStatus.INACTIVE;
    }

    public Client(String firstName, String lastName, String email, String password, Long id, ClientStatus clientStatus) {
        super(firstName, lastName, email, password);
        this.id = id;
        this.clientStatus = clientStatus;
    }

    public Long getId() {
        return id;
    }

    public ClientStatus getClientStatus() {
        return clientStatus;
    }

    public void block() {
        this.clientStatus = ClientStatus.BLOCKED;
    }

    public void unblock() {
        this.clientStatus = ClientStatus.ACTIVE;
    }

    public void deactivate() {
        this.clientStatus = ClientStatus.INACTIVE;
    }

    public void activate() {
        if (clientStatus != ClientStatus.INACTIVE) {
            throw new IllegalStateException("Nie można aktywować klienta");
        }

        this.clientStatus = ClientStatus.ACTIVE;
    }

    public boolean isActive() {
        return this.clientStatus == ClientStatus.ACTIVE;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Client)) {
            return false;
        }

        Client client = (Client) obj;

        return id != null && id.equals(client.id);
    }

    @Override
    public int hashCode() {
        if (id == null) {
            return 0;
        }

        return id.hashCode();
    }
}
