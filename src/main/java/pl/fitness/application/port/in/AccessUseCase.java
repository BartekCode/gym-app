package pl.fitness.application.port.in;

import pl.fitness.application.dto.AccessEntryView;

import java.util.List;

public interface AccessUseCase {

    boolean canEnter(long clientId);

    boolean registerEntry(long clientId);

    List<AccessEntryView> findAccessHistory(long clientId);
}
