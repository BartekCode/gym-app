package pl.fitness.adapter.cli.in;

import pl.fitness.application.dto.MembershipDetails;
import pl.fitness.application.dto.PaymentView;
import pl.fitness.application.dto.PurchaseMembership;
import pl.fitness.application.port.in.MembershipUseCase;
import pl.fitness.domain.model.membership.MembershipType;
import pl.fitness.domain.model.payment.PaymentMethod;
import pl.fitness.domain.model.payment.PaymentStatus;

import java.math.BigDecimal;
import java.util.List;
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

    public void purchase(long clientId) {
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
        long clientId = readClientId();

        PaymentView payment = membershipUseCase
                .findPaymentsByClientId(clientId)
                .stream()
                .filter(p -> p.paymentStatus() == PaymentStatus.PENDING)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Brak oczekującej płatności"));

        System.out.printf("""
            ===== POTWIERDZENIE PŁATNOŚCI =====
            ID płatności: %s
            Kwota do zapłaty: %.2f PLN
            Metoda płatności: %s
            Status: %s
            """,
                payment.id(),
                payment.amount(),
                payment.paymentMethod(),
                payment.paymentStatus());

        System.out.print("Czy otrzymano pełną kwotę? (T/N): ");

        if (!"T".equalsIgnoreCase(scanner.nextLine().strip())) {
            System.out.println("Nie potwierdzono płatności");
            return;
        }

        membershipUseCase.confirmPayment(clientId);

        System.out.println("Potwierdzono i rozliczono płatność");
    }

    public void extend(long clientId) {
        System.out.println("Wybierz metodę płatności:");

        for (PaymentMethod method : PaymentMethod.values()) {
            System.out.println(method);
        }

        PaymentMethod paymentMethod = PaymentMethod.valueOf(
                scanner.nextLine().strip().toUpperCase()
        );

        membershipUseCase.extend(clientId, paymentMethod);

        System.out.println("Oczekiwanie na płatność za przedłużenie");
    }

    public void suspend(long clientId) {
        membershipUseCase.suspend(clientId);
        System.out.println("Karnet został zamrożony");
    }

    public void resume(long clientId) {
        membershipUseCase.resume(clientId);
        System.out.println("Karnet został odmrożony");
    }

    private long readClientId() {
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
        findMembershipByClientId(readClientId());
    }

    public void findMembershipByClientId(long clientId) {
        MembershipDetails membership =
                membershipUseCase.findMembershipByClientId(clientId);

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
        findPaymentsByClientId(readClientId());
    }

    public void findPaymentsByClientId(long clientId) {
        List<PaymentView> payments =
                membershipUseCase.findPaymentsByClientId(clientId);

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

    public void cancelMembership(long clientId) {
        BigDecimal refundAmount =
                membershipUseCase.cancelMembership(clientId);
        System.out.println("Karnet został anulowany");
        System.out.println("Naliczony zwrot: " + refundAmount + " PLN");
    }

    public void cancelPayment(long clientId) {
        membershipUseCase.cancelPayment(clientId);

        System.out.println("Płatność została anulowana");
    }

    public void findMembershipHistory() {
        findMembershipHistory(readClientId());
    }

    public void findMembershipHistory(long clientId) {
        List<MembershipDetails> history =
                membershipUseCase.findMembershipHistory(clientId);

        if (history.isEmpty()) {
            System.out.println("Brak historii członkostwa");
            return;
        }

        System.out.println("===== HISTORIA CZŁONKOSTWA =====");

        history.forEach(m -> System.out.printf(
                "%s | %s | %s | %.2f PLN | %s - %s%n",
                m.id(),
                m.membershipType(),
                m.membershipStatus(),
                m.price(),
                m.validFrom(),
                m.validUntil()
        ));
    }

    public void findPaymentsByMembershipId() {
        System.out.print("Podaj ID karnetu: ");
        long membershipId = Long.parseLong(scanner.nextLine().strip());

        membershipUseCase.findPaymentsByMembershipId(membershipId)
                .forEach(payment -> System.out.printf(
                        "%s | %.2f PLN | %s | %s | %s%n",
                        payment.id(),
                        payment.amount(),
                        payment.paymentMethod(),
                        payment.paymentStatus(),
                        payment.createdAt()
                ));
    }
}
