package pl.fitness.domain.exception;

public class ClientNotFoundException extends IllegalArgumentException {

    public ClientNotFoundException() {
        super("Klient nie istnieje");
    }

    public ClientNotFoundException(String message) {
        super(message);
    }
}
