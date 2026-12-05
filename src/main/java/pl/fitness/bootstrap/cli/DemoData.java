package pl.fitness.bootstrap.cli;

import pl.fitness.application.dto.RegisterClient;
import pl.fitness.application.dto.RegisterEmployee;
import pl.fitness.application.port.in.ClientUseCase;
import pl.fitness.application.port.in.EmployeeUseCase;
import pl.fitness.domain.model.client.Client;
import pl.fitness.domain.model.client.ClientStatus;

public abstract class DemoData {
    private static final String TEST_CLIENT_PASSWORD = "test123";
    private static final String TEST_EMPLOYEE_PASSWORD = "employee123";

    public static void registerClients(ClientUseCase clientService) {
        long client1 = clientService.register(new RegisterClient(
                "Adam", "Nowak",
                "adam@fitness.test", TEST_CLIENT_PASSWORD
        ));

        long client2 = clientService.register(new RegisterClient(
                "Anna", "Wiśniewska",
                "anna@fitness.test", TEST_CLIENT_PASSWORD
        ));

        clientService.register(new RegisterClient(
                "Piotr", "Zieliński",
                "piotr@fitness.test", TEST_CLIENT_PASSWORD
        ));

        long client4 = clientService.register(new RegisterClient(
                "Katarzyna", "Wójcik",
                "katarzyna@fitness.test", TEST_CLIENT_PASSWORD
        ));

        clientService.activate(client1);
        clientService.activate(client2);

        clientService.activate(client4);
        clientService.block(client4);
    }

    public static void registerEmployees(EmployeeUseCase employeeService) {

        employeeService.register(new RegisterEmployee(
                "Dawid", "Tur",
                "dawid@fitness.test", TEST_EMPLOYEE_PASSWORD
        ));

        employeeService.register(new RegisterEmployee(
                "Jan", "Kowalski",
                "jan@fitness.test", TEST_EMPLOYEE_PASSWORD
        ));
    }

    public static void verifyEquality() {
        Client client1 = new Client(
                "Adam", "Nowak", "adam@fitness.test",
                TEST_CLIENT_PASSWORD, 1L, ClientStatus.ACTIVE
        );

        Client client2 = new Client(
                "Adam", "Nowak", "adam@fitness.test",
                TEST_CLIENT_PASSWORD, 1L, ClientStatus.ACTIVE
        );

        if (!client1.equals(client2)) {
            throw new IllegalStateException("Klienci z tym samym ID powinni być równi");
        }

        if (client1.hashCode() != client2.hashCode()) {
            throw new IllegalStateException("Równi klienci powinni mieć ten sam hashCode");
        }

    }
}
