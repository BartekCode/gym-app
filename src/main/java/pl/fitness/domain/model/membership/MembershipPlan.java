package pl.fitness.domain.model.membership;

import java.math.BigDecimal;
import java.time.Period;

public record MembershipPlan(
        MembershipType membershipType,
        BigDecimal price,
        Period duration
) {
    public MembershipPlan(MembershipType membershipType, BigDecimal price, Period duration) {
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cena musi być dodatnia");
        }

        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("Niepoprawny okres ważności");
        }

        this.membershipType = membershipType;
        this.price = price;
        this.duration = duration;
    }
}
