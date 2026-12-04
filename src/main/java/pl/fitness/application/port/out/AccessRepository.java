package pl.fitness.application.port.out;

import pl.fitness.domain.model.access.AccessEntry;

import java.util.List;

public interface AccessRepository {

    AccessEntry save(AccessEntry accessEntry);

    List<AccessEntry> findAllByClientId(long clientId);
}
