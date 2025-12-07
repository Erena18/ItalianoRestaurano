import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class Cook implements Runnable {
    private final int cookId;
    private final BlockingQueue<OrderItem> cookQueue;
    private final ConcurrentHashMap<Integer, OrderCooking> cookingOrdersList;

    public Cook(int cookId, BlockingQueue<OrderItem> cookQueue, 
        ConcurrentHashMap<Integer, OrderCooking> cookingOrdersList) {
        this.cookId = cookId;
        this.cookQueue = cookQueue;
        this.cookingOrdersList = cookingOrdersList;
    }

    @Override
    public void run() {
        Restaurant.log(String.format(Constants.COOK_START, cookId));
        try {
            while (true) { 
                OrderItem item = cookQueue.poll(500, TimeUnit.MILLISECONDS);
                if (item == null) { continue; }
                Restaurant.log(String.format(Constants.COOK_START_ITEM, cookId, item));
                try {
                    Thread.sleep(item.getCookingTimeMs());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                OrderCooking cooking = cookingOrdersList.get(item.getOrderId());
                if (cooking != null) {
                    cooking.addReadyItem(item);
                    cooking.countDownDish();
                    Restaurant.log(String.format(Constants.COOK_END_ITEM, cookId, item));
                } else {
                    Restaurant.log(String.format(Constants.COOK_NOT_FIND, cookId));
                }
            }
        } catch (Throwable t) {
            Restaurant.log(String.format(Constants.COOK_INTERRUPTED, cookId, t.getMessage()));
        } finally {
            Restaurant.log(String.format(Constants.COOK_END, cookId));
        }
    }
}