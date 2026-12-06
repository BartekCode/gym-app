package pl.fitness.application.port.in;

import pl.fitness.application.dto.AccessEntryView;

import java.util.List;

public interface AccessUseCase {
    boolean canEnter(int clientId);
    boolean registerEntry(int clientId);
    List<AccessEntryView> findAccessHistory(int clientId);
}
