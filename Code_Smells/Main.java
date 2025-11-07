import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Item item1 = new Item("Book", 20.0, 1, new AmountDiscount(), 5.0);
        Item item2 = new TaxableItem("Laptop", 1000.0, 1, new PercentageDiscount(), 0.10, 7.0);
        Item item3 = new GiftCardItem("Gift Card", 10.0, 1);

        List<Item> items = new ArrayList<>();
        items.add(item1);
        items.add(item2);
        items.add(item3);

        Order order = new Order(items, "John Doe", "johndoe@example.com");

        System.out.printf("Total Price: %.1f%n", order.calculateTotalPrice());
        order.sendConfirmationEmail();
        order.printOrder();
    }
}
