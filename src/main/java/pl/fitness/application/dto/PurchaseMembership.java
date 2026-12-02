package pl.fitness.application.dto;

import pl.fitness.domain.model.membership.MembershipType;
import pl.fitness.domain.model.payment.PaymentMethod;

public record PurchaseMembership(
        Long clientId,
        MembershipType membershipType,
        PaymentMethod paymentMethod
) {
}
