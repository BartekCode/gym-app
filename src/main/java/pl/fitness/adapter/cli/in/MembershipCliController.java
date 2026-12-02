package pl.fitness.adapter.cli.in;

import pl.fitness.application.dto.MembershipDetails;
import pl.fitness.application.dto.PaymentView;
import pl.fitness.application.dto.PurchaseMembership;
import pl.fitness.application.port.in.MembershipUseCase;
import pl.fitness.domain.model.membership.MembershipType;
import pl.fitness.domain.model.payment.PaymentMethod;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class MembershipCliController {

    private final Scanner scanner;
    private final MembershipUseCase membershipUseCase;

    public MembershipCliController(
            Scanner scanner,
            MembershipUseCase membershipUseCase) {

        this.scanner = scanner;
        this.membershipUseCase = membershipUseCase;
    }

    public void purchase() {

        System.out.print("Podaj ID klienta: ");
        Long clientId = Long.parseLong(scanner.nextLine());

        System.out.println("Wybierz rodzaj karnetu:");

        for (MembershipType type : MembershipType.values()) {
            System.out.println(type);
        }

        MembershipType type = MembershipType.valueOf(
                scanner.nextLine().strip().toUpperCase()
        );

        System.out.println("Wybierz metodę płatności:");

        for (PaymentMethod method : PaymentMethod.values()) {
            System.out.println(method);
        }

        PaymentMethod method = PaymentMethod.valueOf(
                scanner.nextLine().strip().toUpperCase()
        );

        membershipUseCase.purchase(
                new PurchaseMembership(clientId, type, method)
        );

        System.out.println("Utworzono karnet. Oczekiwanie na płatność.");
    }

    public void confirmPayment() {
        System.out.print("Podaj ID klienta: ");

        Long clientId = Long.parseLong(scanner.nextLine());

        membershipUseCase.confirmPayment(clientId);

        System.out.println("Potwierdzono płatność. Karnet aktywny.");
    }

    public void extend() {
        Long clientId = readClientId();

        System.out.println("Wybierz metodę płatności:");

        for (PaymentMethod method : PaymentMethod.values()) {
            System.out.println(method);
        }

        PaymentMethod paymentMethod = PaymentMethod.valueOf(
                scanner.nextLine().strip().toUpperCase(Locale.ROOT)
        );

        membershipUseCase.extend(clientId, paymentMethod);

        System.out.println("Oczekiwanie na płatność za przedłużenie");
    }

    public void suspend() {
        membershipUseCase.suspend(readClientId());
        System.out.println("Karnet został zamrożony");
    }

    public void resume() {
        membershipUseCase.resume(readClientId());
        System.out.println("Karnet został odmrożony");
    }

    private Long readClientId() {
        System.out.print("Podaj ID klienta: ");
        return Long.parseLong(scanner.nextLine().strip());
    }

    public void findAllMembershipPlans() {
        membershipUseCase.findAllMembershipPlans()
                .forEach(plan -> System.out.printf(
                        "%s | %s PLN | %s%n",
                        plan.membershipType(),
                        plan.price(),
                        plan.duration()
                ));
    }

    public void findMembershipByClientId() {

        MembershipDetails membership =
                membershipUseCase.findMembershipByClientId(readClientId());

        System.out.printf("""
            ===== SZCZEGÓŁY KARNETU =====
            Rodzaj: %s
            Status: %s
            Cena: %s PLN
            Ważny od: %s
            Ważny do: %s
            Zamrożony od: %s
            Czy ważny: %s
            %n""",
                membership.membershipType(),
                membership.membershipStatus(),
                membership.price(),
                membership.validFrom(),
                membership.validUntil(),
                membership.suspendedAt() == null
                        ? "-" : membership.suspendedAt(),
                membership.valid() ? "TAK" : "NIE"
        );
    }

    public void findPaymentsByClientId() {

        List<PaymentView> payments =
                membershipUseCase.findPaymentsByClientId(readClientId());

        if (payments.isEmpty()) {
            System.out.println("Brak płatności");
            return;
        }

        System.out.println("===== HISTORIA PŁATNOŚCI =====");

        payments.forEach(payment -> System.out.printf(
                "%s | %s PLN | %s | %s | %s%n",
                payment.id(),
                payment.amount(),
                payment.paymentMethod(),
                payment.paymentStatus(),
                payment.createdAt()
        ));
    }
}
