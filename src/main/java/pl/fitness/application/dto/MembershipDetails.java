package pl.fitness.application.dto;

import pl.fitness.domain.model.membership.MembershipStatus;
import pl.fitness.domain.model.membership.MembershipType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MembershipDetails(
        int id,
        MembershipType membershipType,
        MembershipStatus membershipStatus,
        BigDecimal price,
        LocalDate validFrom,
        LocalDate validUntil,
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
                        Czy ważny: %s
                        """,
                membershipType,
                displayStatus(),
                price,
                validFrom,
                validUntil,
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

    private String displayStatus() {
        if (membershipStatus == MembershipStatus.ACTIVE
                && !LocalDate.now().isBefore(validUntil)) {
            return "EXPIRED";
        }

        return membershipStatus.toString();
    }
}
