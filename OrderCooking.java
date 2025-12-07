import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

public class OrderCooking {
    private final int orderId;
    private final int allDrinks;
    private final int allDishes;
    private final ConcurrentLinkedQueue<OrderItem> readyDrinks = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<OrderItem> readyDishes = new ConcurrentLinkedQueue<>();
    private final CountDownLatch drinksLatch;
    private final CountDownLatch dishesLatch;
    private final AtomicBoolean drinksDelivered = new AtomicBoolean(false);
    private final AtomicBoolean dishesDelivered = new AtomicBoolean(false);

    public OrderCooking(Order order) {
        this.orderId = order.getOrderId();
        this.allDrinks = (int) order.getItems().stream().filter(OrderItem::isDrink).count();
        this.allDishes = (int) order.getItems().stream().filter(item -> !item.isDrink()).count();
        this.drinksLatch = new CountDownLatch(Math.max(0, allDrinks));
        this.dishesLatch = new CountDownLatch(Math.max(0, allDishes));
    }

    public int getAllDrinks() { return allDrinks; }
    public int getAllDishes() { return allDishes; }
    public ConcurrentLinkedQueue<OrderItem> getReadyDrinks() { return readyDrinks; }    
    public ConcurrentLinkedQueue<OrderItem> getReadyDishes() { return readyDishes; }

    public void addReadyItem(OrderItem item) {
        if (item.isDrink()) {
            readyDrinks.add(item);
        } else {
            readyDishes.add(item);
        }
    }

    public void countDownDrink() {
        if (drinksLatch.getCount() > 0) {
            drinksLatch.countDown();
        }
    }

    public void countDownDish() {
        if (dishesLatch.getCount() > 0) {
            dishesLatch.countDown();
        }
    }

    public void awaitDrinks() throws InterruptedException {
        drinksLatch.await();
    }
    
    public void awaitDishes() throws InterruptedException {
        dishesLatch.await();
    }

    public boolean drinksDelivered() {
        return drinksDelivered.compareAndSet(false, true);
    }

    public boolean dishesDelivered() {
        return dishesDelivered.compareAndSet(false, true);
    }
}