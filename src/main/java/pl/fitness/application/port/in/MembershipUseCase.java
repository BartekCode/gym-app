package pl.fitness.application.port.in;

import pl.fitness.application.dto.MembershipDetails;
import pl.fitness.application.dto.MembershipView;
import pl.fitness.application.dto.PaymentView;
import pl.fitness.application.dto.PurchaseMembership;
import pl.fitness.domain.model.payment.PaymentMethod;

import java.math.BigDecimal;
import java.util.List;

public interface MembershipUseCase {

    void purchase(PurchaseMembership command);

    void confirmPayment(long clientId);

    void extend(long clientId, PaymentMethod paymentMethod);

    void suspend(long clientId);

    void resume(long clientId);

    List<MembershipView> findAllMembershipPlans();

    MembershipDetails findMembershipByClientId(long clientId);

    List<PaymentView> findPaymentsByClientId(long clientId);

    BigDecimal cancelMembership(long clientId);

    void cancelPayment(long clientId);

    List<MembershipDetails> findMembershipHistory(long clientId);

    List<PaymentView> findPaymentsByMembershipId(long membershipId);
}
