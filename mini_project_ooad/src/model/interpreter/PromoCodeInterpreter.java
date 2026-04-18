package model.interpreter;

public final class PromoCodeInterpreter {
    private PromoCodeInterpreter() {
    }

    public static double apply(String promoCode, double amount) {
        if (promoCode == null || promoCode.isBlank()) {
            return amount;
        }

        DiscountExpression expression;
        switch (promoCode.trim().toUpperCase()) {
            case "DISC10":
                expression = new PercentageDiscountExpression(10);
                break;
            case "FLAT50":
                expression = new FlatDiscountExpression(50);
                break;
            default:
                return amount;
        }
        return expression.interpret(amount);
    }
}
