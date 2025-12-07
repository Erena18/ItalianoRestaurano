import java.util.*;

public class Order {
    private final int orderId;
    private final List<OrderItem> items;
    private final int waiterId;
    
    public Order(int orderId, List<OrderItem> items, int waiterId) {
        this.orderId = orderId;
        this.items = List.copyOf(items);
        this.waiterId = waiterId;
    }

    public int getOrderId() { return orderId; }
    public List<OrderItem> getItems() { return items; }
    public int getWaiterId() { return waiterId; }

    public List<OrderItem> getDrinks() {
        return items.stream().filter(OrderItem::isDrink).toList();
    }

    public List<OrderItem> getDishes() {
        return items.stream().filter(item -> !item.isDrink()).toList();
    }

    @Override
    public String toString() {
        return String.format("%s %d, %s %s, %s %d",
        Constants.ORDER, orderId, Constants.POSITIONS, items, 
        Constants.WAITER, waiterId);
    }
}