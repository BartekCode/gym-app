package pl.fitness.application.dto;

import pl.fitness.domain.model.membership.MembershipStatus;
import pl.fitness.domain.model.membership.MembershipType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MembershipDetails(
        long id,
        MembershipType membershipType,
        MembershipStatus membershipStatus,
        BigDecimal price,
        LocalDate validFrom,
        LocalDate validUntil,
        LocalDate suspendedAt,
        boolean valid
) {

    @Override
    public String toString() {
        return String.format("""
                        ===== SZCZEGÓŁY KARNETU =====
                        Rodzaj: %s
                        Status: %s
                        Cena: %s PLN
                        Ważny od: %s
                        Ważny do: %s
                        Zamrożony od: %s
                        Czy ważny: %s
                        """,
                membershipType,
                membershipStatus,
                price,
                validFrom,
                validUntil,
                suspendAtString(suspendedAt),
                isValidString(valid)
        );
    }

    private String isValidString(boolean valid) {
        if (valid) {
            return "TAK";
        } else {
            return "NIE";
        }
    }

    private String suspendAtString(LocalDate date) {
        if (date == null) {
            return "-";
        } else {
            return date.toString();
        }
    }
}
