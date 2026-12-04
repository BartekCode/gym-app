package pl.fitness.adapter.cli.in;

import pl.fitness.domain.model.employee.Employee;

import java.util.Scanner;

public class EmployeeMenu extends Menu {

    private final Employee employee;
    private final ClientCliController clientController;
    private final MembershipCliController membershipController;
    private final AccessCliController accessController;

    private static final String[] OPTIONS = {
            "1. Zarejestruj klienta",
            "2. Aktywuj klienta",
            "3. Zablokuj klienta",
            "4. Odblokuj klienta",
            "5. Dezaktywuj klienta",
            "6. Aktualizuj dane klienta",
            "7. Wyświetl wszystkich klientów",
            "8. Wyświetl klienta po ID",
            "9. Wyszukaj klienta",
            "10. Potwierdź płatność",
            "11. Sprawdź dostęp klienta",
            "12. Zarejestruj wejście na siłownię",
            "13. Wyświetl karnet klienta",
            "14. Wyświetl historię członkostwa",
            "15. Wyświetl historię płatności klienta",
            "16. Wyświetl płatności konkretnego karnetu",
            "17. Wyświetl historię wizyt klienta",
            "0. Wyloguj się"
    };

    public EmployeeMenu(
            Scanner scanner,
            Employee employee,
            ClientCliController clientController,
            MembershipCliController membershipController,
            AccessCliController accessController) {

        super(scanner);
        this.employee = employee;
        this.clientController = clientController;
        this.membershipController = membershipController;
        this.accessController = accessController;
    }

    @Override
    protected void printMenu() {
        System.out.println();
        System.out.println("===== FITNESS SYSTEM =====");
        System.out.println("===== PANEL PRACOWNIKA ===");
        System.out.println("Witaj, " + employee.getFirstName() + "!");

        for (String option : OPTIONS) {
            System.out.println(option);
        }

        System.out.println();
        System.out.println("Wybierz opcję:");
    }

    @Override
    protected void handleOption(String option) {
        switch (option) {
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
            default -> System.out.println("Niepoprawna opcja");
        }
    }
}
