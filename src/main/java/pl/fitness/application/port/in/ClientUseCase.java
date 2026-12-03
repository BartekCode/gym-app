package pl.fitness.application.port.in;

import pl.fitness.application.dto.ClientDetails;
import pl.fitness.application.dto.RegisterClient;
import pl.fitness.application.dto.UpdateClient;

import java.util.List;

public interface ClientUseCase {
    Long register(RegisterClient registerClient);

    void updateClient(UpdateClient updateClient);

    void activate(long clientId);

    void block(long clientId);

    void unblock(long clientId);

    void deactivate(long clientId);

    boolean canEnter(long clientId);

    void update(UpdateClient command);

    List<ClientDetails> findAll();

    ClientDetails findById(long clientId);

    List<ClientDetails> search(String query);
}
