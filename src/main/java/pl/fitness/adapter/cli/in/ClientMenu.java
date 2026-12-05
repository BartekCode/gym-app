package pl.fitness.adapter.cli.in;

import pl.fitness.domain.model.client.Client;

import java.util.Scanner;

public class ClientMenu extends Menu {

    private final Client client;
    private final ClientCliController clientController;
    private final MembershipCliController membershipController;
    private final AccessCliController accessController;

    private static final String[] OPTIONS = {
            "1. Wyświetl moje dane",
            "2. Aktualizuj moje dane",
            "3. Wyświetl dostępne plany karnetów",
            "4. Wykup karnet",
            "5. Wyświetl mój karnet",
            "6. Przedłuż karnet",
            "7. Zamroź karnet",
            "8. Odmroź karnet",
            "9. Anuluj karnet",
            "10. Anuluj oczekującą płatność",
            "11. Wyświetl historię płatności",
            "12. Wyświetl historię członkostwa",
            "13. Wyświetl historię wizyt",
            "14. Sprawdź dostęp",
            "0. Wyloguj się"
    };

    public ClientMenu(
            Scanner scanner,
            Client client,
            ClientCliController clientController,
            MembershipCliController membershipController,
            AccessCliController accessController) {

        super(scanner);
        this.client = client;
        this.clientController = clientController;
        this.membershipController = membershipController;
        this.accessController = accessController;
    }

    @Override
    protected void printMenu() {
        System.out.println();
        System.out.println("===== FITNESS SYSTEM =====");
        System.out.println("===== PANEL KLIENTA ======");
        System.out.println("Witaj, " + client.getFirstName() + "!");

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
        long clientId = client.getId();

        if ("1".equals(option)) {
            clientController.findById(clientId);
        } else if ("2".equals(option)) {
            clientController.update(clientId);
        } else if ("3".equals(option)) {
            membershipController.findAllMembershipPlans();
        } else if ("4".equals(option)) {
            membershipController.purchase(clientId);
        } else if ("5".equals(option)) {
            membershipController.findMembershipByClientId(clientId);
        } else if ("6".equals(option)) {
            membershipController.extend(clientId);
        } else if ("7".equals(option)) {
            membershipController.suspend(clientId);
        } else if ("8".equals(option)) {
            membershipController.resume(clientId);
        } else if ("9".equals(option)) {
            membershipController.cancelMembership(clientId);
        } else if ("10".equals(option)) {
            membershipController.cancelPayment(clientId);
        } else if ("11".equals(option)) {
            membershipController.findPaymentsByClientId(clientId);
        } else if ("12".equals(option)) {
            membershipController.findMembershipHistory(clientId);
        } else if ("13".equals(option)) {
            accessController.findAccessHistory(clientId);
        } else if ("14".equals(option)) {
            accessController.canEnter(clientId);
        } else {
            System.out.println("Niepoprawna opcja");
        }
    }
}
