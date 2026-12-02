package pl.fitness.domain.model.client;

import pl.fitness.domain.model.membership.Membership;
import pl.fitness.domain.model.Person;

import java.time.LocalDate;

public class Client extends Person {
    private Long id;
    private ClientStatus clientStatus;
    private Membership membership;

    public Client(String firstName, String lastName, String email, String password) {
        super(firstName, lastName, email, password);
        this.clientStatus = ClientStatus.INACTIVE;
    }

    public Client(String firstName, String lastName, String email, String password, Long id, ClientStatus clientStatus, Membership membership) {
        super(firstName, lastName, email, password);
        this.id = id;
        this.clientStatus = clientStatus;
        this.membership = membership;
    }

    public Long getId() {
        return id;
    }

    public ClientStatus getClientStatus() {
        return clientStatus;
    }

    public Membership getMembership() {
        return membership;
    }

    public void setMembership(Membership membership) {
        this.membership = membership;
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

    private boolean isActive() {
        return this.clientStatus == ClientStatus.ACTIVE;
    }

    public boolean canEnter(LocalDate date) {
        return isActive()
                && membership != null
                && membership.isValid(date);
    }

    public void assignMembership(Membership membership) {
        if (!isActive()) {
            throw new IllegalStateException("Przed zakupem karnetu należy aktywować konto klienta");
        }

        if (this.membership != null) {
            throw new IllegalStateException("Klient posiada już członkostwo");
        }

        this.membership = membership;
    }

}
