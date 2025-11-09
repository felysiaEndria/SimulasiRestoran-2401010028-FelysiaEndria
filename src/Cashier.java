import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Cashier: memproses pembayaran untuk pesanan yang telah disajikan.
 * Dalam simulasi ini, cashier mengambil pesanan dari readyQueue setelah disiapkan dan
 * memproses pembayarannya. Untuk mencegah konflik pada totalSales, digunakan AtomicInteger.
 */
public class Cashier extends Staff {
    private final BlockingQueue<Order> readyQueue;
    private final AtomicInteger totalSales;

    public Cashier(String name, BlockingQueue<Order> readyQueue, AtomicInteger totalSales) {
        super(name);
        this.readyQueue = readyQueue;
        this.totalSales = totalSales;
    }

    @Override
    public void run() {
        System.out.println("[" + name + "] mulai bekerja (Cashier)");
        try {
            while (running || !readyQueue.isEmpty()) {
                Order order = readyQueue.poll(300, TimeUnit.MILLISECONDS);
                if (order != null && order.isPrepared()) {
                    processPayment(order);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("[" + name + "] selesai (Cashier)");
    }

    private void processPayment(Order order) throws InterruptedException {
        // Simulasi nominal harga
        int price = priceFor(order.getItem());
        // Atomic update untuk total penjualan
        int newTotal = totalSales.addAndGet(price);
        System.out.println("[" + name + "] Pembayaran diterima untuk " + order + " | Harga=" + price + " | Total sementara=" + newTotal);
        // Simulasi waktu proses pembayaran
        Thread.sleep(200);
    }

    private int priceFor(String item) {
        switch (item) {
            case "Nasi Goreng": return 25000;
            case "Mie Ayam": return 20000;
            case "Sate": return 30000;
            case "Soto": return 22000;
            default: return 15000;
        }
    }
}
