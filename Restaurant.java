import java.util.*;
import java.util.concurrent.*;

public class Restaurant {
    public static final long START_TIME = System.currentTimeMillis();
    public static final Object LOG_LOCK = new Object();
    public static final Object DELIVERY_LOCK = new Object();
    public static final Queue<Integer> DELIVERY_ORDER_QUEUE = new ConcurrentLinkedQueue<>();
    public static void main(String[] args) throws InterruptedException {
        int numWaiters = Constants.NUMBER_WAITERS;
        int numCooks = Constants.NUMBER_COOKS;
        int numBartenders = Constants.NUMBER_BARTENDERS;
        long simulationEndTime = System.currentTimeMillis() + Constants.SIMULATION_MS;

        BlockingQueue<Order> ordersQueue = new LinkedBlockingQueue<>();
        BlockingQueue<OrderItem> cookQueue = new LinkedBlockingQueue<>();
        BlockingQueue<OrderItem> barQueue = new LinkedBlockingQueue<>();

        ConcurrentHashMap<Integer, OrderCooking> cookingOrdersList = new ConcurrentHashMap<>();

        ExecutorService cookPool = Executors.newFixedThreadPool(numCooks);
        ExecutorService barPool = Executors.newFixedThreadPool(numBartenders);

        //Создание поваров и барменов
        for (int i = 1; i <= numCooks; ++i) {
            cookPool.submit(new Cook(i, cookQueue, cookingOrdersList));
        }
        for (int i = 1; i <= numBartenders; ++i) {
            barPool.submit(new Bartender(i, barQueue, cookingOrdersList));
        }
        //Запуск официантов
        List<Thread> waiterThreads = new ArrayList<>();
        for (int i = 1; i <= numWaiters; ++i) {
            Thread current_thread = new Thread(new Waiter(i, ordersQueue, cookQueue, barQueue, cookingOrdersList, simulationEndTime));
            waiterThreads.add(current_thread);
            current_thread.start();
        }

        //Запуск гостей
        Thread client = new Thread(new Client(ordersQueue, numWaiters, simulationEndTime));
        client.start();
        client.join();
        for (Thread currentThread : waiterThreads) {
            currentThread.join();
        }
        cookPool.shutdownNow();
        barPool.shutdownNow();
        cookPool.awaitTermination(5, TimeUnit.SECONDS);
        barPool.awaitTermination(5, TimeUnit.SECONDS);

        log(Constants.CLOSE);
    }

    public static void log(String message) {
        synchronized (LOG_LOCK) {
            System.out.println(String.format("[%5d ms] %s%n",
                    System.currentTimeMillis() - START_TIME, message));
        }
    }
}