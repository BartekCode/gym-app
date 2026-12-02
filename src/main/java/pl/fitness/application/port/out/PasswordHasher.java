package pl.fitness.application.port.out;

public interface PasswordHasher {
    String hash(String password);
}
