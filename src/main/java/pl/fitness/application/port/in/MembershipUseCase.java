package pl.fitness.application.port.in;

import pl.fitness.application.dto.MembershipDetails;
import pl.fitness.application.dto.MembershipView;
import pl.fitness.application.dto.PaymentView;
import pl.fitness.application.dto.PurchaseMembership;
import pl.fitness.domain.model.payment.PaymentMethod;

import java.util.List;

public interface MembershipUseCase {

    void purchase(PurchaseMembership command);

    void confirmPayment(Long clientId);

    void extend(Long clientId, PaymentMethod paymentMethod);

    void suspend(Long clientId);

    void resume(Long clientId);

    List<MembershipView> findAllMembershipPlans();

    MembershipDetails findMembershipByClientId(long clientId);

    List<PaymentView> findPaymentsByClientId(long clientId);
}
