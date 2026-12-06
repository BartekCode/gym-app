package pl.fitness.application.port.out;

import pl.fitness.domain.model.membership.Membership;

import java.util.List;
import java.util.Optional;

public interface MembershipRepository {
    Membership save(Membership membership);
    Optional<Membership> findCurrentByClientId(int clientId);
    List<Membership> findAllByClientId(int clientId);
}
