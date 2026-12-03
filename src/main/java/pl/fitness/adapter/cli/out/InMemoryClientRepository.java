package pl.fitness.adapter.cli.out;

import pl.fitness.application.port.out.ClientRepository;
import pl.fitness.domain.model.client.Client;

import java.util.*;

public class InMemoryClientRepository implements ClientRepository {

    private final Map<Long, Client> clients = new HashMap<>();
    private long sequence = 0L;

    @Override
    public Client save(Client client) {

        if (client.getId() == null) {
            client = new Client(
                    client.getFirstName(),
                    client.getLastName(),
                    client.getEmail(),
                    client.getPassword(),
                    ++sequence,
                    client.getClientStatus()
            );
        }

        clients.put(client.getId(), client);

        return client;
    }

    @Override
    public Optional<Client> findById(long id) {
        return Optional.ofNullable(clients.get(id));
    }

    @Override
    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    @Override
    public List<Client> findAll() {
        return clients.values()
                .stream()
                .toList();
    }

    @Override
    public Optional<Client> findByEmail(String email) {
        return clients.values()
                .stream()
                .filter(client -> client.getEmail().equals(email))
                .findFirst();
    }

    @Override
    public List<Client> search(String query) {

        String value = query.strip().toLowerCase(Locale.ROOT);

        return clients.values()
                .stream()
                .filter(client ->
                        client.getFirstName().toLowerCase(Locale.ROOT).contains(value)
                                || client.getLastName().toLowerCase(Locale.ROOT).contains(value)
                                || client.getEmail().toLowerCase(Locale.ROOT).contains(value))
                .toList();
    }
}
