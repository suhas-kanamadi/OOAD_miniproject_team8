package model.payment;

public interface PaymentGateway {
    Payment process(double amount, String userReference);
}
