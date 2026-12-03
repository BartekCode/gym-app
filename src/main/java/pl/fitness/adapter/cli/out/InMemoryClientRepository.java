package pl.fitness.adapter.cli.out;

import pl.fitness.application.port.out.ClientRepository;
import pl.fitness.domain.model.client.Client;
import pl.fitness.domain.model.membership.Membership;
import pl.fitness.domain.model.payment.Payment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryClientRepository implements ClientRepository {

    private final Map<Long, Client> clients = new HashMap<>();
    private long sequence = 0L;
    private long paymentSequence = 0L;

    @Override
    public Client save(Client client) {

        Long clientId = client.getId() == null
                ? ++sequence
                : client.getId();

        Client savedClient = new Client(
                client.getFirstName(),
                client.getLastName(),
                client.getEmail(),
                client.getPassword(),
                clientId,
                client.getClientStatus(),
                assignPaymentIds(client.getMembership())
        );

        clients.put(clientId, savedClient);

        return savedClient;
    }

    @Override
    public Optional<Client> findById(Long id) {
        return Optional.ofNullable(clients.get(id));
    }

    @Override
    public boolean existsByEmail(String email) {
        return clients.values()
                .stream()
                .anyMatch(client -> client.getEmail().equals(email));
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

        String value = query.strip().toLowerCase();

        return clients.values()
                .stream()
                .filter(client ->
                        client.getFirstName().toLowerCase().contains(value)
                                || client.getLastName().toLowerCase().contains(value)
                                || client.getEmail().toLowerCase().contains(value))
                .toList();
    }

    private Membership assignPaymentIds(Membership membership) {

        if (membership == null) {
            return null;
        }

        List<Payment> payments = membership.getPayments()
                .stream()
                .map(this::assignPaymentId)
                .toList();

        return new Membership(
                membership.getMembershipPlan(),
                membership.getMembershipStatus(),
                membership.getValidFrom(),
                membership.getValidUntil(),
                payments,
                membership.getSuspendedAt()
        );
    }

    private Payment assignPaymentId(Payment payment) {

        if (payment.getId() != null) {
            return payment;
        }

        return new Payment(
                ++paymentSequence,
                payment.getAmount(),
                payment.getMethod(),
                payment.getCreatedAt(),
                payment.getStatus(),
                payment.isApplied()
        );
    }
}
