package pl.fitness.application.service;

import pl.fitness.application.dto.MembershipDetails;
import pl.fitness.application.dto.MembershipPlanView;
import pl.fitness.application.dto.PaymentView;
import pl.fitness.application.dto.PurchaseMembership;
import pl.fitness.application.port.in.MembershipUseCase;
import pl.fitness.application.port.out.ClientRepository;
import pl.fitness.application.port.out.MembershipRepository;
import pl.fitness.domain.exception.ClientNotFoundException;
import pl.fitness.domain.model.client.Client;
import pl.fitness.domain.model.membership.Membership;
import pl.fitness.domain.model.membership.MembershipPlan;
import pl.fitness.domain.model.membership.MembershipStatus;
import pl.fitness.domain.model.membership.MembershipType;
import pl.fitness.domain.model.payment.Payment;
import pl.fitness.domain.model.payment.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MembershipService implements MembershipUseCase {
    private final ClientRepository clientRepository;
    private final MembershipRepository membershipRepository;
    private final Map<MembershipType, MembershipPlan> membershipPlans;

    public MembershipService(
            ClientRepository clientRepository, MembershipRepository membershipRepository,
            Map<MembershipType, MembershipPlan> membershipPlans) {

        this.clientRepository = clientRepository;
        this.membershipRepository = membershipRepository;
        this.membershipPlans = Map.copyOf(membershipPlans);
    }

    @Override
    public void purchase(PurchaseMembership command) {
        Client client = findClient(command.clientId());

        if (!client.isActive()) {
            throw new IllegalStateException("Przed zakupem karnetu należy aktywować konto klienta");
        }

        LocalDate today = LocalDate.now();
        boolean blocksPurchase = membershipRepository
                .findCurrentByClientId(client.getId())
                .filter(membership ->
                        membership.isValid(today)
                                || membership.getMembershipStatus() == MembershipStatus.SUSPENDED
                                || membership.getPayments().stream()
                                .anyMatch(payment -> payment.isPending()))
                .isPresent();

        if (blocksPurchase) {
            throw new IllegalStateException(
                    "Klient ma ważny lub zawieszony karnet albo oczekującą płatność");
        }

        MembershipPlan plan = membershipPlans.get(command.membershipType());

        if (plan == null) {
            throw new IllegalArgumentException("Wybrany plan nie istnieje");
        }

        Membership membership = new Membership(client.getId(), plan);

        membership.createPayment(
                command.paymentMethod(),
                LocalDateTime.now()
        );

        membershipRepository.save(membership);
    }

    @Override
    public void confirmPayment(long clientId) {
        Membership membership = getMembership(clientId);
        membership.confirmPayment(LocalDate.now());
        membershipRepository.save(membership);
    }

    @Override
    public void extend(long clientId, PaymentMethod paymentMethod) {
        Membership membership = getMembership(clientId);

        membership.requestExtension(
                paymentMethod,
                LocalDateTime.now()
        );

        membershipRepository.save(membership);
    }

    @Override
    public void suspend(long clientId) {
        Membership membership = getMembership(clientId);

        membership.suspend(LocalDate.now());

        membershipRepository.save(membership);
    }

    @Override
    public void resume(long clientId) {
        Membership membership = getMembership(clientId);
        membership.resume(LocalDate.now());
        membershipRepository.save(membership);
    }

    public List<MembershipPlanView> findAllMembershipPlans() {
        return membershipPlans.values()
                .stream()
                .map(plan -> new MembershipPlanView(plan.membershipType(), plan.price(), plan.duration()))
                .toList();
    }

    private Client findClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException());
    }

    private Membership getMembership(Long clientId) {
        return membershipRepository.findCurrentByClientId(clientId)
                .orElseThrow(() -> new IllegalStateException("Klient nie posiada aktualnego karnetu"));
    }

    @Override
    public MembershipDetails findMembershipByClientId(long clientId) {
        return toMembershipDetails(getMembership(clientId));
    }

    @Override
    public List<MembershipDetails> findMembershipHistory(long clientId) {
        findClient(clientId);

        return membershipRepository.findAllByClientId(clientId)
                .stream()
                .map(membership -> toMembershipDetails(membership))
                .toList();
    }

    @Override
    public List<PaymentView> findPaymentsByMembershipId(long membershipId) {
        return membershipRepository.findById(membershipId)
                .orElseThrow(() -> new IllegalArgumentException("Karnet nie istnieje"))
                .getPayments()
                .stream()
                .map(payment -> toPaymentView(payment))
                .toList();
    }

    private MembershipDetails toMembershipDetails(Membership membership) {
        return new MembershipDetails(
                membership.getId(),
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
        List<PaymentView> payments = new ArrayList<>();

        for (Membership membership : membershipRepository.findAllByClientId(clientId)) {
            for (Payment payment : membership.getPayments()) {
                payments.add(toPaymentView(payment));
            }
        }

        return payments;
    }

    @Override
    public BigDecimal cancelMembership(long clientId) {
        Membership membership = getMembership(clientId);

        BigDecimal refundAmount = membership.cancel();

        membershipRepository.save(membership);

        return refundAmount;
    }

    @Override
    public void cancelPayment(long clientId) {
        Membership membership = getMembership(clientId);

        membership.cancelPayment();

        membershipRepository.save(membership);
    }

    private PaymentView toPaymentView(Payment p) {
        return new PaymentView(
                p.getId(),
                p.getAmount(),
                p.getMethod(),
                p.getStatus(),
                p.getCreatedAt()
        );
    }
}
