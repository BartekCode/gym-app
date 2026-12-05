package pl.fitness.adapter.cli.in;

import pl.fitness.application.dto.AccessEntryView;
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

        boolean granted = accessUseCase.registerEntry(readClientId());

        if (granted) {
            System.out.println("Dostęp przyznany");
        } else {
            System.out.println("Odmowa dostępu");
        }
    }

    public void findAccessHistory() {
        findAccessHistory(readClientId());
    }

    public void findAccessHistory(long clientId) {
        for (AccessEntryView entry : accessUseCase.findAccessHistory(clientId)) {
            String status;
            if (entry.granted()) {
                status = "PRZYZNANO";
            } else {
                status = "ODMOWA";
            }

            System.out.printf("%s | %s | %s%n",
                    entry.id(), entry.attemptedAt(), status);
        }
    }

    public void canEnter() {
        canEnter(readClientId());
    }

    public void canEnter(long clientId) {
        boolean granted = accessUseCase.canEnter(clientId);

        if (granted) {
            System.out.println("Klient może wejść na siłownię");
        } else {
            System.out.println("Klient nie może wejść na siłownię");
        }
    }

    private long readClientId() {
        System.out.print("Podaj ID klienta: ");
        return Long.parseLong(scanner.nextLine().strip());
    }
}
