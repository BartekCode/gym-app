package pl.fitness.application.service;

import pl.fitness.application.dto.ClientDetails;
import pl.fitness.application.dto.RegisterClient;
import pl.fitness.application.dto.UpdateClient;
import pl.fitness.application.port.in.ClientUseCase;
import pl.fitness.application.port.out.ClientRepository;
import pl.fitness.application.port.out.MembershipRepository;
import pl.fitness.application.port.out.PasswordHasher;
import pl.fitness.domain.model.client.Client;

import java.time.LocalDate;
import java.util.List;

public class ClientService implements ClientUseCase {

    private final MembershipRepository membershipRepository;
    private final ClientRepository clientRepository;
    private final PasswordHasher passwordHasher;

    public ClientService(
            MembershipRepository membershipRepository, ClientRepository clientRepository,
            PasswordHasher passwordHasher) {
        this.membershipRepository = membershipRepository;

        this.clientRepository = clientRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public Long register(RegisterClient command) {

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
                passwordHasher.hash(command.password())
        );

        Client savedClient = clientRepository.save(client);

        return savedClient.getId();
    }

    @Override
    public void updateClient(UpdateClient updateClient) {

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

    @Override
    public boolean canEnter(long clientId) {
        Client client = findClient(clientId);

        if (!client.isActive()) {
            return false;
        }

        return membershipRepository.findCurrentByClientId(clientId)
                .map(membership -> membership.isValid(LocalDate.now()))
                .orElse(false);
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
                .toLowerCase();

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
    public ClientDetails findById(long clientId) {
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
