package pl.fitness.application.port.in;

import pl.fitness.application.dto.MembershipDetails;
import pl.fitness.application.dto.MembershipPlanView;
import pl.fitness.application.dto.PaymentView;
import pl.fitness.application.dto.PurchaseMembership;
import pl.fitness.domain.model.payment.PaymentMethod;

import java.math.BigDecimal;
import java.util.List;

public interface MembershipUseCase {
    void purchase(PurchaseMembership command);
    void confirmPayment(int clientId);
    void extend(int clientId, PaymentMethod paymentMethod);
    List<MembershipPlanView> findAllMembershipPlans();
    MembershipDetails findMembershipByClientId(int clientId);
    List<PaymentView> findPaymentsByClientId(int clientId);
    BigDecimal cancelMembership(int clientId);
    void cancelPayment(int clientId);
    List<MembershipDetails> findMembershipHistory(int clientId);
}
