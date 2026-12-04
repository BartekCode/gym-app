package pl.fitness.adapter.cli.in;

import pl.fitness.application.port.in.AccessUseCase;

import java.util.Scanner;

public class AccessCliController {

    private final Scanner scanner;
    private final AccessUseCase accessUseCase;

    public AccessCliController(
            Scanner scanner,
            AccessUseCase accessUseCase) {

        this.scanner = scanner;
        this.accessUseCase = accessUseCase;
    }

    public void registerEntry() {

        boolean granted =
                accessUseCase.registerEntry(readClientId());

        System.out.println(granted
                ? "Dostęp przyznany"
                : "Odmowa dostępu");
    }

    public void findAccessHistory() {
        findAccessHistory(readClientId());
    }

    public void findAccessHistory(long clientId) {
        accessUseCase.findAccessHistory(clientId)
                .forEach(entry -> System.out.printf(
                        "%s | %s | %s%n",
                        entry.id(),
                        entry.attemptedAt(),
                        entry.granted() ? "PRZYZNANO" : "ODMOWA"
                ));
    }

    public void canEnter() {
        canEnter(readClientId());
    }

    public void canEnter(long clientId) {
        boolean granted = accessUseCase.canEnter(clientId);

        System.out.println(granted
                ? "Klient może wejść na siłownię"
                : "Klient nie może wejść na siłownię");
    }

    private long readClientId() {
        System.out.print("Podaj ID klienta: ");
        return Long.parseLong(scanner.nextLine().strip());
    }
}
