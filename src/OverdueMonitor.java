import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class OverdueMonitor implements Runnable {

    private static final DateTimeFormatter LOG_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Catalog<MediaItem> catalog;
    private volatile boolean running = true;
    private volatile Thread workerThread;

    public OverdueMonitor(Catalog<MediaItem> catalog) {
        this.catalog = catalog;
    }

    @Override
    public void run() {
        this.workerThread = Thread.currentThread();

        while (running) {
            List<MediaItem> overdueItems =
                    catalog.filterItems(item -> item.getOverdueDays() > 0);

            String timestamp = LocalDateTime.now().format(LOG_FORMAT);
            overdueItems.forEach(item -> printOverdueAlert(item, timestamp));

            try {
                Thread.sleep(10000); // Check every 10 seconds
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void printOverdueAlert(MediaItem item, String timestamp) {
        System.out.println(
                "[" + timestamp + "] OVERDUE: " + item.getTitle() +
                        " | Days overdue: " + item.getOverdueDays()
        );
    }

    public void stopMonitor() {
        running = false;
        Thread current = this.workerThread;
        if (current != null) {
            current.interrupt();
        }
    }
}