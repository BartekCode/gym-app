package pl.fitness.application.port.in;

import pl.fitness.application.dto.ClientDetails;
import pl.fitness.application.dto.RegisterClient;
import pl.fitness.application.dto.UpdateClient;

import java.util.List;

public interface ClientUseCase {
    Long register(RegisterClient registerClient);

    void updateClient(UpdateClient updateClient);

    void activate(Long clientId);

    void block(Long clientId);

    void unblock(Long clientId);

    void deactivate(Long clientId);

    boolean canEnter(Long clientId);

    void update(UpdateClient command);

    List<ClientDetails> findAll();

    ClientDetails findById(Long clientId);

    List<ClientDetails> search(String query);
}
