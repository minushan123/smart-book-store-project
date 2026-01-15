import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CartCheckoutDialog extends JDialog {
    private boolean confirmed = false;
    private List<BookSelection> selections = new ArrayList<>();
    private double total = 0;
    private Buyer buyer;

    private class BookSelection {
        Book book;
        String type; // "ebook" or "physical"

        BookSelection(Book book) {
            this.book = book;
            this.type = null;
        }
    }

    public CartCheckoutDialog(JFrame parent, Buyer buyer, List<Book> cartItems) {
        super(parent, "Select Book Delivery Type", true);
        this.buyer = buyer;
        setSize(750, 650);
        setLocationRelativeTo(parent);
        setResizable(false);

        for (Book b : cartItems) {
            selections.add(new BookSelection(b));
            total += b.getPrice();
        }

        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(245, 245, 245));

        // Header
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Books selection area
        JPanel booksPanel = createBooksSelectionPanel();
        mainPanel.add(new JScrollPane(booksPanel), BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(34, 139, 34));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titleLbl = new JLabel("📚 Select Delivery Type for Each Book");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 16));
        titleLbl.setForeground(Color.WHITE);

        JLabel totalLbl = new JLabel("Total: $" + String.format("%.2f", total));
        totalLbl.setFont(new Font("Arial", Font.BOLD, 14));
        totalLbl.setForeground(Color.WHITE);

        panel.add(titleLbl, BorderLayout.WEST);
        panel.add(totalLbl, BorderLayout.EAST);

        return panel;
    }

    private JPanel createBooksSelectionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        for (int i = 0; i < selections.size(); i++) {
            panel.add(createBookCard(selections.get(i), i));
            panel.add(Box.createVerticalStrut(12));
        }

        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createBookCard(BookSelection selection, int index) {
        JPanel card = new JPanel(new BorderLayout(15, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(15, 15, 15, 15)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        // Book info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);

        JLabel titleLbl = new JLabel(selection.book.getTitle());
        titleLbl.setFont(new Font("Arial", Font.BOLD, 13));
        JLabel authorLbl = new JLabel("by " + selection.book.getAuthor());
        authorLbl.setFont(new Font("Arial", Font.PLAIN, 11));
        authorLbl.setForeground(new Color(100, 100, 100));
        JLabel priceLbl = new JLabel("$" + String.format("%.2f", selection.book.getPrice()));
        priceLbl.setFont(new Font("Arial", Font.BOLD, 12));
        priceLbl.setForeground(new Color(34, 139, 34));

        infoPanel.add(titleLbl);
        infoPanel.add(authorLbl);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(priceLbl);

        card.add(infoPanel, BorderLayout.WEST);

        // Type selection
        JPanel typePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        typePanel.setBackground(Color.WHITE);

        JRadioButton ebookBtn = new JRadioButton("📧 E-Book");
        ebookBtn.setFont(new Font("Arial", Font.BOLD, 12));
        ebookBtn.setBackground(new Color(240, 248, 255));
        ebookBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(8, 8, 8, 8)
        ));
        ebookBtn.addActionListener(e -> selection.type = "ebook");

        JRadioButton physicalBtn = new JRadioButton("📦 Physical Book");
        physicalBtn.setFont(new Font("Arial", Font.BOLD, 12));
        physicalBtn.setBackground(new Color(255, 250, 240));
        physicalBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(8, 8, 8, 8)
        ));
        physicalBtn.addActionListener(e -> selection.type = "physical");

        ButtonGroup group = new ButtonGroup();
        group.add(ebookBtn);
        group.add(physicalBtn);

        typePanel.add(ebookBtn);
        typePanel.add(physicalBtn);

        card.add(typePanel, BorderLayout.CENTER);

        // Remove button
        JButton removeBtn = new JButton("❌ Remove");
        removeBtn.setFont(new Font("Arial", Font.BOLD, 12));
        removeBtn.setBackground(new Color(220, 20, 60));
        removeBtn.setForeground(Color.WHITE);
        removeBtn.setFocusPainted(false);
        removeBtn.setPreferredSize(new Dimension(100, 40));
        removeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        removeBtn.addActionListener(e -> {
            selections.remove(index);
            total -= selection.book.getPrice();
            JPanel parent = (JPanel)card.getParent();
            parent.remove(index * 2); // Remove card
            if (index * 2 < parent.getComponentCount()) {
                parent.remove(index * 2); // Remove strut
            }
            parent.revalidate();
            parent.repaint();
        });
        
        card.add(removeBtn, BorderLayout.EAST);

        return card;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setBackground(new Color(245, 245, 245));

        JButton proceedBtn = new JButton("➜ Proceed to Checkout");
        proceedBtn.setFont(new Font("Arial", Font.BOLD, 13));
        proceedBtn.setBackground(new Color(34, 139, 34));
        proceedBtn.setForeground(Color.WHITE);
        proceedBtn.setFocusPainted(false);
        proceedBtn.setPreferredSize(new Dimension(180, 40));
        proceedBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        proceedBtn.addActionListener(e -> onProceed());

        JButton cancelBtn = new JButton("✕ Cancel");
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 13));
        cancelBtn.setBackground(new Color(220, 20, 60));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setPreferredSize(new Dimension(110, 40));
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> dispose());

        panel.add(proceedBtn);
        panel.add(cancelBtn);

        return panel;
    }

    private void onProceed() {
        // Check all books have a type selected
        for (BookSelection sel : selections) {
            if (sel.type == null) {
                JOptionPane.showMessageDialog(this, "Please select delivery type for all books.", "Incomplete", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        // Separate ebooks and physical books
        List<Book> ebookList = new ArrayList<>();
        List<Book> physicalList = new ArrayList<>();

        for (BookSelection sel : selections) {
            if ("ebook".equals(sel.type)) {
                ebookList.add(sel.book);
            } else {
                physicalList.add(sel.book);
            }
        }

        // Show appropriate checkout forms
        if (!ebookList.isEmpty()) {
            EbookCheckoutForm ebookForm = new EbookCheckoutForm((JFrame) getParent(), ebookList, ebookList.stream().mapToDouble(Book::getPrice).sum());
            ebookForm.setVisible(true);
            if (ebookForm.isConfirmed()) {
                buyer.setEmail(ebookForm.getEmail());
            } else {
                return;
            }
        }

        if (!physicalList.isEmpty()) {
            PhysicalCheckoutForm physicalForm = new PhysicalCheckoutForm((JFrame) getParent(), physicalList, physicalList.stream().mapToDouble(Book::getPrice).sum());
            physicalForm.setVisible(true);
            if (physicalForm.isConfirmed()) {
                buyer.setAddress(physicalForm.getFullAddress());
            } else {
                return;
            }
        }

        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
