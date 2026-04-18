package model.payment;

import java.util.Set;
import model.catalog.PaymentStatus;

public class PaymentProxy implements PaymentGateway {
    private final PaymentGateway paymentGateway;
    private final Set<String> blockedUsers;

    public PaymentProxy(PaymentGateway paymentGateway, Set<String> blockedUsers) {
        this.paymentGateway = paymentGateway;
        this.blockedUsers = blockedUsers;
    }

    @Override
    public Payment process(double amount, String userReference) {
        if (blockedUsers.contains(userReference)) {
            return new Payment("PAY-" + System.nanoTime(), amount, PaymentStatus.FAILURE, "BLOCKED");
        }
        return paymentGateway.process(amount, userReference);
    }
}
