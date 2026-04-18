package model.interpreter;

public class FlatDiscountExpression implements DiscountExpression {
    private final double discount;

    public FlatDiscountExpression(double discount) {
        this.discount = discount;
    }

    @Override
    public double interpret(double amount) {
        return Math.max(0.0, amount - discount);
    }
}
