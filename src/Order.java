import java.util.concurrent.atomic.AtomicInteger;

/**
 * Representasi pesanan.
 */
public class Order {
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(1);

    private final int id;
    private final String customerName;
    private final String item;
    private volatile boolean prepared = false; // diakses dari beberapa thread

    public Order(String customerName, String item) {
        this.id = ID_GENERATOR.getAndIncrement();
        this.customerName = customerName;
        this.item = item;
    }

    public int getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getItem() { return item; }

    public boolean isPrepared() { return prepared; }

    // Mark order prepared - synchronized to be explicit (volatile already ensures visibility)
    public synchronized void markPrepared() {
        this.prepared = true;
    }

    @Override
    public String toString() {
        return String.format("Order{id=%d, customer=%s, item=%s, prepared=%s}", id, customerName, item, prepared);
    }
}