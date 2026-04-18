package model.payment;

public interface PaymentValidationHandler {
    void setNext(PaymentValidationHandler next);

    boolean validate(double amount, String userReference);
}
