import java.util.concurrent.*;

public class Bartender implements Runnable {
    private final int bartenderId;
    private final BlockingQueue<OrderItem> barQueue;
    private final ConcurrentHashMap<Integer, OrderCooking> cookingOrdersList;

    public Bartender(int bartender, BlockingQueue<OrderItem> barQueue, 
        ConcurrentHashMap<Integer, OrderCooking> cookingOrdersList) {
        this.bartenderId = bartender;
        this.barQueue = barQueue;
        this.cookingOrdersList = cookingOrdersList;
    }

    @Override
    public void run() {
        Restaurant.log(String.format(Constants.BARTENDER_START, bartenderId));
        try {
            while (true) { 
                OrderItem item = barQueue.poll(500, TimeUnit.MILLISECONDS);
                if (item == null) { continue; }
                Restaurant.log(String.format(Constants.BARTENDER_START_ITEM, bartenderId, item));
                try {
                    Thread.sleep(item.getCookingTimeMs());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                OrderCooking cooking = cookingOrdersList.get(item.getOrderId());
                if (cooking != null) {
                    cooking.addReadyItem(item);
                    cooking.countDownDrink();
                    Restaurant.log(String.format(Constants.BARTENDER_END_ITEM, bartenderId, item));
                } else {
                    Restaurant.log(String.format(Constants.BARTENDER_NOT_FIND, bartenderId));
                }
            }
        } catch (Throwable t) {
            Restaurant.log(String.format(Constants.BARTENDER_INTERRUPTED, bartenderId, t.getMessage()));
        } finally {
            Restaurant.log(String.format(Constants.BARTENDER_END, bartenderId));
        }
    }
}
