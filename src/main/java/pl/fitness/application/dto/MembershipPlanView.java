package pl.fitness.application.dto;

import pl.fitness.domain.model.membership.MembershipType;

import java.math.BigDecimal;
import java.time.Period;

public record MembershipPlanView(
        MembershipType membershipType,
        BigDecimal price,
        Period duration
) {

    @Override
    public String toString() {
        return String.format(
                "%s | %s PLN | %s",
                membershipType,
                price,
                duration
        );
    }
}
