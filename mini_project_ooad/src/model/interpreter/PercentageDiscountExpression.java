package model.interpreter;

public class PercentageDiscountExpression implements DiscountExpression {
    private final double percentage;

    public PercentageDiscountExpression(double percentage) {
        this.percentage = percentage;
    }

    @Override
    public double interpret(double amount) {
        return amount - (amount * percentage / 100.0);
    }
}
