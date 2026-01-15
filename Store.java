import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Store implements Serializable {
    private static final long serialVersionUID = 1L;
    private static Store instance = load();
    public static Store get() { return instance; }

    private final List<User> users = Collections.synchronizedList(new ArrayList<>());
    private final List<Book> books = Collections.synchronizedList(new ArrayList<>());
    private final List<Order> orders = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger nextBookId = new AtomicInteger(1);

    private Store() {
        // default data only when new
        Admin admin = new Admin("wasay", "wasay");
        admin.setEmail("admin@example.com");
        users.add(admin);
        generateSampleBooks(60);
        save();
    }

    public User findUser(String username) {
        synchronized (users) {
            for (User u : users) if (u.getUsername().equals(username)) return u;
        }
        return null;
    }

    public boolean registerBuyer(String username, String password) throws Exception {
        if (username == null || password == null) throw new Exception("Invalid credentials");
        if (findUser(username) != null) throw new Exception("User already exists");
        users.add(new Buyer(username, password));
        save();
        return true;
    }

    public User login(String username, String password) throws Exception {
        User u = findUser(username);
        if (u == null) throw new Exception("User not found");
        if (!u.getPassword().equals(password)) throw new Exception("Incorrect password");
        return u;
    }

    public List<Book> getBooks() { return books; }

    public synchronized Book getBookById(int id) {
        for (Book b : books) if (b.getId() == id) return b;
        return null;
    }

    public synchronized Order placeOrder(Buyer buyer, List<Book> items) throws Exception {
        if (items == null || items.isEmpty()) throw new Exception("Cart empty");
        // check stock and reserve
        List<Book> reserved = new ArrayList<>();
        for (Book it : items) {
            Book storeCopy = getBookById(it.getId());
            if (storeCopy == null) throw new Exception("Book not found: " + it.getTitle());
            synchronized (storeCopy) {
                if (!storeCopy.reduceStock(1)) {
                    // rollback reserved
                    for (Book r : reserved) r.increaseStock(1);
                    throw new Exception("Out of stock: " + storeCopy.getTitle());
                } else {
                    reserved.add(storeCopy);
                }
            }
        }

        double total = 0;
        for (Book b : items) total += b.getPrice();
        Order order = new Order(buyer.getUsername(), items, total);
        // process asynchronously
        Thread processor = new Thread(() -> {
            try {
                Thread.sleep(1200); // simulate processing
                    orders.add(order);
                    buyer.getOrderHistory().add(order);
                    save();
                // simulate email delivery for e-books
                for (Book b : items) {
                    if (b instanceof EBook) {
                        new Thread(() -> {
                            try { Thread.sleep(800); } catch (InterruptedException e) {}
                            System.out.println("E-book delivered to " + buyer.getEmail() + " for " + b.getTitle());
                        }).start();
                    }
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
        processor.start();
        return order;
    }

    public List<Order> getOrders() { return orders; }

    public synchronized void updateOrderStatus(Order order, String status) {
        order.setStatus(status);
        save();
    }

    public synchronized void addBook(int qty, String title, String author, String category, double price, boolean isEBook, String fileId) throws Exception {
        if (title == null || title.isEmpty()) throw new Exception("Title cannot be empty");
        if (qty <= 0) throw new Exception("Quantity must be positive");
        int id = nextBookId.getAndIncrement();
        Book newBook = isEBook ? 
            new EBook(id, title, author, category, price, qty, fileId) :
            new PhysicalBook(id, title, author, category, price, qty);
        books.add(newBook);
        save();
    }

    public synchronized void removeBook(int id) throws Exception {
        Book b = getBookById(id);
        if (b != null) {
            books.remove(b);
            save();
        } else {
            throw new Exception("Book not found");
        }
    }

    public synchronized void increaseBookStock(int id, int qty) throws Exception {
        if (qty <= 0) throw new Exception("Quantity must be positive");
        Book b = getBookById(id);
        if (b == null) throw new Exception("Book not found");
        b.increaseStock(qty);
        save();
    }

    public int getUserCount() {
        synchronized (users) { return users.size(); }
    }

    public List<User> getAllUsers() {
        synchronized (users) { return new ArrayList<>(users); }
    }

    private void generateSampleBooks(int count) {
        String[] cats = {"Fiction", "Non-Fiction", "Sci-Fi", "Romance", "History", "Children", "Mystery", "Philosophy"};
        String[] sampleTitles = {
            "The Last Orchard", "Shadows of Tomorrow", "Clockwork Rivers", "A Quiet Revolt", "Whispers in Stone",
            "The Paper Lantern", "Midnight Atlas", "Voyage of Small Things", "Fragments of Light", "The Golden Meadow"
        };
        String[] sampleAuthors = {
            "Ayesha Khan", "Wasay Siddiqui", "Rohit Mehra", "Lina Ortega", "Samuel Park",
            "D. N. Patel", "Emma Larsson", "Chen Wei", "Olivia Brown", "Marcelo Silva"
        };

        for (int i = 0; i < count; i++) {
            int id = nextBookId.getAndIncrement();
            String title = sampleTitles[id % sampleTitles.length] + (id > sampleTitles.length ? " (Vol." + ((id / sampleTitles.length)) + ")" : "");
            String author = sampleAuthors[id % sampleAuthors.length];
            String cat = cats[id % cats.length];
            double price = 6.99 + (id % 15);
            int stock = 2 + (id % 12);
            if (i % 5 == 0) {
                books.add(new EBook(id, title, author, cat, price, stock, "file" + id + ".pdf"));
            } else {
                books.add(new PhysicalBook(id, title, author, cat, price, stock));
            }
        }
    }

    private static synchronized Store load() {
        File f = new File("store.dat");
        if (!f.exists()) return new Store();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = in.readObject();
            if (obj instanceof Store) {
                return (Store) obj;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new Store();
    }

    public synchronized void save() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("store.dat"))) {
            out.writeObject(this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
