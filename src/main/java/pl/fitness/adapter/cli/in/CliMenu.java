package pl.fitness.adapter.cli.in;

import pl.fitness.application.port.in.AuthUseCase;
import pl.fitness.domain.model.client.Client;
import pl.fitness.domain.model.employee.Employee;

import java.util.Scanner;

public class CliMenu {

    private final Scanner scanner;
    private final ClientCliController clientController;
    private final MembershipCliController membershipController;
    private final AccessCliController accessController;
    private final AuthUseCase authUseCase;

    public CliMenu(
            Scanner scanner,
            ClientCliController clientController,
            MembershipCliController membershipController, AccessCliController accessController, AuthUseCase authUseCase) {

        this.scanner = scanner;
        this.clientController = clientController;
        this.membershipController = membershipController;
        this.accessController = accessController;
        this.authUseCase = authUseCase;
    }

    public void run() {
        while (true) {
            printOpeningMenu();
            try {
                switch (scanner.nextLine()) {
                    case "1" -> loginClient();
                    case "2" -> loginEmployee();
                    case "3" -> clientController.register();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Niepoprawna opcja");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Błąd: " + e.getMessage());
            }
        }
    }

    private void printOpeningMenu() {
        System.out.println("""

            ===== FITNESS SYSTEM =====

            1. Zaloguj się jako klient
            2. Zaloguj się jako pracownik
            3. Zarejestruj się jako klient
            0. Zakończ program

            Wybierz opcję:
            """);
    }

    private void printClientMenu(String name) {
        System.out.printf("""
                            
                ===== FITNESS SYSTEM =====
                ===== PANEL KLIENTA ======
                     Witaj, %s!
                            
                1. Wyświetl moje dane
                2. Aktualizuj moje dane
                3. Wyświetl dostępne plany karnetów
                4. Wykup karnet
                5. Wyświetl mój karnet
                6. Przedłuż karnet
                7. Zamroź karnet
                8. Odmroź karnet
                9. Anuluj karnet
                10. Anuluj oczekującą płatność
                11. Wyświetl historię płatności
                12. Wyświetl historię członkostwa
                13. Wyświetl historię wizyt
                14. Sprawdź dostęp
                0. Wyloguj się
                            
                Wybierz opcję:
                %n""", name);
    }

    private void printEmployeeMenu(String name) {
        System.out.printf("""
                            
                ===== FITNESS SYSTEM =====
                ===== PANEL PRACOWNIKA ===
                     Witaj, %s!
                            
                1. Zarejestruj klienta
                2. Aktywuj klienta
                3. Zablokuj klienta
                4. Odblokuj klienta
                5. Dezaktywuj klienta
                6. Aktualizuj dane klienta
                7. Wyświetl wszystkich klientów
                8. Wyświetl klienta po ID
                9. Wyszukaj klienta
                10. Potwierdź płatność
                11. Sprawdź dostęp klienta
                12. Zarejestruj wejście na siłownię
                13. Wyświetl karnet klienta
                14. Wyświetl historię członkostwa
                15. Wyświetl historię płatności klienta
                16. Wyświetl płatności konkretnego karnetu
                17. Wyświetl historię wizyt klienta
                0. Wyloguj się
                            
                Wybierz opcję:
                %n""", name);
    }

    private void loginClient() {
        System.out.print("Podaj email: ");
        String email = scanner.nextLine();

        System.out.print("Podaj hasło: ");
        String password = scanner.nextLine();

        Client client = authUseCase.loginClient(email, password);

        runClientMenu(client);
    }

    private void loginEmployee() {
        System.out.print("Podaj ID pracownika: ");
        long id = Long.parseLong(scanner.nextLine().strip());

        System.out.print("Podaj hasło: ");
        String password = scanner.nextLine();

        Employee employee = authUseCase.loginEmployee(id, password);

        runEmployeeMenu(employee);
    }

    private void runClientMenu(Client client) {
        long clientId = client.getId();

        while (true) {
            printClientMenu(client.getFirstName());

            try {
                switch (scanner.nextLine()) {
                    case "1" -> clientController.findById(clientId);
                    case "2" -> clientController.update(clientId);
                    case "3" -> membershipController.findAllMembershipPlans();
                    case "4" -> membershipController.purchase(clientId);
                    case "5" -> membershipController.findMembershipByClientId(clientId);
                    case "6" -> membershipController.extend(clientId);
                    case "7" -> membershipController.suspend(clientId);
                    case "8" -> membershipController.resume(clientId);
                    case "9" -> membershipController.cancelMembership(clientId);
                    case "10" -> membershipController.cancelPayment(clientId);
                    case "11" -> membershipController.findPaymentsByClientId(clientId);
                    case "12" -> membershipController.findMembershipHistory(clientId);
                    case "13" -> accessController.findAccessHistory(clientId);
                    case "14" -> accessController.canEnter(clientId);
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Niepoprawna opcja");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Błąd: " + e.getMessage());
            }
        }
    }

    private void runEmployeeMenu(Employee employee) {
        while (true) {
            printEmployeeMenu(employee.getFirstName());

            try {
                switch (scanner.nextLine()) {
                    case "1" -> clientController.register();
                    case "2" -> clientController.activate();
                    case "3" -> clientController.block();
                    case "4" -> clientController.unblock();
                    case "5" -> clientController.deactivate();
                    case "6" -> clientController.update();
                    case "7" -> clientController.findAll();
                    case "8" -> clientController.findById();
                    case "9" -> clientController.search();
                    case "10" -> membershipController.confirmPayment();
                    case "11" -> accessController.canEnter();
                    case "12" -> accessController.registerEntry();
                    case "13" -> membershipController.findMembershipByClientId();
                    case "14" -> membershipController.findMembershipHistory();
                    case "15" -> membershipController.findPaymentsByClientId();
                    case "16" -> membershipController.findPaymentsByMembershipId();
                    case "17" -> accessController.findAccessHistory();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Niepoprawna opcja");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Błąd: " + e.getMessage());
            }
        }
    }

}
