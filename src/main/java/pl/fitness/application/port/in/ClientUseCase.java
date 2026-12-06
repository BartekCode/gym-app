package pl.fitness.application.port.in;

import pl.fitness.application.dto.ClientDetails;
import pl.fitness.application.dto.RegisterClient;
import pl.fitness.application.dto.UpdateClient;

import java.util.List;

public interface ClientUseCase {
    int register(RegisterClient registerClient);
    void activate(int clientId);
    void block(int clientId);
    void unblock(int clientId);
    void deactivate(int clientId);
    void update(UpdateClient command);
    List<ClientDetails> findAll();
    ClientDetails findById(int clientId);
    List<ClientDetails> search(String query);
}
