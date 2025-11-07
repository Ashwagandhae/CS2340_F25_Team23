import java.util.ArrayList;
import java.util.List;

public class Order {
    private List<Item> items = new ArrayList<>();
    private String customerName;
    private String customerEmail;

    private static final double GIFT_CARD_REDUCTION = 10.0;
    private static final double BULK_THRESHOLD = 100.0;
    private static final double BULK_DISCOUNT_RATE = 0.10; // 10%

    public Order(List<Item> items, String customerName, String customerEmail) {
        if (items != null) this.items = new ArrayList<>(items);
        this.customerName = customerName;
        this.customerEmail = customerEmail;
    }

    public double calculateTotalPrice() {
        double total = 0.0;
        for (Item item : items) {
            total += item.getTotalPrice();
            if (item instanceof TaxableItem taxableItem) {
                total += taxableItem.getTax();
            }
        }
        total = applyGiftCard(total);
        total = applyBulkDiscount(total);
        return total;
    }

    private double applyGiftCard(double total) {
        return hasGiftCard() ? total - GIFT_CARD_REDUCTION : total;
    }

    private double applyBulkDiscount(double total) {
        return (total > BULK_THRESHOLD) ? total * (1.0 - BULK_DISCOUNT_RATE) : total;
    }

    public void sendConfirmationEmail() {
        String message = "Thank you for your order, " + customerName + "!\n\n" +
                "Your order details:\n";
        for (Item item : items) {
            message += item.getName() + " - " + item.getPrice() + "\n";
        }
        message += "Total: " + calculateTotalPrice();
        EmailSender.sendEmail(customerEmail, "Order Confirmation", message);
    }

    public void addItem(Item item) { items.add(item); }
    public void removeItem(Item item) { items.remove(item); }
    public List<Item> getItems() { return new ArrayList<>(items); }
    public void setItems(List<Item> items) { this.items = new ArrayList<>(items); }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public boolean hasGiftCard() {
        for (Item item : items) {
            if (item instanceof GiftCardItem) return true;
        }
        return false;
    }

    public void printOrder() {
        System.out.println("Order Details:");
        for (Item item : items) {
            System.out.println(item.getName() + " - " + item.getPrice());
        }
    }

    public void addItemsFromAnotherOrder(Order otherOrder) {
        if (otherOrder != null) {
            for (Item item : otherOrder.getItems()) {
                this.items.add(item);
            }
        }
    }
}
