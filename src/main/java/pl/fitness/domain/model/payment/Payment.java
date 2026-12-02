package pl.fitness.domain.model.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {
    private Long id;
    private final BigDecimal amount;
    private final PaymentMethod method;
    private PaymentStatus status;
    private boolean applied;
    private final LocalDateTime createdAt;

    public Payment(BigDecimal amount, PaymentMethod method, LocalDateTime createdAt) {
        this.amount = amount;
        this.method = method;
        this.createdAt = createdAt;
        this.status = PaymentStatus.PENDING;
    }

    public Payment(Long id, BigDecimal amount, PaymentMethod method, LocalDateTime createdAt, PaymentStatus status, boolean applied) {
        this.amount = amount;
        this.method = method;
        this.createdAt = createdAt;
        this.status = status;
        this.id = id;
        this.applied = applied;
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

    public void refund() {
        if (status != PaymentStatus.PAID) {
            throw new IllegalStateException("Płatność nie została opłacona");
        }
        this.status = PaymentStatus.REFUNDED;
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
