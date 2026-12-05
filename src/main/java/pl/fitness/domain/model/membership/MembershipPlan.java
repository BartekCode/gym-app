package pl.fitness.domain.model.membership;

import java.math.BigDecimal;

public record MembershipPlan(
        MembershipType membershipType,
        BigDecimal price,
        int durationDays
) {
    public MembershipPlan(MembershipType membershipType, BigDecimal price, int durationDays) {
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cena musi być dodatnia");
        }

        if (durationDays <= 0) {
            throw new IllegalArgumentException("Okres ważności musi wynosić co najmniej 1 dzień");
        }

        this.membershipType = membershipType;
        this.price = price;
        this.durationDays = durationDays;
    }
}
