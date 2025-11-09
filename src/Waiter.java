import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Waiter: menerima pesanan dari pelanggan dan meletakkannya ke orderQueue.
 * Juga (opsional) mengantar pesanan yang sudah siap.
 */
public class Waiter extends Staff {
    private final BlockingQueue<Order> orderQueue;
    private final BlockingQueue<Order> readyQueue;
    private final Random random = new Random();

    public Waiter(String name, BlockingQueue<Order> orderQueue, BlockingQueue<Order> readyQueue) {
        super(name);
        this.orderQueue = orderQueue;
        this.readyQueue = readyQueue;
    }

    // Method untuk meniru pelanggan datang dan waiter mengambil order
    public Order takeOrder(String customerName) {
        // Pilih menu secara acak
        String[] menu = {"Nasi Goreng", "Mie Ayam", "Sate", "Soto"};
        String item = menu[random.nextInt(menu.length)];
        Order order = new Order(customerName, item);
        try {
            orderQueue.put(order); // blocking put, thread-safe
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return order;
    }

    @Override
    public void run() {
        System.out.println("[" + name + "] mulai bekerja (Waiter)");
        try {
            while (running || !readyQueue.isEmpty() || !orderQueue.isEmpty()) {
                // Cek apakah ada order yang siap untuk diantar
                Order ready = readyQueue.poll(200, TimeUnit.MILLISECONDS);
                if (ready != null) {
                    deliverOrder(ready);
                }
                // Waiter juga bisa melakukan pekerjaan lain; di simulasi ini kami hanya antar
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("[" + name + "] selesai (Waiter)");
    }

    private void deliverOrder(Order order) {
        // Delivering - hanya simulasi
        System.out.println("[" + name + "] Mengantar: " + order);
        // setelah mengantar, pelanggan membayar -> kita biarkan cashier yang memproses dari ready queue
    }
}
