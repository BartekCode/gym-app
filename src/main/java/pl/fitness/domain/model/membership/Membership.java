package pl.fitness.domain.model.membership;

import pl.fitness.domain.model.payment.Payment;
import pl.fitness.domain.model.payment.PaymentMethod;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Membership {
    private final MembershipPlan membershipPlan;
    private MembershipStatus membershipStatus;
    private LocalDate validFrom;
    private LocalDate validUntil;
    private final List<Payment> payments;
    private LocalDate suspendedAt;

    public Membership(MembershipPlan membershipPlan) {
        this.membershipPlan = membershipPlan;
        this.membershipStatus = MembershipStatus.PENDING;
        this.payments = new ArrayList<>();
    }

    public Membership(MembershipPlan membershipPlan, MembershipStatus membershipStatus, LocalDate validFrom, LocalDate validUntil, List<Payment> payments, LocalDate suspendedAt) {
        this.membershipPlan = membershipPlan;
        this.membershipStatus = membershipStatus;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.payments = payments;
        this.suspendedAt = suspendedAt;

    }

    public LocalDate getSuspendedAt() {
        return suspendedAt;
    }

    public MembershipPlan getMembershipPlan() {
        return membershipPlan;
    }

    public MembershipStatus getMembershipStatus() {
        return membershipStatus;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    private void activate(LocalDate date) {
        if (membershipStatus != MembershipStatus.PENDING) {
            throw new IllegalStateException("Nie można aktywować karnetu");
        }

        if (!isPaid()) {
            throw new IllegalStateException("Karnet nie został opłacony");
        }

        this.membershipStatus = MembershipStatus.ACTIVE;
        this.validFrom = date;
        this.validUntil = date.plus(membershipPlan.duration());
    }

    public void resume(LocalDate date) {
        if (membershipStatus != MembershipStatus.SUSPENDED) {
            throw new IllegalStateException("Karnet nie jest zawieszony");
        }

        if (date.isBefore(suspendedAt)) {
            throw new IllegalArgumentException("Niepoprawna data wznowienia");
        }

        long suspendedDays = ChronoUnit.DAYS.between(suspendedAt, date);

        this.validUntil = validUntil.plusDays(suspendedDays);
        this.suspendedAt = null;
        this.membershipStatus = MembershipStatus.ACTIVE;
    }

    public void suspend(LocalDate date) {
        if (!isValid(date)) {
            throw new IllegalStateException("Można zawiesić tylko ważny karnet");
        }

        if (payments.stream().anyMatch(Payment::isPending)) {
            throw new IllegalStateException("Najpierw rozlicz oczekującą płatność");
        }

        this.suspendedAt = date;
        this.membershipStatus = MembershipStatus.SUSPENDED;
    }

    public void cancel() {
        if (isValid(LocalDate.now())) {
            //TODO refund jezeli sie nalezy
        }
        this.membershipStatus = MembershipStatus.CANCELLED;
    }

    private void extend(Payment payment, LocalDate date) {
        if (!payments.contains(payment)) {
            throw new IllegalArgumentException("Płatność nie należy do członkostwa");
        }

        if (!payment.canBeApplied()) {
            throw new IllegalStateException("Nie można rozliczyć płatności");
        }

        if (membershipStatus != MembershipStatus.ACTIVE) {
            throw new IllegalStateException("Nie można przedłużyć karnetu");
        }

        LocalDate baseDate = validUntil.isBefore(date)
                ? date
                : validUntil;

        LocalDate newValidUntil = baseDate.plus(membershipPlan.duration());

        payment.apply();

        if (!date.isBefore(validUntil)) {
            this.validFrom = date;
        }

        this.validUntil = newValidUntil;
    }

    public boolean isValid(LocalDate date) {
        return membershipStatus == MembershipStatus.ACTIVE
                && !date.isBefore(validFrom)
                && date.isBefore(validUntil);
    }

    private boolean isPaid() {
        return payments.stream()
                .anyMatch(Payment::canBeApplied);
    }

    public Payment createPayment(
            PaymentMethod paymentMethod,
            LocalDateTime date) {

        if (payments.stream().anyMatch(Payment::isPending)) {
            throw new IllegalStateException("Istnieje już oczekująca płatność");
        }

        Payment payment = new Payment(
                membershipPlan.price(),
                paymentMethod,
                date
        );

        payments.add(payment);

        return payment;
    }

    public void confirmPayment(LocalDate date) {

        if (membershipStatus != MembershipStatus.PENDING
                && membershipStatus != MembershipStatus.ACTIVE) {
            throw new IllegalStateException("Nie można potwierdzić płatności");
        }

        Payment payment = payments.stream()
                .filter(Payment::isPending)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Brak oczekującej płatności"));

        payment.confirm();

        if (membershipStatus == MembershipStatus.PENDING) {
            activate(date);
            payment.apply();
        } else {
            extend(payment, date);
        }
    }

    public void requestExtension(
            PaymentMethod paymentMethod,
            LocalDateTime date) {

        if (membershipStatus != MembershipStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Nie można przedłużyć karnetu");
        }

        createPayment(paymentMethod, date);
    }

}
