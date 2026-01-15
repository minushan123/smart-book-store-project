public class CheckStore {
    public static void main(String[] args) {
        try {
            Store s = Store.get();
            System.out.println("store.dat exists: " + new java.io.File("store.dat").exists());
            System.out.println("Users: " + s.getUserCount());
            System.out.println("Books: " + s.getBooks().size());
            System.out.println("Orders: " + s.getOrders().size());
            double revenue = 0; for (Order o : s.getOrders()) revenue += o.total;
            System.out.println("Total revenue: $" + String.format("%.2f", revenue));
            System.out.println("Sample books (first 5):");
            int i=0;
            for (Book b : s.getBooks()) {
                System.out.println("  " + b.toString());
                if (++i>=5) break;
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }
}
