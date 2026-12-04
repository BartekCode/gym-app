package pl.fitness.adapter.cli.out;

import pl.fitness.application.port.out.MembershipRepository;
import pl.fitness.domain.model.membership.Membership;
import pl.fitness.domain.model.membership.MembershipStatus;
import pl.fitness.domain.model.payment.Payment;

import java.util.*;

public class InMemoryMembershipRepository implements MembershipRepository {
    private final Map<Long, Membership> memberships = new HashMap<>();
    private long membershipSequence = 0L;
    private long paymentSequence = 0L;

    @Override
    public Membership save(Membership membership) {

        Long membershipId = membership.getId() == null ? ++membershipSequence : membership.getId();

        List<Payment> payments = membership.getPayments()
                .stream()
                .map((Payment payment)-> assignPaymentId(payment))
                .toList();

        Membership savedMembership = new Membership(
                membershipId,
                membership.getClientId(),
                membership.getMembershipPlan(),
                membership.getMembershipStatus(),
                membership.getValidFrom(),
                membership.getValidUntil(),
                payments,
                membership.getSuspendedAt()
        );
        memberships.put(membershipId, savedMembership);

        return savedMembership;
    }

    @Override
    public Optional<Membership> findById(long id) {
        return Optional.ofNullable(memberships.get(id));
    }

    @Override
    public Optional<Membership> findCurrentByClientId(long clientId) {
        return memberships.values()
                .stream()
                .filter((Membership membership) -> membership.getClientId() == clientId)
                .filter(membership -> membership.getMembershipStatus() != MembershipStatus.CANCELLED)
                .filter(membership -> membership.getMembershipStatus() != MembershipStatus.USED)
                .max(Comparator.comparing((Membership membership) -> membership.getId()));
    }

    @Override
    public List<Membership> findAllByClientId(long clientId) {
        return memberships.values()
                .stream()
                .filter((Membership membership) -> membership.getClientId() == clientId)
                .toList();
    }

    private Payment assignPaymentId(Payment payment) {
        if (payment.getId() != null) {
            return payment;
        }

        return new Payment(
                ++paymentSequence,
                payment.getAmount(),
                payment.getMethod(),
                payment.getCreatedAt(),
                payment.getStatus(),
                payment.isApplied(),
                payment.getRefundedAmount()
        );
    }
}
