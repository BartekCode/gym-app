package pl.fitness.application.service;

import pl.fitness.application.dto.AccessEntryView;
import pl.fitness.application.port.in.AccessUseCase;
import pl.fitness.application.port.out.AccessRepository;
import pl.fitness.application.port.out.ClientRepository;
import pl.fitness.application.port.out.MembershipRepository;
import pl.fitness.domain.model.access.AccessEntry;
import pl.fitness.domain.model.client.Client;
import pl.fitness.domain.model.membership.Membership;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class AccessService implements AccessUseCase {

    private final ClientRepository clientRepository;
    private final MembershipRepository membershipRepository;
    private final AccessRepository accessRepository;

    public AccessService(
            ClientRepository clientRepository,
            MembershipRepository membershipRepository,
            AccessRepository accessRepository) {

        this.clientRepository = clientRepository;
        this.membershipRepository = membershipRepository;
        this.accessRepository = accessRepository;
    }

    @Override
    public boolean registerEntry(long clientId) {

        Client client = findClient(clientId);

        LocalDateTime now = LocalDateTime.now();
        LocalDate date = now.toLocalDate();

        boolean granted = false;

        if (client.isActive()) {
            Optional<Membership> currentMembership =
                    membershipRepository.findCurrentByClientId(clientId);

            if (currentMembership.isPresent()) {
                Membership membership = currentMembership.get();

                if (membership.isValid(date)) {
                    if (membership.isSingleEntry()) {
                        membership.consumeEntry(date);
                        membershipRepository.save(membership);
                    }

                    granted = true;
                }
            }
        }

        accessRepository.save(new AccessEntry(
                clientId,
                now,
                granted
        ));

        return granted;
    }

    @Override
    public boolean canEnter(long clientId) {

        Client client = findClient(clientId);

        return client.isActive()
                && membershipRepository.findCurrentByClientId(clientId)
                .map(m -> m.isValid(LocalDate.now()))
                .orElse(false);
    }

    @Override
    public List<AccessEntryView> findAccessHistory(long clientId) {
        return accessRepository.findAllByClientId(clientId)
                .stream()
                .map(entry -> new AccessEntryView(
                        entry.id(),
                        entry.clientId(),
                        entry.attemptedAt(),
                        entry.granted()
                ))
                .toList();
    }

    private Client findClient(long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Klient nie istnieje"));
    }


}
