import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class Waiter implements Runnable {
    private final int waiterId;
    private final BlockingQueue<Order> ordersQueue;
    private final BlockingQueue<OrderItem> cookQueue;
    private final BlockingQueue<OrderItem> barQueue;
    private final ConcurrentHashMap<Integer, OrderCooking> cookingOrdersList;
    private final long endTimeMs;

    public Waiter(int waiterId, BlockingQueue<Order> ordersQueue, BlockingQueue<OrderItem> cookQueue,
        BlockingQueue<OrderItem> barQueue, ConcurrentHashMap<Integer, 
        OrderCooking> cookingOrdersList, long endTimeMs) {
        this.waiterId = waiterId;
        this.ordersQueue = ordersQueue;
        this.cookQueue = cookQueue;
        this.barQueue = barQueue;
        this.cookingOrdersList = cookingOrdersList;
        this.endTimeMs = endTimeMs;
    }

    public void message(String message) {
        Restaurant.log(String.format("%s%d: %s", Constants.WAITER, waiterId, message));
    }

    @Override
    public void run() {
        Restaurant.log(String.format(Constants.WAITER_START, waiterId));
        try {
            while (System.currentTimeMillis() < endTimeMs) {
                Order order = ordersQueue.poll(100, TimeUnit.MILLISECONDS);
                if (order == null) { continue; }
                Restaurant.log(String.format(Constants.WAITER_ACCEPTED_ORDER, waiterId, order));
                OrderCooking cooking = new OrderCooking(order);
                cookingOrdersList.put(order.getOrderId(), cooking);
                for (OrderItem item : order.getItems()) {
                    if (item.isDrink()) {
                        barQueue.put(item);
                    } else {
                        cookQueue.put(item);
                    }
                }
                Restaurant.DELIVERY_ORDER_QUEUE.add(order.getOrderId());
                synchronized (Restaurant.DELIVERY_LOCK) {
                    Restaurant.DELIVERY_LOCK.notifyAll();
                }
                // Ожидание готовности всех напитков
                if (cooking.getAllDrinks() > 0) {
                    message(String.format(Constants.WAITING_DRINKS, order.getOrderId()));
                    cooking.awaitDrinks();
                    message(String.format(Constants.READY_DRINKS, order.getOrderId()));
                    if (cooking.drinksDelivered()) {
                        waitAndDeliver(order.getOrderId(), Constants.DRINKS, cooking.getReadyDrinks());
                    }
                } else {
                    message(String.format(Constants.WAITER_NO_DRINKS, order.getOrderId()));
                }
                if (cooking.getAllDishes() > 0) {
                    message(String.format(Constants.WAITING_DISHES, order.getOrderId()));
                    cooking.awaitDishes();
                    message(String.format(Constants.READY_DISHES, order.getOrderId()));
                    if (cooking.dishesDelivered()) {
                        waitAndDeliver(order.getOrderId(), Constants.DISHES, cooking.getReadyDishes());
                    }
                } else {
                    message(String.format(Constants.WAITER_NO_DISHES, order.getOrderId()));
                    if (cooking.getAllDrinks() == 0) {
                        message(String.format(Constants.WAITER_NO_ITEMS, order.getOrderId()));
                        removeFromDeliveryQueue(order.getOrderId());
                    }
                }
                cookingOrdersList.remove(order.getOrderId());
                message(String.format(Constants.WAITER_ORDER_DONE, order.getOrderId()));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                message(Constants.WAITER_INTERRUPTED);
            }
        message(Constants.END_WORK);
    }

    private void waitAndDeliver(int orderId, String what, ConcurrentLinkedQueue<OrderItem> readyItems) throws InterruptedException {
        synchronized (Restaurant.DELIVERY_LOCK) {
            while (!isHeadOfDeliveryQueue(orderId)) {
                Restaurant.DELIVERY_LOCK.wait(200);
            }
            List<String> positions = readyItems.stream().map(item -> item.getType().name()).collect(Collectors.toList());
            message(String.format(Constants.WAITER_DELIVER, what, orderId, positions));
            if (what.equals(Constants.DISHES)) {
                Integer head = Restaurant.DELIVERY_ORDER_QUEUE.peek();
                if ((head != null) && (head == orderId)) {
                    Restaurant.DELIVERY_ORDER_QUEUE.poll();
                } else {
                    Restaurant.DELIVERY_ORDER_QUEUE.remove(orderId);
                }
                Restaurant.DELIVERY_LOCK.notifyAll();
            } else if (what.equals(Constants.DRINKS)) {
                OrderCooking orderCook = cookingOrdersList.get(orderId);
                if ((orderCook == null) || (orderCook.getAllDishes() == 0)) {
                    Restaurant.DELIVERY_ORDER_QUEUE.remove(orderId);
                    Restaurant.DELIVERY_LOCK.notifyAll();
                }
            }
        }
    }

    private boolean isHeadOfDeliveryQueue(int orderId) {
        Integer head = Restaurant.DELIVERY_ORDER_QUEUE.peek();
        return head != null && head == orderId;
    }

    private void removeFromDeliveryQueue(int orderId) {
        synchronized (Restaurant.DELIVERY_LOCK) {
            Integer head = Restaurant.DELIVERY_ORDER_QUEUE.peek();
            if (head != null && head == orderId) {
                Restaurant.DELIVERY_ORDER_QUEUE.poll();
                Restaurant.DELIVERY_LOCK.notifyAll();
            } else {
                Restaurant.DELIVERY_ORDER_QUEUE.remove(orderId);
            }
        }
    }
}