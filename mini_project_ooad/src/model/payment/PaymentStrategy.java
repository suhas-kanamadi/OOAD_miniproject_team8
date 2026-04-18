package model.payment;

public interface PaymentStrategy {
    Payment pay(double amount);
}
