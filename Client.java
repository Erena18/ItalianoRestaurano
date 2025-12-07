import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Client implements Runnable {
    private final BlockingQueue<Order> ordersQueue;
    private final int numWaiters;
    private final long endTimeMs;
    private static final AtomicInteger clientIdGenerator = new AtomicInteger(1);
    private final Random random = new Random();

    public Client(BlockingQueue<Order> ordersQueue, int numWaiters, long endTimeMs) {
        this.ordersQueue = ordersQueue;
        this.numWaiters = numWaiters;
        this.endTimeMs = endTimeMs;
    }

    @Override
    public void run() {
        Restaurant.log(Constants.CLIENT_START);
        while (System.currentTimeMillis() < endTimeMs) {
            try {
                Thread.sleep(300+random.nextInt(500));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            int id = clientIdGenerator.getAndIncrement();
            int waiterId = 1 + random.nextInt(numWaiters);
            List<OrderItem> items = randomOrderItems(id, waiterId);
            Order order = new Order(id, items, waiterId);
            try {
                ordersQueue.put(order);
                Restaurant.log(Constants.CLIENT_MADE_ORDER + " "+ Constants.ORDER +": " + order);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        Restaurant.log(Constants.CLIENT_END);
    }

    private List<OrderItem> randomOrderItems(int ordertId, int waiterId) {
        List<OrderItem> items = new ArrayList<>();
        int numItems = 1 + random.nextInt(5);
        ItemType[] types = ItemType.values();
        for (int i = 0; i < numItems; ++i) {
            ItemType type = types[random.nextInt(types.length)];
            items.add(new OrderItem(ordertId, waiterId, type));
        }
        return items;
    }
}