package pl.fitness.application.service;

import pl.fitness.application.dto.ClientDetails;
import pl.fitness.application.dto.RegisterClient;
import pl.fitness.application.dto.UpdateClient;
import pl.fitness.application.port.in.ClientUseCase;
import pl.fitness.application.port.out.ClientRepository;
import pl.fitness.application.port.out.PasswordHasher;
import pl.fitness.domain.model.client.Client;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class ClientService implements ClientUseCase {

    private final ClientRepository clientRepository;
    private final PasswordHasher passwordHasher;

    public ClientService(
            ClientRepository clientRepository,
            PasswordHasher passwordHasher) {

        this.clientRepository = clientRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public Long register(RegisterClient command) {

        String email = command.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        if (clientRepository.existsByEmail(email)) {
            throw new IllegalStateException("Klient o podanym adresie email już istnieje");
        }

        Client client = new Client(
                command.firstName(),
                command.lastName(),
                email,
                passwordHasher.hash(command.password())
        );

        Client savedClient = clientRepository.save(client);

        return savedClient.getId();
    }

    @Override
    public void updateClient(UpdateClient updateClient) {

    }

    @Override
    public void activate(Long clientId) {
        Client client = findClient(clientId);
        client.activate();
        clientRepository.save(client);
    }

    @Override
    public void block(Long clientId) {
        Client client = findClient(clientId);
        client.block();
        clientRepository.save(client);
    }

    @Override
    public void unblock(Long clientId) {
        Client client = findClient(clientId);
        client.unblock();
        clientRepository.save(client);
    }

    @Override
    public void deactivate(Long clientId) {
        Client client = findClient(clientId);
        client.deactivate();
        clientRepository.save(client);
    }

    @Override
    public boolean canEnter(Long clientId) {
        Client client = findClient(clientId);
        return client.canEnter(LocalDate.now());
    }

    private Client findClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Klient nie istnieje"));
    }

    @Override
    public void update(UpdateClient command) {

        Client client = findClient(command.clientId());

        String email = command.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        boolean emailTaken = clientRepository.findByEmail(email)
                .filter(existing -> !existing.getId().equals(client.getId()))
                .isPresent();

        if (emailTaken) {
            throw new IllegalStateException(
                    "Email jest już zajęty");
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
                .map(this::toDetails)
                .toList();
    }

    @Override
    public ClientDetails findById(Long clientId) {
        return toDetails(findClient(clientId));
    }

    @Override
    public List<ClientDetails> search(String query) {
        return clientRepository.search(query)
                .stream()
                .map(this::toDetails)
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
