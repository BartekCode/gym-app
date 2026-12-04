package pl.fitness.domain.model.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Payment {
    private Long id;
    private final BigDecimal amount;
    private final PaymentMethod method;
    private PaymentStatus status;
    private boolean applied;
    private final LocalDateTime createdAt;
    private BigDecimal refundedAmount;

    public Payment(BigDecimal amount, PaymentMethod method, LocalDateTime createdAt) {
        this.amount = amount;
        this.method = method;
        this.createdAt = createdAt;
        this.status = PaymentStatus.PENDING;
    }

    public Payment(Long id, BigDecimal amount, PaymentMethod method, LocalDateTime createdAt, PaymentStatus status, boolean applied, BigDecimal refundedAmount) {
        this.amount = amount;
        this.method = method;
        this.createdAt = createdAt;
        this.status = status;
        this.id = id;
        this.applied = applied;
        this.refundedAmount = refundedAmount;
    }

    public BigDecimal getRefundedAmount() {
        return refundedAmount;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isApplied() {
        return applied;
    }

    public void confirm() {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Nie można potwierdzić płatności");
        }
        this.status = PaymentStatus.PAID;
    }

    public boolean isPaid() {
        return status == PaymentStatus.PAID;
    }

    public BigDecimal refund(LocalDate from, LocalDate to, LocalDate now) {
        if (status != PaymentStatus.PAID) {
            throw new IllegalStateException("Można zwrócić tylko opłaconą płatność");
        }

        long totalDays = to.toEpochDay() - from.toEpochDay();

        if (totalDays <= 0) {
            throw new IllegalArgumentException("Niepoprawny okres ważności karnetu");
        }

        long daysLeft = to.toEpochDay() - now.toEpochDay();

        if (daysLeft < 0) {
            daysLeft = 0;
        }

        if (daysLeft > totalDays) {
            daysLeft = totalDays;
        }

        BigDecimal refundAmount = amount
                .multiply(BigDecimal.valueOf(daysLeft))
                .divide(BigDecimal.valueOf(totalDays), 2, RoundingMode.HALF_UP);

        if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.status = PaymentStatus.REFUNDED;
        }

        this.refundedAmount = refundAmount;
        return refundAmount;
    }

    public void cancel() {
        if (!isPending()) {
            throw new IllegalStateException("Można anulować tylko oczekującą płatność");
        }

        this.status = PaymentStatus.CANCELLED;
    }

    public void apply() {
        if (!isPaid() || applied) {
            throw new IllegalStateException("Nie można rozliczyć płatności");
        }

        this.applied = true;
    }

    public boolean canBeApplied() {
        return isPaid() && !applied;
    }

    public boolean isPending() {
        return status == PaymentStatus.PENDING;
    }

}
