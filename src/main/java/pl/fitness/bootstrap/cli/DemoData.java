package pl.fitness.bootstrap.cli;

import pl.fitness.application.dto.RegisterClient;
import pl.fitness.application.dto.RegisterEmployee;
import pl.fitness.application.port.in.ClientUseCase;
import pl.fitness.application.port.in.EmployeeUseCase;

public abstract class DemoData {
    private static final String TEST_PASSWORD = "test123";

    public static void initializeData(
            ClientUseCase clientService,
            EmployeeUseCase employeeService){

        employeeService.register(new RegisterEmployee(
                "Jan", "Kowalski",
                "jan@fitness.test", TEST_PASSWORD
        ));

        long client1 = clientService.register(new RegisterClient(
                "Adam", "Nowak",
                "adam@fitness.test", TEST_PASSWORD
        ));

        long client2 = clientService.register(new RegisterClient(
                "Anna", "Wiśniewska",
                "anna@fitness.test", TEST_PASSWORD
        ));

        clientService.register(new RegisterClient(
                "Piotr", "Zieliński",
                "piotr@fitness.test", TEST_PASSWORD
        ));

        long client4 = clientService.register(new RegisterClient(
                "Katarzyna", "Wójcik",
                "katarzyna@fitness.test", TEST_PASSWORD
        ));

        clientService.activate(client1);
        clientService.activate(client2);

        clientService.activate(client4);
        clientService.block(client4);
    }
}
