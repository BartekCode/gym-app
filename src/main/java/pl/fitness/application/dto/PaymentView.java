package pl.fitness.application.dto;

import pl.fitness.domain.model.payment.PaymentMethod;
import pl.fitness.domain.model.payment.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentView(
        Long id,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        LocalDateTime createdAt
) {}
