package model.payment;

public class PositiveAmountValidationHandler extends BaseValidationHandler {
    @Override
    public boolean validate(double amount, String userReference) {
        return amount > 0 && validateNext(amount, userReference);
    }
}
