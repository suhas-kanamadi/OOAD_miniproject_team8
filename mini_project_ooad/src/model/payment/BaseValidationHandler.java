package model.payment;

public abstract class BaseValidationHandler implements PaymentValidationHandler {
    private PaymentValidationHandler next;

    @Override
    public void setNext(PaymentValidationHandler next) {
        this.next = next;
    }

    protected boolean validateNext(double amount, String userReference) {
        if (next == null) {
            return true;
        }
        return next.validate(amount, userReference);
    }
}
