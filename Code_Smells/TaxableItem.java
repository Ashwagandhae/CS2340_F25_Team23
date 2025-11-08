public class TaxableItem extends Item {
    private double taxRatePercent;

    public TaxableItem(String name, double price, int quantity, DiscountStrategy discountStrategy, double discountAmount, double taxRatePercent) {
        super(name, price, quantity, discountStrategy, discountAmount);
        this.taxRatePercent = taxRatePercent;
    }

    public double getTaxRatePercent() {
        return taxRatePercent;
    }

    public void setTaxRatePercent(double taxRatePercent) {
        if (taxRatePercent >= 0) this.taxRatePercent = taxRatePercent;
    }

    public double getTax() {
        double baseTotal = super.getPrice();
        double tax = baseTotal * (taxRatePercent / 100.0);
        return tax;
    }
}
