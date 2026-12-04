package pl.fitness.adapter.cli.in;

import java.util.Scanner;

public class CliMenu {

    private final Scanner scanner;
    private final ClientCliController clientController;
    private final MembershipCliController membershipController;
    private final AccessCliController accessController;

    public CliMenu(
            Scanner scanner,
            ClientCliController clientController,
            MembershipCliController membershipController, AccessCliController accessController) {

        this.scanner = scanner;
        this.clientController = clientController;
        this.membershipController = membershipController;
        this.accessController = accessController;
    }

    public void run() {
        while (true) {
            printMenu();

            try {
                switch (scanner.nextLine()) {
                    case "1" -> clientController.register();
                    case "2" -> clientController.activate();
                    case "3" -> clientController.block();
                    case "4" -> clientController.unblock();
                    case "5" -> clientController.deactivate();
                    case "6" -> accessController.canEnter();
                    case "7" -> membershipController.purchase();
                    case "8" -> membershipController.confirmPayment();
                    case "9" -> clientController.update();
                    case "10" -> clientController.findAll();
                    case "11" -> clientController.findById();
                    case "12" -> clientController.search();
                    case "13" -> membershipController.extend();
                    case "14" -> membershipController.suspend();
                    case "15" -> membershipController.resume();
                    case "16" -> membershipController.findAllMembershipPlans();
                    case "17" -> membershipController.findMembershipByClientId();
                    case "18" -> membershipController.findPaymentsByClientId();
                    case "19" -> membershipController.cancelMembership();
                    case "20" -> membershipController.cancelPayment();
                    case "21" -> membershipController.findMembershipHistory();
                    case "22" -> membershipController.findPaymentsByMembershipId();
                    case "23" -> accessController.registerEntry();
                    case "24" -> accessController.findAccessHistory();
                    case "0" -> { return; }
                    default -> System.out.println("Niepoprawna opcja");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Błąd: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("""

                ===== FITNESS SYSTEM =====

                1. Zarejestruj klienta
                2. Aktywuj klienta
                3. Zablokuj klienta
                4. Odblokuj klienta
                5. Dezaktywuj klienta
                6. Sprawdź dostęp
                7. Wykup karnet
                8. Potwierdź płatność
                9. Aktualizuj dane klienta
                10. Wyświetl wszystkich klientów
                11. Wyświetl klienta po ID
                12. Wyszukaj klienta
                13. Przedłuż karnet
                14. Zamroź karnet
                15. Odmroź karnet
                16. Wyświetl dostępne plany karnetów
                17. Pobierz informacje o członkostwie danego klienta
                18. Zwróć historie płatności klienta
                19. Anuluj karnet
                20. Anuluj oczekującą płatność
                21. Wyświetl historię członkostwa
                22. Wyświetl płatności konkretnego karnetu
                23. Zarejestruj wejście na siłownię
                24. Wyświetl historię wizyt klienta
                0. Zakończ

                Wybierz opcję:
                """);
    }
}
