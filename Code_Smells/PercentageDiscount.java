public class PercentageDiscount implements DiscountStrategy {
    @Override
    public double apply(double price, double percentage) {
        return price * (1.0 - percentage);
    }
}
