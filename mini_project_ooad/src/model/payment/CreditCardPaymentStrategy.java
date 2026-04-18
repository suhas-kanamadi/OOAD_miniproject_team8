package model.payment;

import model.catalog.PaymentStatus;

public class CreditCardPaymentStrategy implements PaymentStrategy {
    private final String cardNumber;
    private final String cvv;
    private final PaymentGateway gateway;
    private final PaymentValidationHandler validationChain;

    public CreditCardPaymentStrategy(String cardNumber, String cvv, PaymentGateway gateway, PaymentValidationHandler validationChain) {
        this.cardNumber = cardNumber;
        this.cvv = cvv;
        this.gateway = gateway;
        this.validationChain = validationChain;
    }

    @Override
    public Payment pay(double amount) {
        String reference = cardNumber + "-" + cvv;
        if (!validationChain.validate(amount, reference)) {
            return new Payment("PAY-" + System.nanoTime(), amount, PaymentStatus.FAILURE, "VALIDATION_FAILED");
        }
        return gateway.process(amount, reference);
    }
}
