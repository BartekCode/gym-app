package pl.fitness.application.service;

import pl.fitness.application.dto.ClientDetails;
import pl.fitness.application.dto.RegisterClient;
import pl.fitness.application.dto.UpdateClient;
import pl.fitness.application.port.in.ClientUseCase;
import pl.fitness.application.port.out.ClientRepository;
import pl.fitness.domain.exception.ClientNotFoundException;
import pl.fitness.domain.model.client.Client;

import java.util.List;

public class ClientService implements ClientUseCase {
    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public long register(RegisterClient command) {
        String email = command.email()
                .strip()
                .toLowerCase();

        if (clientRepository.existsByEmail(email)) {
            throw new IllegalStateException("Klient o podanym adresie email już istnieje");
        }

        Client client = new Client(
                command.firstName(),
                command.lastName(),
                email,
                command.password()
        );

        Client savedClient = clientRepository.save(client);

        return savedClient.getId();
    }

    @Override
    public void activate(long clientId) {
        Client client = findClient(clientId);
        client.activate();
        clientRepository.save(client);
    }

    @Override
    public void block(long clientId) {
        Client client = findClient(clientId);
        client.block();
        clientRepository.save(client);
    }

    @Override
    public void unblock(long clientId) {
        Client client = findClient(clientId);
        client.unblock();
        clientRepository.save(client);
    }

    @Override
    public void deactivate(long clientId) {
        Client client = findClient(clientId);
        client.deactivate();
        clientRepository.save(client);
    }

    private Client findClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException());
    }

    @Override
    public void update(UpdateClient command) {
        Client client = findClient(command.clientId());
        String email = command.email()
                .strip()
                .toLowerCase();

        boolean emailTaken = clientRepository.findByEmail(email)
                .filter(existing -> !existing.equals(client))
                .isPresent();

        if (emailTaken) {
            throw new IllegalStateException("Email jest już zajęty");
        }

        client.updateDetails(
                command.firstName(),
                command.lastName(),
                email
        );

        clientRepository.save(client);
    }

    @Override
    public List<ClientDetails> findAll() {
        return clientRepository.findAll()
                .stream()
                .map(client -> toDetails(client))
                .toList();
    }

    @Override
    public ClientDetails findById(long clientId) {
        return toDetails(findClient(clientId));
    }

    @Override
    public List<ClientDetails> search(String query) {
        return clientRepository.search(query)
                .stream()
                .map(client -> toDetails(client))
                .toList();
    }

    private ClientDetails toDetails(Client client) {
        return new ClientDetails(
                client.getId(),
                client.getFirstName(),
                client.getLastName(),
                client.getEmail(),
                client.getClientStatus()
        );
    }
}
