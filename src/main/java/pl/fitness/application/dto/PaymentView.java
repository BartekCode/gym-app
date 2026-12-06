package pl.fitness.application.dto;

import pl.fitness.domain.model.payment.PaymentMethod;
import pl.fitness.domain.model.payment.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentView(
        Integer id,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        LocalDateTime createdAt
) {

    @Override
    public String toString() {
        return String.format(
                "%s | %.2f PLN | %s | %s | %s",
                id,
                amount,
                paymentMethod,
                paymentStatus,
                createdAt
        );
    }
}
