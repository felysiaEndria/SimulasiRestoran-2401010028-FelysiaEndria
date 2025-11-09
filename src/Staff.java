/**
 * Abstraksi staf yang berjalan di thread.
 */
public abstract class Staff implements Runnable {
    protected final String name;
    protected volatile boolean running = true; // flag berhenti

    protected Staff(String name) { this.name = name; }

    public void stop() { running = false; }
}
