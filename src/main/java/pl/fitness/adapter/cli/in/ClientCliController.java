package pl.fitness.adapter.cli.in;

import pl.fitness.application.dto.ClientDetails;
import pl.fitness.application.dto.RegisterClient;
import pl.fitness.application.dto.UpdateClient;
import pl.fitness.application.port.in.ClientUseCase;

import java.util.Scanner;

public class ClientCliController {

    private final Scanner scanner;
    private final ClientUseCase clientUseCase;

    public ClientCliController(
            Scanner scanner,
            ClientUseCase clientUseCase) {

        this.scanner = scanner;
        this.clientUseCase = clientUseCase;
    }

    public void register() {
        System.out.print("Podaj imię: ");
        String firstName = scanner.nextLine();

        System.out.print("Podaj nazwisko: ");
        String lastName = scanner.nextLine();

        System.out.print("Podaj email: ");
        String email = scanner.nextLine();

        System.out.print("Podaj hasło: ");
        String password = scanner.nextLine();

        RegisterClient command = new RegisterClient(
                firstName,
                lastName,
                email,
                password
        );

        Long clientId = clientUseCase.register(command);

        System.out.println("Zarejestrowano klienta. ID: " + clientId);
    }

    public void activate() {
        clientUseCase.activate(readClientId());
        System.out.println("Aktywowano klienta");
    }

    public void block() {
        clientUseCase.block(readClientId());
        System.out.println("Zablokowano klienta");
    }

    public void unblock() {
        clientUseCase.unblock(readClientId());
        System.out.println("Odblokowano klienta");
    }

    public void deactivate() {
        clientUseCase.deactivate(readClientId());
        System.out.println("Dezaktywowano klienta");
    }

    public void canEnter() {
        boolean canEnter = clientUseCase.canEnter(readClientId());

        System.out.println(canEnter
                ? "Dostęp przyznany"
                : "Odmowa dostępu");
    }

    private Long readClientId() {
        System.out.print("Podaj ID klienta: ");
        return Long.parseLong(scanner.nextLine());
    }

    public void update() {

        Long clientId = readClientId();

        System.out.print("Podaj nowe imię: ");
        String firstName = scanner.nextLine();

        System.out.print("Podaj nowe nazwisko: ");
        String lastName = scanner.nextLine();

        System.out.print("Podaj nowy email: ");
        String email = scanner.nextLine();

        clientUseCase.update(
                new UpdateClient(clientId, firstName, lastName, email)
        );

        System.out.println("Zaktualizowano dane klienta");
    }

    public void findAll() {
        clientUseCase.findAll()
                .forEach(this::printClient);
    }

    public void findById() {
        printClient(clientUseCase.findById(readClientId()));
    }

    public void search() {
        System.out.print("Wprowadź szukaną frazę: ");

        clientUseCase.search(scanner.nextLine())
                .forEach(this::printClient);
    }

    private void printClient(ClientDetails client) {
        System.out.printf(
                "%d | %s %s | %s | %s%n",
                client.id(),
                client.firstName(),
                client.lastName(),
                client.email(),
                client.clientStatus()
        );
    }
}
