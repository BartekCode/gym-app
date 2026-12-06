package pl.fitness.adapter.cli.out;

import pl.fitness.application.port.out.AccessRepository;
import pl.fitness.domain.model.access.AccessEntry;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryAccessRepository implements AccessRepository {

    private final Map<Integer, AccessEntry> entries = new HashMap<>();
    private int sequence = 0;

    @Override
    public AccessEntry save(AccessEntry entry) {
        AccessEntry savedEntry = new AccessEntry(
                shouldBe3Argument(entry.id()),
                entry.clientId(),
                entry.attemptedAt(),
                entry.granted()
        );

        entries.put(savedEntry.id(), savedEntry);

        return savedEntry;
    }

    @Override
    public List<AccessEntry> findAllByClientId(int clientId) {
        return entries.values()
                .stream()
                .filter((AccessEntry entry) -> entry.clientId() == clientId)
                .sorted(Comparator.comparing((AccessEntry entry) -> entry.attemptedAt()).reversed())
                .toList();
    }

    private int shouldBe3Argument(Integer id){
        if (id == null) {
            return  ++sequence;
        } else {
            return id;
        }
    }
}
