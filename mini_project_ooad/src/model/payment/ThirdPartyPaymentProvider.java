package model.payment;

public class ThirdPartyPaymentProvider {
    public String makePayment(double amount, String accountRef) {
        if (amount <= 0 || accountRef == null || accountRef.isBlank()) {
            return "DECLINED";
        }
        return "TXN-" + System.nanoTime();
    }
}
