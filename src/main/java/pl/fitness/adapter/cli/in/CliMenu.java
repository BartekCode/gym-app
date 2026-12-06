package pl.fitness.adapter.cli.in;

import pl.fitness.application.port.in.AuthUseCase;
import pl.fitness.domain.model.Person;
import pl.fitness.domain.model.client.Client;
import pl.fitness.domain.model.employee.Employee;

import java.util.Scanner;

public class CliMenu extends Menu {

    private final ClientCliController clientController;
    private final MembershipCliController membershipController;
    private final AccessCliController accessController;
    private final AuthUseCase authUseCase;

    private static final String[] OPTIONS = {
            "1. Zaloguj się jako klient",
            "2. Zaloguj się jako pracownik",
            "3. Zarejestruj się jako klient",
            "0. Zakończ program"
    };

    public CliMenu(
            Scanner scanner,
            ClientCliController clientController,
            MembershipCliController membershipController,
            AccessCliController accessController,
            AuthUseCase authUseCase) {

        super(scanner);
        this.clientController = clientController;
        this.membershipController = membershipController;
        this.accessController = accessController;
        this.authUseCase = authUseCase;
    }

    @Override
    protected void printMenu() {
        System.out.println();
        System.out.println("===== FITNESS SYSTEM =====");

        for (String option : OPTIONS) {
            System.out.println(option);
        }
        System.out.println();
        System.out.println("Wybierz opcję:");
    }

    @Override
    protected void handleOption(String option) {
        if ("1".equals(option)) {
            loginClient();
        } else if ("2".equals(option)) {
            loginEmployee();
        } else if ("3".equals(option)) {
            clientController.register();
        } else {
            System.out.println("Niepoprawna opcja");
        }
    }

    private void loginClient() {
        System.out.print("Podaj email: ");
        String email = scanner.nextLine();

        System.out.print("Podaj hasło: ");
        String password = scanner.nextLine();

        Client client = authUseCase.loginClient(email, password);

        openPanel(client);
    }

    private void loginEmployee() {
        System.out.print("Podaj ID pracownika: ");
        int id = Integer.parseInt(scanner.nextLine().strip());

        System.out.print("Podaj hasło: ");
        String password = scanner.nextLine();

        Employee employee = authUseCase.loginEmployee(id, password);

        openPanel(employee);
    }

    private void openPanel(Person person) {
        if (person instanceof Client) {
            Menu menu = new ClientMenu(
                    scanner,
                    (Client) person,
                    clientController,
                    membershipController,
                    accessController
            );
            menu.run();
        } else if (person instanceof Employee) {
            Menu menu = new EmployeeMenu(
                    scanner,
                    (Employee) person,
                    clientController,
                    membershipController,
                    accessController
            );
            menu.run();
        }
    }
}
