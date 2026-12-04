package pl.fitness.bootstrap.cli;

import pl.fitness.adapter.cli.in.AccessCliController;
import pl.fitness.adapter.cli.in.CliMenu;
import pl.fitness.adapter.cli.in.ClientCliController;
import pl.fitness.adapter.cli.in.MembershipCliController;
import pl.fitness.adapter.cli.out.InMemoryAccessRepository;
import pl.fitness.adapter.cli.out.InMemoryClientRepository;
import pl.fitness.adapter.cli.out.InMemoryMembershipRepository;
import pl.fitness.adapter.security.Pbkdf2PasswordHasher;
import pl.fitness.application.port.in.AccessUseCase;
import pl.fitness.application.port.in.ClientUseCase;
import pl.fitness.application.port.in.MembershipUseCase;
import pl.fitness.application.port.out.AccessRepository;
import pl.fitness.application.port.out.ClientRepository;
import pl.fitness.application.port.out.MembershipRepository;
import pl.fitness.application.port.out.PasswordHasher;
import pl.fitness.application.service.AccessService;
import pl.fitness.application.service.ClientService;
import pl.fitness.application.service.MembershipService;
import pl.fitness.domain.model.membership.MembershipPlan;
import pl.fitness.domain.model.membership.MembershipType;

import java.math.BigDecimal;
import java.time.Period;
import java.util.Map;
import java.util.Scanner;

public class CliConfiguration {
    private final Scanner scanner = new Scanner(System.in);

    private final ClientRepository clientRepository =
            new InMemoryClientRepository();

    private final MembershipRepository membershipRepository =
            new InMemoryMembershipRepository();

    private final PasswordHasher passwordHasher = new Pbkdf2PasswordHasher();

    private final Map<MembershipType, MembershipPlan> membershipPlans =
            Map.of(
                    MembershipType.SINGLE_ENTRY,
                    new MembershipPlan(
                            MembershipType.SINGLE_ENTRY,
                            new BigDecimal("30.00"),
                            Period.ofDays(1)
                    ),
                    MembershipType.MONTHLY,
                    new MembershipPlan(
                            MembershipType.MONTHLY,
                            new BigDecimal("150.00"),
                            Period.ofMonths(1)
                    ),
                    MembershipType.YEARLY,
                    new MembershipPlan(
                            MembershipType.YEARLY,
                            new BigDecimal("1500.00"),
                            Period.ofYears(1)
                    )
            );

    private final ClientUseCase clientUseCase =
            new ClientService(
                    membershipRepository,
                    clientRepository,
                    passwordHasher
            );

    private final MembershipUseCase membershipUseCase =
            new MembershipService(
                    clientRepository,
                    membershipRepository,
                    membershipPlans
            );

    private final ClientCliController clientCliController =
            new ClientCliController(scanner, clientUseCase);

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
            accessCliController
    );

    public CliMenu getCliMenu() {
        return cliMenu;
    }
}
