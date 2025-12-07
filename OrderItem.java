public class OrderItem {
    private final int orderId;
    private final int waiterId;
    private final ItemType type;
    
    public OrderItem(int orderId, int waiterId, ItemType type) {
        this.orderId = orderId;
        this.waiterId = waiterId;
        this.type = type;
    }

    public int getOrderId() { return orderId; }
    public int getWaiterId() { return waiterId; }
    public ItemType getType() { return type; }

    public long getCookingTimeMs() {
        return type.getCookingTimeMs();
    }

    public boolean isDrink() {
        return type.isDrink();
    }

    @Override
    public String toString() {
        return type.name();
    }
}