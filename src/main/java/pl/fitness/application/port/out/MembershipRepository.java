package pl.fitness.application.port.out;

import pl.fitness.domain.model.membership.Membership;

import java.util.List;
import java.util.Optional;

public interface MembershipRepository {

    Membership save(Membership membership);

    Optional<Membership> findById(long id);

    Optional<Membership> findCurrentByClientId(long clientId);

    List<Membership> findAllByClientId(long clientId);
}
