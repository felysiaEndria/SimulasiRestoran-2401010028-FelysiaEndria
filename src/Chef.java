import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Chef: mengambil order dari orderQueue, memprosesnya, dan menaruh ke readyQueue.
 */
public class Chef extends Staff {
    private final BlockingQueue<Order> orderQueue;
    private final BlockingQueue<Order> readyQueue;
    private final Random random = new Random();

    public Chef(String name, BlockingQueue<Order> orderQueue, BlockingQueue<Order> readyQueue) {
        super(name);
        this.orderQueue = orderQueue;
        this.readyQueue = readyQueue;
    }

    @Override
    public void run() {
        System.out.println("[" + name + "] mulai bekerja (Chef)");
        try {
            while (running || !orderQueue.isEmpty()) {
                Order order = orderQueue.poll(500, TimeUnit.MILLISECONDS);
                if (order != null) {
                    prepare(order);
                    order.markPrepared(); // ubah status (synchronized di Order)
                    readyQueue.put(order); // pesan siap untuk diantar
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("[" + name + "] selesai (Chef)");
    }

    private void prepare(Order order) throws InterruptedException {
        System.out.println("[" + name + "] Memasak: " + order);
        // Simulasi waktu memasak
        Thread.sleep(500 + random.nextInt(700));
        System.out.println("[" + name + "] Selesai memasak: " + order);
    }
}
