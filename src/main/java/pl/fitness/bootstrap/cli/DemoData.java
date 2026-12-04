package pl.fitness.bootstrap.cli;

import pl.fitness.application.dto.RegisterClient;
import pl.fitness.application.dto.RegisterEmployee;
import pl.fitness.application.port.in.ClientUseCase;
import pl.fitness.application.port.in.EmployeeUseCase;

public abstract class DemoData {
    private static final String testPassword = "test123";

    public static void initializeData(
            ClientUseCase clientService,
            EmployeeUseCase employeeService){

        employeeService.register(new RegisterEmployee(
                "Jan", "Kowalski",
                "jan@fitness.test", testPassword
        ));

        long client1 = clientService.register(new RegisterClient(
                "Adam", "Nowak",
                "adam@fitness.test", testPassword
        ));

        long client2 = clientService.register(new RegisterClient(
                "Anna", "Wiśniewska",
                "anna@fitness.test", testPassword
        ));

        clientService.register(new RegisterClient(
                "Piotr", "Zieliński",
                "piotr@fitness.test", testPassword
        ));

        long client4 = clientService.register(new RegisterClient(
                "Katarzyna", "Wójcik",
                "katarzyna@fitness.test", testPassword
        ));

        clientService.activate(client1);
        clientService.activate(client2);

        clientService.activate(client4);
        clientService.block(client4);
    }
}
