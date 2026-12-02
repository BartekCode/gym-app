package pl.fitness.application.dto;

import pl.fitness.domain.model.membership.MembershipStatus;
import pl.fitness.domain.model.membership.MembershipType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MembershipDetails(
        MembershipType membershipType,
        MembershipStatus membershipStatus,
        BigDecimal price,
        LocalDate validFrom,
        LocalDate validUntil,
        LocalDate suspendedAt,
        boolean valid
) {}
