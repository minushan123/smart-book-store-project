import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Multi-Threading & Synchronization Demo
 * Shows 2 Buyer windows sharing same inventory with proper synchronization
 */
public class MultiThreadingDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Create shared inventory
            SharedInventory inventory = new SharedInventory();
            
            // Create and show 2 buyer windows
            BuyerWindow buyer1 = new BuyerWindow("Buyer 1", inventory);
            buyer1.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            buyer1.setVisible(true);
            
            BuyerWindow buyer2 = new BuyerWindow("Buyer 2", inventory);
            buyer2.setVisible(true);
        });
    }
}

/**
 * Shared Inventory - Thread-Safe with Synchronization
 */
class SharedInventory {
    private String bookName = "Java Programming";
    private int quantity = 1;
    private final Object lock = new Object(); // Explicit lock for synchronization

    public SharedInventory() {}

    /**
     * Synchronized method to reduce stock
     * Only one thread can execute this at a time
     */
    public synchronized boolean placeOrder(String buyerName) {
        System.out.println("[" + getCurrentTime() + "] " + buyerName + " attempting to order...");
        
        if (quantity > 0) {
            // Simulate processing time
            try {
                Thread.sleep(800);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            quantity--;
            System.out.println("[" + getCurrentTime() + "] ✓ " + buyerName + " ORDER CONFIRMED! Remaining stock: " + quantity);
            return true;
        } else {
            System.out.println("[" + getCurrentTime() + "] ✗ " + buyerName + " - OUT OF STOCK");
            return false;
        }
    }

    public synchronized int getQuantity() {
        return quantity;
    }

    public String getBookName() {
        return bookName;
    }

    private String getCurrentTime() {
        return new SimpleDateFormat("HH:mm:ss").format(new Date());
    }
}

/**
 * Buyer Window - GUI for placing orders
 */
class BuyerWindow extends JFrame {
    private final SharedInventory inventory;
    private final String buyerName;
    private JLabel stockLabel;
    private JTextArea logArea;

    public BuyerWindow(String buyerName, SharedInventory inventory) {
        this.buyerName = buyerName;
        this.inventory = inventory;

        setTitle("Book Store - " + buyerName);
        setSize(500, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(34, 139, 34));
        JLabel titleLabel = new JLabel("📚 " + buyerName + " - Book Store");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(titleLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Info Panel
        JPanel infoPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JLabel bookLabel = new JLabel("Book Name:");
        bookLabel.setFont(new Font("Arial", Font.BOLD, 12));
        JLabel bookValueLabel = new JLabel(inventory.getBookName());
        bookValueLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        JLabel priceLabel = new JLabel("Price:");
        priceLabel.setFont(new Font("Arial", Font.BOLD, 12));
        JLabel priceValueLabel = new JLabel("$29.99");
        priceValueLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        JLabel stockTitleLabel = new JLabel("Current Stock:");
        stockTitleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        stockLabel = new JLabel(inventory.getQuantity() + " book(s)");
        stockLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        stockLabel.setForeground(new Color(34, 139, 34));

        infoPanel.add(bookLabel);
        infoPanel.add(bookValueLabel);
        infoPanel.add(priceLabel);
        infoPanel.add(priceValueLabel);
        infoPanel.add(stockTitleLabel);
        infoPanel.add(stockLabel);

        mainPanel.add(infoPanel, BorderLayout.NORTH);

        // Center - Log Area
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(245, 245, 245));

        JLabel logTitleLabel = new JLabel("📋 Order Log");
        logTitleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        centerPanel.add(logTitleLabel, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logArea.setBackground(new Color(255, 255, 255));
        JScrollPane scrollPane = new JScrollPane(logArea);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(245, 245, 245));

        JButton orderBtn = new JButton("🛒 Place Order");
        orderBtn.setFont(new Font("Arial", Font.BOLD, 14));
        orderBtn.setBackground(new Color(34, 139, 34));
        orderBtn.setForeground(Color.WHITE);
        orderBtn.setFocusPainted(false);
        orderBtn.setPreferredSize(new Dimension(150, 50));
        orderBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        orderBtn.addActionListener(e -> {
            orderBtn.setEnabled(false);
            orderBtn.setText("⏳ Processing...");
            
            // Place order in a new thread
            Thread orderThread = new Thread(() -> {
                boolean success = inventory.placeOrder(buyerName);
                
                SwingUtilities.invokeLater(() -> {
                    // Update log
                    String message = success ? 
                        "✓ ORDER SUCCESS! You got the book.\n" : 
                        "✗ ORDER FAILED! Book out of stock.\n";
                    logArea.append(new SimpleDateFormat("[HH:mm:ss] ").format(new Date()) + message);
                    logArea.setCaretPosition(logArea.getDocument().getLength());
                    
                    // Update stock display
                    stockLabel.setText(inventory.getQuantity() + " book(s)");
                    
                    // Re-enable button
                    orderBtn.setEnabled(true);
                    orderBtn.setText("🛒 Place Order");
                });
            });
            
            orderThread.setName("OrderThread-" + buyerName);
            orderThread.start();
        });

        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 14));
        refreshBtn.setBackground(new Color(70, 130, 180));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setPreferredSize(new Dimension(150, 50));
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        refreshBtn.addActionListener(e -> {
            stockLabel.setText(inventory.getQuantity() + " book(s)");
            logArea.append(new SimpleDateFormat("[HH:mm:ss] ").format(new Date()) + "Stock refreshed\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });

        buttonPanel.add(orderBtn);
        buttonPanel.add(refreshBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        setLocationRelativeTo(null);
    }
}
