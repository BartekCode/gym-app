package pl.fitness.application.service;

import pl.fitness.application.dto.MembershipDetails;
import pl.fitness.application.dto.MembershipView;
import pl.fitness.application.dto.PaymentView;
import pl.fitness.application.dto.PurchaseMembership;
import pl.fitness.application.port.in.MembershipUseCase;
import pl.fitness.application.port.out.ClientRepository;
import pl.fitness.domain.model.client.Client;
import pl.fitness.domain.model.membership.Membership;
import pl.fitness.domain.model.membership.MembershipPlan;
import pl.fitness.domain.model.membership.MembershipType;
import pl.fitness.domain.model.payment.PaymentMethod;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class MembershipService implements MembershipUseCase {

    private final ClientRepository clientRepository;
    private final Map<MembershipType, MembershipPlan> membershipPlans;
    private static final String CLIENT_NOT_EXISTS = "Klient nie istnieje";

    public MembershipService(
            ClientRepository clientRepository,
            Map<MembershipType, MembershipPlan> membershipPlans) {

        this.clientRepository = clientRepository;
        this.membershipPlans = Map.copyOf(membershipPlans);
    }

    @Override
    public void purchase(PurchaseMembership command) {

        Client client = clientRepository
                .findById(command.clientId())
                .orElseThrow(() -> new IllegalArgumentException(CLIENT_NOT_EXISTS));

        MembershipPlan plan = membershipPlans.get(command.membershipType());

        if (plan == null) {
            throw new IllegalArgumentException("Wybrany plan nie istnieje");
        }

        Membership membership = new Membership(plan);

        membership.createPayment(
                command.paymentMethod(),
                LocalDateTime.now()
        );

        client.assignMembership(membership);

        clientRepository.save(client);
    }

    @Override
    public void confirmPayment(Long clientId) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException(CLIENT_NOT_EXISTS));

        Membership membership = client.getMembership();

        if (membership == null) {
            throw new IllegalStateException("Klient nie posiada karnetu");
        }

        membership.confirmPayment(LocalDate.now());

        clientRepository.save(client);
    }

    @Override
    public void extend(Long clientId, PaymentMethod paymentMethod) {
        Client client = findClient(clientId);

        getMembership(client).requestExtension(
                paymentMethod,
                LocalDateTime.now()
        );

        clientRepository.save(client);
    }

    @Override
    public void suspend(Long clientId) {
        Client client = findClient(clientId);

        getMembership(client).suspend(LocalDate.now());

        clientRepository.save(client);
    }

    @Override
    public void resume(Long clientId) {
        Client client = findClient(clientId);

        getMembership(client).resume(LocalDate.now());

        clientRepository.save(client);
    }

    public List<MembershipView> findAllMembershipPlans() {
        return membershipPlans.values()
                .stream()
                .map(plan -> new MembershipView(plan.membershipType(), plan.price(), plan.duration()))
                .toList();
    }

    private Client findClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException(CLIENT_NOT_EXISTS));
    }

    private Membership getMembership(Client client) {
        if (client.getMembership() == null) {
            throw new IllegalStateException(
                    "Klient nie posiada karnetu");
        }

        return client.getMembership();
    }

    @Override
    public MembershipDetails findMembershipByClientId(long clientId) {

        Client client = findClient(clientId);
        Membership membership = getMembership(client);

        return new MembershipDetails(
                membership.getMembershipPlan().membershipType(),
                membership.getMembershipStatus(),
                membership.getMembershipPlan().price(),
                membership.getValidFrom(),
                membership.getValidUntil(),
                membership.getSuspendedAt(),
                membership.isValid(LocalDate.now())
        );
    }

    @Override
    public List<PaymentView> findPaymentsByClientId(long clientId) {

        Client client = findClient(clientId);

        return client.getMembership().getPayments()
                .stream()
                .map(p -> new PaymentView(p.getId(), p.getAmount(), p.getMethod(), p.getStatus(), p.getCreatedAt()))
                .toList();
    }
}
