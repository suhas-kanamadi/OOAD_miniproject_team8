package model.payment;

import model.catalog.PaymentStatus;

public class PaymentGatewayAdapter implements PaymentGateway {
    private final ThirdPartyPaymentProvider provider;

    public PaymentGatewayAdapter(ThirdPartyPaymentProvider provider) {
        this.provider = provider;
    }

    @Override
    public Payment process(double amount, String userReference) {
        String txn = provider.makePayment(amount, userReference);
        PaymentStatus status = "DECLINED".equals(txn) ? PaymentStatus.FAILURE : PaymentStatus.SUCCESS;
        return new Payment("PAY-" + System.nanoTime(), amount, status, txn);
    }
}
