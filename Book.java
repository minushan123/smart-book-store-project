import java.io.Serializable;

public abstract class Book implements Serializable {
    protected final int id;
    protected final String title;
    protected final String author;
    protected final String category;
    protected final double price;
    protected int stock;

    public Book(int id, String title, String author, String category, double price, int stock) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    private static final long serialVersionUID = 1L;

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }

    public synchronized boolean reduceStock(int qty) {
        if (qty <= 0) return false;
        if (stock >= qty) {
            stock -= qty;
            return true;
        }
        return false;
    }

    public synchronized void increaseStock(int qty) {
        if (qty > 0) stock += qty;
    }

    public synchronized int getStock() { return stock; }

    @Override
    public String toString() {
        return String.format("[%d] %s by %s — %s — $%.2f — stock:%d", id, title, author, category, price, stock);
    }
}
