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
            "16. Wyświetl historię wizyt klienta",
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
        thisShouldHaveBeenASwitch(option);
    }

    private void thisShouldHaveBeenASwitch(String option) {
        if ("1".equals(option)) {
            clientController.register();
        } else if ("2".equals(option)) {
            clientController.activate();
        } else if ("3".equals(option)) {
            clientController.block();
        } else if ("4".equals(option)) {
            clientController.unblock();
        } else if ("5".equals(option)) {
            clientController.deactivate();
        } else if ("6".equals(option)) {
            clientController.update();
        } else if ("7".equals(option)) {
            clientController.findAll();
        } else if ("8".equals(option)) {
            clientController.findById();
        } else if ("9".equals(option)) {
            clientController.search();
        } else if ("10".equals(option)) {
            membershipController.confirmPayment();
        } else if ("11".equals(option)) {
            accessController.canEnter();
        } else if ("12".equals(option)) {
            accessController.registerEntry();
        } else if ("13".equals(option)) {
            membershipController.findMembershipByClientId();
        } else if ("14".equals(option)) {
            membershipController.findMembershipHistory();
        } else if ("15".equals(option)) {
            membershipController.findPaymentsByClientId();
        } else if ("16".equals(option)) {
            accessController.findAccessHistory();
        } else {
            System.out.println("Niepoprawna opcja");
        }
    }
}
