package pl.fitness.application.dto;

import pl.fitness.domain.model.membership.MembershipType;

import java.math.BigDecimal;

public record MembershipPlanView(
        MembershipType membershipType,
        BigDecimal price,
        int durationDays
) {

    @Override
    public String toString() {
        return String.format(
                "%s | %s PLN | %s",
                membershipType,
                price,
                durationDays
        );
    }
}
