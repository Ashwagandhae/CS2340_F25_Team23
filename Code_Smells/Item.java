public class Item {
    private String name;
    private double price;
    private int quantity;
    private DiscountStrategy discountStrategy;
    private double discountAmount;

    public Item(String name, double price, int quantity, DiscountStrategy discountStrategy, double discountAmount) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.discountStrategy = discountStrategy;
        this.discountAmount = discountAmount;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public DiscountStrategy getDiscountStrategy() { return discountStrategy; }
    public double getDiscountAmount() { return discountAmount; }

    public double getDiscountedUnitPrice() {
        if (discountStrategy != null) {
            return discountStrategy.apply(price, discountAmount);
        }
        return price;
    }

    public double getTotalPrice() {
        return getDiscountedUnitPrice() * quantity;
    }
}
