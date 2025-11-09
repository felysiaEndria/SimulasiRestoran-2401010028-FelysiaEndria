import java.util.Random;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simulasi restoran sederhana untuk tugas PBO.
 *
 * - Peran: 2 Waiter, 2 Chef, 1 Cashier.
 * - Setiap peran dijalankan pada thread terpisah.
 * - Menggunakan mekanisme sinkronisasi (BlockingQueue, AtomicInteger)
 *   untuk mencegah konflik data.
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {
        // Shared resources
        BlockingQueue<Order> orderQueue = new LinkedBlockingQueue<>(); // pesanan masuk
        BlockingQueue<Order> readyQueue = new LinkedBlockingQueue<>(); // pesanan siap diantar
        AtomicInteger totalSales = new AtomicInteger(0); // total penjualan (thread-safe)

        // Thread pool (5 thread: 2 Waiter + 2 Chef + 1 Cashier)
        ExecutorService staffPool = Executors.newFixedThreadPool(5);

        // Create staff
        Waiter waiter1 = new Waiter("Waiter-1", orderQueue, readyQueue);
        Waiter waiter2 = new Waiter("Waiter-2", orderQueue, readyQueue);
        Chef chef1 = new Chef("Chef-1", orderQueue, readyQueue);
        Chef chef2 = new Chef("Chef-2", orderQueue, readyQueue);
        Cashier cashier = new Cashier("Cashier-1", readyQueue, totalSales);

        // Start threads
        staffPool.submit(waiter1);
        staffPool.submit(waiter2);
        staffPool.submit(chef1);
        staffPool.submit(chef2);
        staffPool.submit(cashier);

        // Simulasi pelanggan datang
        int customers = 10;
        Random random = new Random();
        Waiter[] waiters = {waiter1, waiter2};

        for (int i = 1; i <= customers; i++) {
            // Pilih waiter secara acak
            Waiter chosenWaiter = waiters[random.nextInt(waiters.length)];
            Order order = chosenWaiter.takeOrder("Customer-" + i);
            System.out.println("[Main] Pelanggan datang -> " + order);
            Thread.sleep(300); // jeda antar pelanggan
        }

        // Tunggu sampai semua pesanan diproses
        while (!orderQueue.isEmpty() || !readyQueue.isEmpty()) {
            Thread.sleep(500);
        }

        // Beri sinyal berhenti ke staf
        waiter1.stop();
        waiter2.stop();
        chef1.stop();
        chef2.stop();
        cashier.stop();

        // Shutdown pool
        staffPool.shutdown();
        staffPool.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("[Main] Simulasi selesai. Total penjualan = " + totalSales.get());
    }
}
