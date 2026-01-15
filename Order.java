import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    public final String buyerUsername;
    public final List<Book> items = new ArrayList<>();
    public final double total;
    public final Date timestamp = new Date();
    private String status = "PROCESSING"; // Order status: PROCESSING, DELIVERED

    public Order(String buyerUsername, List<Book> items, double total) {
        this.buyerUsername = buyerUsername;
        if (items != null) this.items.addAll(items);
        this.total = total;
    }

    public synchronized String getStatus() {
        return status;
    }

    public synchronized void setStatus(String newStatus) {
        if (newStatus != null && (newStatus.equals("PROCESSING") || newStatus.equals("DELIVERED"))) {
            this.status = newStatus;
        }
    }

    @Override
    public String toString() {
        return String.format("Order by %s at %s — %d items — $%.2f — [%s]", buyerUsername, timestamp.toString(), items.size(), total, status);
    }
}
