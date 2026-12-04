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
        long clientId = client.getId();

        switch (option) {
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
            default -> System.out.println("Niepoprawna opcja");
        }
    }
}
