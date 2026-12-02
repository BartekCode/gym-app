package pl.fitness.application.port.out;

import pl.fitness.domain.model.client.Client;

import java.util.List;
import java.util.Optional;

public interface ClientRepository {

    Client save(Client client);

    Optional<Client> findById(Long id);

    Optional<Client> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Client> findAll();

    List<Client> search(String query);
}
