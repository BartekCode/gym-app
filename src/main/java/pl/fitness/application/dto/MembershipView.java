package pl.fitness.application.dto;

import pl.fitness.domain.model.membership.MembershipType;

import java.math.BigDecimal;
import java.time.Period;

public record MembershipView(MembershipType membershipType,
                             BigDecimal price,
                             Period duration) {
}
