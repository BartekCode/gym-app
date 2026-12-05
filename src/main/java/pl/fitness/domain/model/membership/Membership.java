package pl.fitness.domain.model.membership;

import pl.fitness.domain.model.payment.Payment;
import pl.fitness.domain.model.payment.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Membership {
    private final Long id;
    private final Long clientId;
    private final MembershipPlan membershipPlan;
    private MembershipStatus membershipStatus;
    private LocalDate validFrom;
    private LocalDate validUntil;
    private final List<Payment> payments;
    private LocalDate suspendedAt;

    public Membership(Long clientId, MembershipPlan membershipPlan) {
        this.id = null;
        this.clientId = clientId;
        this.membershipPlan = membershipPlan;
        this.membershipStatus = MembershipStatus.PENDING;
        this.payments = new ArrayList<>();
    }

    public Membership(
            Long id,
            Long clientId,
            MembershipPlan membershipPlan,
            MembershipStatus membershipStatus,
            LocalDate validFrom,
            LocalDate validUntil,
            List<Payment> payments,
            LocalDate suspendedAt
    ) {
        this.id = id;
        this.clientId = clientId;
        this.membershipPlan = membershipPlan;
        this.membershipStatus = membershipStatus;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.payments = new ArrayList<>(payments);
        this.suspendedAt = suspendedAt;

    }

    public Long getId() {
        return id;
    }

    public Long getClientId() {
        return clientId;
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
        return List.copyOf(payments);
    }

    private void activate(LocalDate activationDate) {
        if (membershipStatus != MembershipStatus.PENDING) {
            throw new IllegalStateException("Nie można aktywować karnetu");
        }

        if (!isPaid()) {
            throw new IllegalStateException("Karnet nie został opłacony");
        }

        this.membershipStatus = MembershipStatus.ACTIVE;
        this.validFrom = activationDate;
        this.validUntil = activationDate.plusDays(membershipPlan.durationDays());
    }

    public void resume(LocalDate date) {
        if (membershipStatus != MembershipStatus.SUSPENDED) {
            throw new IllegalStateException("Karnet nie jest zawieszony");
        }

        if (date.isBefore(suspendedAt)) {
            throw new IllegalArgumentException("Niepoprawna data wznowienia");
        }

        long suspendedDays = date.toEpochDay() - suspendedAt.toEpochDay();

        this.validUntil = validUntil.plusDays(suspendedDays);
        this.suspendedAt = null;
        this.membershipStatus = MembershipStatus.ACTIVE;
    }

    public void suspend(LocalDate suspendDate) {
        if (isSingleEntry()) {
            throw new IllegalStateException("Operacja niedostępna dla karnetu jednorazowego");
        }

        if (!isValid(suspendDate)) {
            throw new IllegalStateException("Można zawiesić tylko ważny karnet");
        }

        if (hasPendingPayment()) {
            throw new IllegalStateException("Najpierw rozlicz oczekującą płatność");
        }

        this.suspendedAt = suspendDate;
        this.membershipStatus = MembershipStatus.SUSPENDED;
    }

    public BigDecimal cancel() {
        if (membershipStatus == MembershipStatus.USED) {
            throw new IllegalStateException("Nie można anulować wykorzystanego karnetu");
        }

        if (membershipStatus == MembershipStatus.CANCELLED) {
            throw new IllegalStateException("Karnet został już anulowany");
        }

        BigDecimal refundAmount = payments.stream()
                .filter((Payment payment) -> payment.isPaid())
                .max(Comparator.comparing(payment -> payment.getCreatedAt()))
                .map(payment -> payment.refund(
                        validUntil.minusDays(membershipPlan.durationDays()),
                        validUntil,
                        LocalDate.now()
                ))
                .orElse(BigDecimal.ZERO);

        payments.stream()
                .filter((Payment payment) -> payment.isPending())
                .forEach(payment -> payment.cancel());

        this.membershipStatus = MembershipStatus.CANCELLED;
        this.suspendedAt = null;
        return refundAmount;
    }

    private void extend(Payment payment, LocalDate confirmationDate) {
        if (isSingleEntry()) {
            throw new IllegalStateException("Operacja niedostępna dla karnetu jednorazowego");
        }

        if (!payments.contains(payment)) {
            throw new IllegalArgumentException("Płatność nie należy do członkostwa");
        }

        if (!payment.canBeApplied()) {
            throw new IllegalStateException("Nie można rozliczyć płatności");
        }

        if (membershipStatus != MembershipStatus.ACTIVE) {
            throw new IllegalStateException("Nie można przedłużyć karnetu");
        }

        LocalDate baseDate;
        if (validUntil.isBefore(confirmationDate)){
            baseDate = confirmationDate;
        } else {
            baseDate = validUntil;
        }

        LocalDate newValidUntil = baseDate.plusDays(membershipPlan.durationDays());

        payment.apply();

        if (!confirmationDate.isBefore(validUntil)) {
            this.validFrom = confirmationDate;
        }

        this.validUntil = newValidUntil;
    }

    public boolean isValid(LocalDate date) {
        return membershipStatus == MembershipStatus.ACTIVE
                && !date.isBefore(validFrom)
                && date.isBefore(validUntil);
    }

    public boolean blocksNewPurchase(LocalDate date) {
        return isValid(date)
                || membershipStatus == MembershipStatus.SUSPENDED
                || hasPendingPayment();
    }

    private boolean hasPendingPayment() {
        return payments.stream().anyMatch(payment -> payment.isPending());
    }

    private boolean isPaid() {
        return payments.stream().anyMatch((Payment payment) -> payment.canBeApplied());
    }

    public void createPayment(
            PaymentMethod paymentMethod,
            LocalDateTime date) {

        if (hasPendingPayment()) {
            throw new IllegalStateException("Istnieje już oczekująca płatność");
        }

        Payment payment = new Payment(
                membershipPlan.price(),
                paymentMethod,
                date
        );

        payments.add(payment);
    }

    public void confirmPayment(LocalDate confirmationDate) {
        if (membershipStatus != MembershipStatus.PENDING && membershipStatus != MembershipStatus.ACTIVE) {
            throw new IllegalStateException("Nie można potwierdzić płatności");
        }

        Payment payment = payments.stream()
                .filter((Payment p) -> p.isPending())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Brak oczekującej płatności"));

        payment.confirm();

        if (membershipStatus == MembershipStatus.PENDING) {
            activate(confirmationDate);
            payment.apply();
        } else {
            extend(payment, confirmationDate);
        }
    }

    public void cancelPayment() {
        if (membershipStatus != MembershipStatus.ACTIVE) {
            throw new IllegalStateException("Można anulować tylko płatność za przedłużenie karnetu");
        }

        Payment payment = payments.stream()
                .filter((Payment p) -> p.isPending())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Brak oczekującej płatności"));

        payment.cancel();
    }

    public void requestExtension(
            PaymentMethod paymentMethod,
            LocalDateTime date) {

        if (isSingleEntry()) {
            throw new IllegalStateException("Operacja niedostępna dla karnetu jednorazowego");
        }

        if (membershipStatus != MembershipStatus.ACTIVE) {
            throw new IllegalStateException("Nie można przedłużyć karnetu");
        }

        createPayment(paymentMethod, date);
    }

    public boolean isSingleEntry() {
        return membershipPlan.membershipType() == MembershipType.SINGLE_ENTRY;
    }

    public void consumeEntry(LocalDate date) {
        if (!isValid(date)) {
            throw new IllegalStateException("Karnet nie jest ważny");
        }

        if (isSingleEntry()) {
            this.membershipStatus = MembershipStatus.USED;
        }
    }

}
