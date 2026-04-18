package model.payment;

public class UserReferenceValidationHandler extends BaseValidationHandler {
    @Override
    public boolean validate(double amount, String userReference) {
        return userReference != null && !userReference.isBlank() && validateNext(amount, userReference);
    }
}
