package pl.fitness.bootstrap.cli;

import pl.fitness.adapter.cli.in.AccessCliController;
import pl.fitness.adapter.cli.in.CliMenu;
import pl.fitness.adapter.cli.in.ClientCliController;
import pl.fitness.adapter.cli.in.MembershipCliController;
import pl.fitness.adapter.cli.out.InMemoryAccessRepository;
import pl.fitness.adapter.cli.out.InMemoryClientRepository;
import pl.fitness.adapter.cli.out.InMemoryEmployeeRepository;
import pl.fitness.adapter.cli.out.InMemoryMembershipRepository;
import pl.fitness.application.port.in.*;
import pl.fitness.application.port.out.AccessRepository;
import pl.fitness.application.port.out.ClientRepository;
import pl.fitness.application.port.out.EmployeeRepository;
import pl.fitness.application.port.out.MembershipRepository;
import pl.fitness.application.service.*;
import pl.fitness.domain.model.membership.MembershipPlan;
import pl.fitness.domain.model.membership.MembershipType;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Scanner;

public class CliConfiguration {
    private final Scanner scanner = new Scanner(System.in);

    private final ClientRepository clientRepository =
            new InMemoryClientRepository();

    private final MembershipRepository membershipRepository =
            new InMemoryMembershipRepository();

    private final EmployeeRepository employeeRepository =
            new InMemoryEmployeeRepository();

    private final Map<MembershipType, MembershipPlan> membershipPlans =
            Map.of(
                    MembershipType.SINGLE_ENTRY,
                    new MembershipPlan(
                            MembershipType.SINGLE_ENTRY,
                            new BigDecimal("30.00"),
                            1
                    ),
                    MembershipType.MONTHLY,
                    new MembershipPlan(
                            MembershipType.MONTHLY,
                            new BigDecimal("150.00"),
                            30
                    ),
                    MembershipType.YEARLY,
                    new MembershipPlan(
                            MembershipType.YEARLY,
                            new BigDecimal("1500.00"),
                            365
                    )
            );

    private final ClientUseCase clientService =
            new ClientService(clientRepository);

    private final MembershipUseCase membershipUseCase =
            new MembershipService(
                    clientRepository,
                    membershipRepository,
                    membershipPlans
            );

    private final EmployeeUseCase employeeService =
            new EmployeeService(employeeRepository);

    private final AuthUseCase authService =
            new AuthService(clientRepository, employeeRepository);

    private final ClientCliController clientCliController =
            new ClientCliController(scanner, clientService);

    private final MembershipCliController membershipCliController =
            new MembershipCliController(scanner, membershipUseCase);

    private final AccessRepository accessRepository =
            new InMemoryAccessRepository();

    private final AccessUseCase accessUseCase =
            new AccessService(
                    clientRepository,
                    membershipRepository,
                    accessRepository
            );

    private final AccessCliController accessCliController =
            new AccessCliController(scanner, accessUseCase);

    private final CliMenu cliMenu = new CliMenu(
            scanner,
            clientCliController,
            membershipCliController,
            accessCliController,
            authService
    );

    public CliMenu getCliMenu() {
        DemoData.registerEmployees(employeeService);
        DemoData.registerClients(clientService);
        DemoData.verifyEquality();

        DemoData.testClientFlow(clientService);
        DemoData.testMembershipFlow(membershipUseCase);
        DemoData.testAccessFlow(accessUseCase);

        return cliMenu;
    }
}
