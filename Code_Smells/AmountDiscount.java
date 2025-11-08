public class AmountDiscount implements DiscountStrategy {
    @Override
    public double apply(double price, double amount) {
        return price - amount;
    }
}
