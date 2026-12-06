package pl.fitness.adapter.cli.in;

import pl.fitness.application.dto.ClientDetails;
import pl.fitness.application.dto.RegisterClient;
import pl.fitness.application.dto.UpdateClient;
import pl.fitness.application.port.in.ClientUseCase;

import java.util.*;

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

        int clientId = clientUseCase.register(command);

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

    private int readClientId() {
        System.out.print("Podaj ID klienta: ");
        return Integer.parseInt(scanner.nextLine());
    }

    public void update() {
        update(readClientId());
    }

    public void update(int clientId) {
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
        ClientDetails[] clients = clientUseCase.findAll().toArray(new ClientDetails[0]);

        System.out.println("Wybierz sposób sortowania:");
        System.out.println("1. Według ID");
        System.out.println("2. Według nazwiska");

        String option = scanner.nextLine();

        if (option.equals("1")) {
            Arrays.sort(clients);
        } else if (option.equals("2")) {
            Comparator<ClientDetails> comparator = (a, b) -> a.lastName().compareToIgnoreCase(b.lastName());

            Arrays.sort(clients, comparator);
        } else {
            System.out.println("Niepoprawna opcja");
            return;
        }

        for (ClientDetails client : clients) {
            printClient(client);
        }
    }

    public void findById() {
        findById(readClientId());
    }

    public void findById(int clientId) {
        printClient(clientUseCase.findById(clientId));
    }

    public void search() {
        System.out.print("Wprowadź szukaną frazę: ");

        clientUseCase.search(scanner.nextLine())
                .forEach(clientDetails -> printClient(clientDetails));
    }

    private void printClient(ClientDetails client) {
        System.out.println(client);
    }
}
