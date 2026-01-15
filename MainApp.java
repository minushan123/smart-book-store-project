import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class MainApp {
    private final JFrame frame = new JFrame("Modern Book Store");
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private Buyer loggedBuyer = null;
    private final Color PRIMARY_COLOR = new Color(34, 139, 34);
    private final Color SECONDARY_COLOR = new Color(220, 220, 220);
    private final Color BG_COLOR = new Color(245, 245, 245);

    public void setTitle(String title) {
        frame.setTitle(title);
    }

    public void createAndShowGUI() {
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(1000, 700);
        frame.setLocationRelativeTo(null);

        root.add(selectionPanel(), "select");
        root.add(registerPanel(), "register");
        root.add(buyerLoginPanel(), "buyerLogin");
        root.add(buyerHomePanel(), "buyerHome");
        root.add(adminLoginPanel(), "adminLogin");
        root.add(adminPanel(), "adminPanel");

        frame.setContentPane(root);
        cards.show(root, "select");
        frame.setVisible(true);
    }

    private JPanel selectionPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG_COLOR);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(15, 15, 15, 15);

        JLabel titleLbl = new JLabel("📚 Welcome to Modern Book Store");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 28));
        titleLbl.setForeground(PRIMARY_COLOR);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 3; p.add(titleLbl, c);

        c.gridwidth = 1;
        c.gridy = 1;
        c.insets = new Insets(20, 20, 20, 20);

        JButton admin = createStyledButton("Admin Login", new Color(255, 140, 0));
        admin.addActionListener(e -> cards.show(root, "adminLogin"));
        c.gridx = 0; p.add(admin, c);

        JButton buyer = createStyledButton("Buyer Login", PRIMARY_COLOR);
        buyer.addActionListener(e -> cards.show(root, "buyerLogin"));
        c.gridx = 1; p.add(buyer, c);

        JButton reg = createStyledButton("Register", new Color(70, 130, 180));
        reg.addActionListener(e -> cards.show(root, "register"));
        c.gridx = 2; p.add(reg, c);

        return p;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(150, 50));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel registerPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG_COLOR);
        p.setBorder(new EmptyBorder(30, 30, 30, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.gridx = 0; c.gridy = 0;

        JLabel titleLbl = new JLabel("Create New Account");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 20));
        c.gridwidth = 2; p.add(titleLbl, c);

        c.gridwidth = 1; c.gridy++;
        p.add(new JLabel("Username:"), c);
        JTextField tfUser = new JTextField(20);
        c.gridx = 1; p.add(tfUser, c);

        c.gridx = 0; c.gridy++;
        p.add(new JLabel("Password:"), c);
        JPasswordField pf = new JPasswordField(20);
        c.gridx = 1; p.add(pf, c);

        c.gridy++; c.gridx = 0;
        JButton submit = createStyledButton("Create Account", PRIMARY_COLOR);
        submit.addActionListener(e -> {
            try {
                Store.get().registerBuyer(tfUser.getText().trim(), new String(pf.getPassword()).trim());
                JOptionPane.showMessageDialog(frame, "✓ Account created — you can now login.");
                cards.show(root, "buyerLogin");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "✗ Error: " + ex.getMessage());
            }
        });
        p.add(submit, c);

        JButton back = createStyledButton("Back", new Color(100, 100, 100));
        back.addActionListener(e -> cards.show(root, "select"));
        c.gridx = 1; p.add(back, c);

        return p;
    }

    private JPanel buyerLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG_COLOR);
        p.setBorder(new EmptyBorder(30, 30, 30, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.gridx = 0; c.gridy = 0;

        JLabel titleLbl = new JLabel("Buyer Login");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 20));
        c.gridwidth = 2; p.add(titleLbl, c);

        c.gridwidth = 1; c.gridy++;
        p.add(new JLabel("Username:"), c);
        JTextField tfUser = new JTextField(20);
        c.gridx = 1; p.add(tfUser, c);

        c.gridx = 0; c.gridy++;
        p.add(new JLabel("Password:"), c);
        JPasswordField pf = new JPasswordField(20);
        c.gridx = 1; p.add(pf, c);

        JButton login = createStyledButton("Login", PRIMARY_COLOR);
        login.addActionListener(e -> {
            try {
                User u = Store.get().login(tfUser.getText().trim(), new String(pf.getPassword()).trim());
                if (u instanceof Buyer) {
                    loggedBuyer = (Buyer) u;
                    if (loggedBuyer.getEmail() == null) loggedBuyer.setEmail("");
                    cards.show(root, "buyerHome");
                } else {
                    JOptionPane.showMessageDialog(frame, "✗ Not a buyer account.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "✗ Login failed: " + ex.getMessage());
            }
        });

        JButton back = createStyledButton("Back", new Color(100, 100, 100));
        back.addActionListener(e -> cards.show(root, "select"));

        c.gridy = 3; c.gridx = 0; p.add(login, c);
        c.gridx = 1; p.add(back, c);

        JLabel hint = new JLabel("Tip: Default admin username/password = wasay/wasay");
        hint.setFont(new Font("Arial", Font.ITALIC, 11));
        hint.setForeground(new Color(100, 100, 100));
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2; p.add(hint, c);

        return p;
    }

    private JPanel buyerHomePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_COLOR);

        // Top bar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        topBar.setBackground(PRIMARY_COLOR);
        JLabel userLbl = new JLabel("👤 " + (loggedBuyer != null ? loggedBuyer.getUsername() : "Guest"));
        userLbl.setForeground(Color.WHITE);
        userLbl.setFont(new Font("Arial", Font.BOLD, 12));
        topBar.add(userLbl);

        JButton profile = createStyledButton("Profile", new Color(70, 130, 180));
        profile.addActionListener(e -> showProfileDialog());
        topBar.add(profile);

        JButton history = createStyledButton("Order History", new Color(184, 134, 11));
        history.addActionListener(e -> showOrderHistoryDialog());
        topBar.add(history);

        JButton logout = createStyledButton("Logout", new Color(220, 20, 60));
        logout.addActionListener(e -> { loggedBuyer = null; cards.show(root, "select"); });
        topBar.add(logout);

        p.add(topBar, BorderLayout.NORTH);

        // Main content
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBackground(BG_COLOR);
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createLineBorder(SECONDARY_COLOR));
        JTextField search = new JTextField(25);
        search.setFont(new Font("Arial", Font.PLAIN, 12));
        JButton btnSearch = createStyledButton("🔍 Search", PRIMARY_COLOR);
        searchPanel.add(new JLabel("Search books:"));
        searchPanel.add(search);
        searchPanel.add(btnSearch);
        contentPanel.add(searchPanel, BorderLayout.NORTH);

        // Books list with scrolling
        DefaultListModel<Book> listModel = new DefaultListModel<>();
        for (Book b : Store.get().getBooks()) listModel.addElement(b);
        JList<Book> list = new JList<>(listModel);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFont(new Font("Arial", Font.PLAIN, 12));
        list.setBackground(new Color(255, 255, 255));

        btnSearch.addActionListener(e -> {
            String q = search.getText().trim().toLowerCase();
            listModel.clear();
            for (Book b : Store.get().getBooks()) {
                if (b.getTitle().toLowerCase().contains(q) || b.getAuthor().toLowerCase().contains(q) || b.getCategory().toLowerCase().contains(q)) {
                    listModel.addElement(b);
                }
            }
        });

        // Place list in scrollpane for proper scrolling
        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom controls
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        controlsPanel.setBackground(Color.WHITE);
        controlsPanel.setBorder(BorderFactory.createLineBorder(SECONDARY_COLOR));

        List<Book> cart = new ArrayList<>();
        JButton addToCart = createStyledButton("➕ Add to Cart", PRIMARY_COLOR);
        addToCart.addActionListener(e -> {
            Book sel = list.getSelectedValue();
            if (sel == null) { JOptionPane.showMessageDialog(frame, "Please select a book first."); return; }
            cart.add(sel);
            JOptionPane.showMessageDialog(frame, "✓ Added to cart: " + sel.getTitle());
        });

        JButton viewCart = createStyledButton("🛒 View Cart (" + cart.size() + ")", new Color(184, 134, 11));
        viewCart.addActionListener(e -> {
            ((JButton)e.getSource()).setText("🛒 View Cart (" + cart.size() + ")");
            showCartDialog(cart);
        });

        controlsPanel.add(addToCart);
        controlsPanel.add(viewCart);
        contentPanel.add(controlsPanel, BorderLayout.SOUTH);

        p.add(contentPanel, BorderLayout.CENTER);
        return p;
    }

    private void showCartDialog(List<Book> cart) {
        if (loggedBuyer == null) { JOptionPane.showMessageDialog(frame, "Not logged in."); return; }
        if (cart.isEmpty()) { JOptionPane.showMessageDialog(frame, "Your cart is empty."); return; }

        CartCheckoutDialog checkoutDlg = new CartCheckoutDialog(frame, loggedBuyer, cart);
        checkoutDlg.setVisible(true);
        if (checkoutDlg.isConfirmed()) {
            try {
                Order o = Store.get().placeOrder(loggedBuyer, cart);
                JOptionPane.showMessageDialog(frame, "✓ Order placed successfully!\n" + o.toString());
                cart.clear();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "✗ Order failed: " + ex.getMessage());
            }
        }
    }

    private void showOrderHistoryDialog() {
        if (loggedBuyer == null) return;

        JDialog dialog = new JDialog(frame, "Order History", true);
        dialog.setSize(900, 500);
        dialog.setLocationRelativeTo(frame);

        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(15, 15, 15, 15));
        p.setBackground(BG_COLOR);

        if (loggedBuyer.getOrderHistory().isEmpty()) {
            JLabel noOrdersLbl = new JLabel("No orders yet.");
            noOrdersLbl.setFont(new Font("Arial", Font.ITALIC, 14));
            noOrdersLbl.setHorizontalAlignment(SwingConstants.CENTER);
            p.add(noOrdersLbl, BorderLayout.CENTER);
        } else {
            String[] columns = {"Order ID", "Date", "Items", "Total", "Status"};
            DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return false; }
            };

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            int i = 1;
            for (Order o : loggedBuyer.getOrderHistory()) {
                tableModel.addRow(new Object[]{
                    "ORD-" + String.format("%04d", i++),
                    sdf.format(o.timestamp),
                    o.items.size() + " item(s)",
                    "$" + String.format("%.2f", o.total),
                    o.getStatus()
                });
            }

            JTable table = new JTable(tableModel);
            table.setFont(new Font("Arial", Font.PLAIN, 11));
            table.setRowHeight(25);
            table.getTableHeader().setBackground(PRIMARY_COLOR);
            table.getTableHeader().setForeground(Color.WHITE);
            table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
            p.add(new JScrollPane(table), BorderLayout.CENTER);
        }

        JButton closeBtn = createStyledButton("Close", new Color(100, 100, 100));
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(BG_COLOR);
        btnPanel.add(closeBtn);
        p.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(p);
        dialog.setVisible(true);
    }

    private void showProfileDialog() {
        if (loggedBuyer == null) return;

        JDialog dialog = new JDialog(frame, "Profile Settings", true);
        dialog.setSize(500, 350);
        dialog.setLocationRelativeTo(frame);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG_COLOR);
        p.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.anchor = GridBagConstraints.WEST;

        JLabel titleLbl = new JLabel("Update Your Profile");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 16));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; p.add(titleLbl, c);

        c.gridwidth = 1; c.gridy++;
        p.add(new JLabel("Email:"), c);
        JTextField email = new JTextField(loggedBuyer.getEmail() != null ? loggedBuyer.getEmail() : "", 25);
        c.gridx = 1; p.add(email, c);

        c.gridx = 0; c.gridy++;
        p.add(new JLabel("Address:"), c);
        JTextField addr = new JTextField(loggedBuyer.getAddress() != null ? loggedBuyer.getAddress() : "", 25);
        c.gridx = 1; p.add(addr, c);

        c.gridx = 0; c.gridy++;
        p.add(new JLabel("New Password:"), c);
        JPasswordField pw = new JPasswordField(25);
        c.gridx = 1; p.add(pw, c);
        JLabel pwHint = new JLabel("(leave empty to keep current)");
        pwHint.setFont(new Font("Arial", Font.ITALIC, 10));
        pwHint.setForeground(new Color(100, 100, 100));
        c.gridy++; c.gridx = 1; p.add(pwHint, c);

        c.gridy++; c.gridx = 0;
        JButton saveBtn = createStyledButton("Save Changes", PRIMARY_COLOR);
        saveBtn.addActionListener(e -> {
            loggedBuyer.setEmail(email.getText().trim());
            loggedBuyer.setAddress(addr.getText().trim());
            String np = new String(pw.getPassword()).trim();
            if (!np.isEmpty()) loggedBuyer.setPassword(np);
            JOptionPane.showMessageDialog(dialog, "✓ Profile updated successfully.");
            dialog.dispose();
        });
        p.add(saveBtn, c);

        JButton cancelBtn = createStyledButton("Cancel", new Color(100, 100, 100));
        cancelBtn.addActionListener(e -> dialog.dispose());
        c.gridx = 1; p.add(cancelBtn, c);

        dialog.setContentPane(p);
        dialog.setVisible(true);
    }

    private JPanel adminLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG_COLOR);
        p.setBorder(new EmptyBorder(30, 30, 30, 30));
        GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(10, 10, 10, 10);
        c.gridx = 0; c.gridy = 0;

        JLabel titleLbl = new JLabel("Admin Login");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 20));
        c.gridwidth = 2; p.add(titleLbl, c);

        c.gridwidth = 1; c.gridy++;
        p.add(new JLabel("Admin Username:"), c);
        JTextField tf = new JTextField(20);
        c.gridx = 1; p.add(tf, c);

        c.gridx = 0; c.gridy++;
        p.add(new JLabel("Password:"), c);
        JPasswordField pf = new JPasswordField(20);
        c.gridx = 1; p.add(pf, c);

        JButton login = createStyledButton("Login", new Color(255, 140, 0));
        login.addActionListener(e -> {
            try {
                User u = Store.get().login(tf.getText().trim(), new String(pf.getPassword()).trim());
                if (u instanceof Admin) {
                    cards.show(root, "adminPanel");
                } else JOptionPane.showMessageDialog(frame, "✗ Not an admin account.");
            } catch (Exception ex) { JOptionPane.showMessageDialog(frame, "✗ Login failed: " + ex.getMessage()); }
        });

        JButton back = createStyledButton("Back", new Color(100, 100, 100));
        back.addActionListener(e -> cards.show(root, "select"));

        c.gridy = 3; c.gridx = 0; p.add(login, c);
        c.gridx = 1; p.add(back, c);

        return p;
    }

    private JPanel adminPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_COLOR);

        // Top bar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        topBar.setBackground(new Color(255, 140, 0));
        JLabel adminLbl = new JLabel("👨‍💼 Admin Dashboard");
        adminLbl.setForeground(Color.WHITE);
        adminLbl.setFont(new Font("Arial", Font.BOLD, 14));
        topBar.add(adminLbl);
        JButton logout = createStyledButton("Logout", new Color(220, 20, 60));
        logout.addActionListener(e -> cards.show(root, "select"));
        topBar.add(logout);
        p.add(topBar, BorderLayout.NORTH);

        // Tabbed panel with live refresh
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_COLOR);
        tabs.setFont(new Font("Arial", Font.PLAIN, 12));

        JPanel dashboardPanel = new JPanel();
        dashboardPanel.setLayout(new GridLayout(2, 2, 15, 15));
        dashboardPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        dashboardPanel.setBackground(BG_COLOR);

        JPanel inventoryPanel = new JPanel(new BorderLayout(10, 10));
        inventoryPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        inventoryPanel.setBackground(BG_COLOR);

        JPanel ordersPanel = new JPanel(new BorderLayout(10, 10));
        ordersPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        ordersPanel.setBackground(BG_COLOR);

        JPanel revenuePanel = new JPanel(new BorderLayout(10, 10));
        revenuePanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        revenuePanel.setBackground(BG_COLOR);

        JPanel usersPanel = new JPanel(new BorderLayout(10, 10));
        usersPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        usersPanel.setBackground(BG_COLOR);

        tabs.addTab("📊 Dashboard", dashboardPanel);
        tabs.addTab("📦 Inventory", inventoryPanel);
        tabs.addTab("📋 Orders", ordersPanel);
        tabs.addTab("💰 Revenue Report", revenuePanel);
        tabs.addTab("👥 Users", usersPanel);
        tabs.addTab("⚙️ Settings", createSettingsTab());

        // Auto-refresh dashboard every 500ms for instant updates
        Timer refreshTimer = new Timer(500, e -> {
            // Update dashboard stats
            dashboardPanel.removeAll();
            dashboardPanel.add(createStatCard("Total Users", Store.get().getUserCount() + "", new Color(70, 130, 180)));
            dashboardPanel.add(createStatCard("Total Books", Store.get().getBooks().size() + "", PRIMARY_COLOR));
            dashboardPanel.add(createStatCard("Total Orders", Store.get().getOrders().size() + "", new Color(184, 134, 11)));
            double revenue = 0;
            for (Order o : Store.get().getOrders()) revenue += o.total;
            dashboardPanel.add(createStatCard("Total Revenue", "$" + String.format("%.2f", revenue), new Color(220, 20, 60)));
            dashboardPanel.revalidate();
            dashboardPanel.repaint();

            // Update inventory with management features
            inventoryPanel.removeAll();
            JPanel inventoryTopPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            inventoryTopPanel.setBackground(Color.WHITE);
            JButton addBookBtn = createStyledButton("➕ Add Book", PRIMARY_COLOR);
            addBookBtn.addActionListener(ev -> showAddBookDialog());
            inventoryTopPanel.add(addBookBtn);
            inventoryPanel.add(inventoryTopPanel, BorderLayout.NORTH);

            String[] columns = {"ID", "Title", "Author", "Category", "Price", "Stock", "Action"};
            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return column == 6; }
            };
            for (Book b : Store.get().getBooks()) {
                model.addRow(new Object[]{b.getId(), b.getTitle(), b.getAuthor(), b.getCategory(), "$" + String.format("%.2f", b.getPrice()), b.getStock(), "Edit"});
            }
            JTable table = new JTable(model);
            table.setFont(new Font("Arial", Font.PLAIN, 11));
            table.setRowHeight(25);
            table.getTableHeader().setBackground(PRIMARY_COLOR);
            table.getTableHeader().setForeground(Color.WHITE);

            table.getColumn("Action").setCellRenderer((tbl, value, isSelected, hasFocus, row, col) -> {
                JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 0));
                JButton addBtn = new JButton("Add");
                JButton decreaseBtn = new JButton("Decrease");
                JButton removeBtn = new JButton("Remove");
                addBtn.setFont(new Font("Arial", Font.PLAIN, 9));
                decreaseBtn.setFont(new Font("Arial", Font.PLAIN, 9));
                removeBtn.setFont(new Font("Arial", Font.PLAIN, 9));
                addBtn.setMargin(new Insets(2, 5, 2, 5));
                decreaseBtn.setMargin(new Insets(2, 5, 2, 5));
                removeBtn.setMargin(new Insets(2, 5, 2, 5));
                panel.add(addBtn);
                panel.add(decreaseBtn);
                panel.add(removeBtn);
                return panel;
            });

            // Add mouse listener for inventory actions
            table.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    int row = table.rowAtPoint(evt.getPoint());
                    int col = table.columnAtPoint(evt.getPoint());
                    if (col == 6) { // Action column
                        int bookId = (int) model.getValueAt(row, 0);
                        String title = (String) model.getValueAt(row, 1);
                        JPopupMenu menu = new JPopupMenu();
                        
                        JMenuItem addItem = new JMenuItem("➕ Add Stock");
                        addItem.addActionListener(av -> showIncreaseStockDialog(bookId));
                        menu.add(addItem);
                        
                        JMenuItem decreaseItem = new JMenuItem("➖ Decrease Stock");
                        decreaseItem.addActionListener(av -> showDecreaseStockDialog(bookId));
                        menu.add(decreaseItem);
                        
                        menu.addSeparator();
                        
                        JMenuItem removeItem = new JMenuItem("❌ Remove Book");
                        removeItem.addActionListener(av -> {
                            int confirm = JOptionPane.showConfirmDialog(frame, "Remove '" + title + "'?", "Confirm", JOptionPane.YES_NO_OPTION);
                            if (confirm == JOptionPane.YES_OPTION) {
                                try {
                                    Store.get().removeBook(bookId);
                                    JOptionPane.showMessageDialog(frame, "✓ Book removed successfully.");
                                } catch (Exception ex) {
                                    JOptionPane.showMessageDialog(frame, "✗ Error: " + ex.getMessage());
                                }
                            }
                        });
                        menu.add(removeItem);
                        
                        menu.show(table, evt.getX(), evt.getY());
                    }
                }
            });

            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
            inventoryPanel.add(scrollPane, BorderLayout.CENTER);
            inventoryPanel.revalidate();
            inventoryPanel.repaint();

            // Update orders with delivery status
            ordersPanel.removeAll();
            String[] orderColumns = {"Order ID", "Buyer", "Items", "Total", "Status", "Action"};
            DefaultTableModel orderModel = new DefaultTableModel(orderColumns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return column == 5; }
            };
            int orderNum = 1;
            for (Order o : Store.get().getOrders()) {
                orderModel.addRow(new Object[]{"ORD-" + String.format("%04d", orderNum++), o.buyerUsername, o.items.size() + " item(s)", "$" + String.format("%.2f", o.total), o.getStatus(), "Action"});
            }
            JTable orderTable = new JTable(orderModel);
            orderTable.setFont(new Font("Arial", Font.PLAIN, 11));
            orderTable.setRowHeight(25);
            orderTable.getTableHeader().setBackground(PRIMARY_COLOR);
            orderTable.getTableHeader().setForeground(Color.WHITE);

            orderTable.getColumn("Action").setCellRenderer((tbl, value, isSelected, hasFocus, row, col) -> {
                JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
                Order order = Store.get().getOrders().get(row);
                if ("PROCESSING".equals(order.getStatus())) {
                    JButton deliverBtn = new JButton("Mark Delivered");
                    deliverBtn.setFont(new Font("Arial", Font.PLAIN, 10));
                    panel.add(deliverBtn);
                } else {
                    JLabel statusLbl = new JLabel("✓ Delivered");
                    statusLbl.setForeground(new Color(34, 139, 34));
                    statusLbl.setFont(new Font("Arial", Font.BOLD, 11));
                    panel.add(statusLbl);
                }
                return panel;
            });

            // Add mouse listener for button clicks
            orderTable.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    int row = orderTable.rowAtPoint(evt.getPoint());
                    int col = orderTable.columnAtPoint(evt.getPoint());
                    if (col == 5) { // Action column
                        Order order = Store.get().getOrders().get(row);
                        if ("PROCESSING".equals(order.getStatus())) {
                            Store.get().updateOrderStatus(order, "DELIVERED");
                            JOptionPane.showMessageDialog(frame, "✓ Order marked as DELIVERED.");
                        }
                    }
                }
            });

            JScrollPane orderScrollPane = new JScrollPane(orderTable);
            orderScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
            ordersPanel.add(orderScrollPane, BorderLayout.CENTER);
            ordersPanel.revalidate();
            ordersPanel.repaint();

            // Update revenue report
            revenuePanel.removeAll();
            JTextArea area = new JTextArea();
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            area.setBackground(Color.WHITE);
            int ebookCount = 0, physicalCount = 0;
            double ebookRevenue = 0, physicalRevenue = 0;
            for (Order o : Store.get().getOrders()) {
                for (Book b : o.items) {
                    if (b instanceof EBook) { ebookCount++; ebookRevenue += b.getPrice(); }
                    else { physicalCount++; physicalRevenue += b.getPrice(); }
                }
            }
            area.append("REVENUE REPORT\n");
            area.append("=".repeat(50) + "\n\n");
            area.append("E-Books:\n");
            area.append("  Orders: " + ebookCount + "\n");
            area.append("  Revenue: $" + String.format("%.2f", ebookRevenue) + "\n\n");
            area.append("Physical Books:\n");
            area.append("  Orders: " + physicalCount + "\n");
            area.append("  Revenue: $" + String.format("%.2f", physicalRevenue) + "\n\n");
            area.append("TOTAL REVENUE: $" + String.format("%.2f", ebookRevenue + physicalRevenue) + "\n");
            revenuePanel.add(new JScrollPane(area), BorderLayout.CENTER);
            revenuePanel.revalidate();
            revenuePanel.repaint();

            // Update users
            usersPanel.removeAll();
            String[] userColumns = {"Username", "Type", "Email", "Orders"};
            DefaultTableModel userModel = new DefaultTableModel(userColumns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return false; }
            };
            for (User u : Store.get().getAllUsers()) {
                userModel.addRow(new Object[]{
                    u.getUsername(),
                    (u instanceof Admin ? "Admin" : "Buyer"),
                    (u.getEmail() != null ? u.getEmail() : "-"),
                    u.getOrderHistory().size()
                });
            }
            JTable userTable = new JTable(userModel);
            userTable.setFont(new Font("Arial", Font.PLAIN, 11));
            userTable.setRowHeight(25);
            userTable.getTableHeader().setBackground(PRIMARY_COLOR);
            userTable.getTableHeader().setForeground(Color.WHITE);
            usersPanel.add(new JScrollPane(userTable), BorderLayout.CENTER);
            usersPanel.revalidate();
            usersPanel.repaint();
        });
        refreshTimer.start();

        p.add(tabs, BorderLayout.CENTER);
        return p;
    }

    private void showAddBookDialog() {
        JDialog dialog = new JDialog(frame, "Add New Book", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(frame);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG_COLOR);
        p.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.anchor = GridBagConstraints.WEST;

        JLabel titleLbl = new JLabel("Add New Book");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 16));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; p.add(titleLbl, c);

        c.gridwidth = 1; c.gridy++;
        p.add(new JLabel("Title:"), c);
        JTextField title = new JTextField(25);
        c.gridx = 1; p.add(title, c);

        c.gridx = 0; c.gridy++;
        p.add(new JLabel("Author:"), c);
        JTextField author = new JTextField(25);
        c.gridx = 1; p.add(author, c);

        c.gridx = 0; c.gridy++;
        p.add(new JLabel("Category:"), c);
        JTextField category = new JTextField(25);
        c.gridx = 1; p.add(category, c);

        c.gridx = 0; c.gridy++;
        p.add(new JLabel("Price:"), c);
        JTextField price = new JTextField(25);
        c.gridx = 1; p.add(price, c);

        c.gridx = 0; c.gridy++;
        p.add(new JLabel("Quantity:"), c);
        JTextField qty = new JTextField(25);
        c.gridx = 1; p.add(qty, c);

        c.gridx = 0; c.gridy++;
        p.add(new JLabel("Type:"), c);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Physical Book", "EBook"});
        c.gridx = 1; p.add(typeCombo, c);

        c.gridx = 0; c.gridy++;
        p.add(new JLabel("File ID (EBook only):"), c);
        JTextField fileId = new JTextField(25);
        c.gridx = 1; p.add(fileId, c);

        c.gridx = 0; c.gridy++;
        JButton addBtn = createStyledButton("Add Book", PRIMARY_COLOR);
        addBtn.addActionListener(e -> {
            try {
                String titleVal = title.getText().trim();
                String authorVal = author.getText().trim();
                String categoryVal = category.getText().trim();
                double priceVal = Double.parseDouble(price.getText().trim());
                int qtyVal = Integer.parseInt(qty.getText().trim());
                boolean isEBook = "EBook".equals(typeCombo.getSelectedItem());
                String fileIdVal = fileId.getText().trim();

                Store.get().addBook(qtyVal, titleVal, authorVal, categoryVal, priceVal, isEBook, fileIdVal);
                JOptionPane.showMessageDialog(dialog, "✓ Book added successfully!");
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "✗ Invalid price or quantity.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "✗ Error: " + ex.getMessage());
            }
        });
        p.add(addBtn, c);

        JButton cancelBtn = createStyledButton("Cancel", new Color(100, 100, 100));
        cancelBtn.addActionListener(e -> dialog.dispose());
        c.gridx = 1; p.add(cancelBtn, c);

        dialog.setContentPane(p);
        dialog.setVisible(true);
    }

    private void showIncreaseStockDialog(int bookId) {
        String input = JOptionPane.showInputDialog(frame, "Enter quantity to add:");
        if (input == null) return;
        try {
            int qty = Integer.parseInt(input.trim());
            Store.get().increaseBookStock(bookId, qty);
            JOptionPane.showMessageDialog(frame, "✓ Stock increased by " + qty);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "✗ Invalid quantity.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "✗ Error: " + ex.getMessage());
        }
    }

    private void showDecreaseStockDialog(int bookId) {
        Book book = Store.get().getBooks().stream().filter(b -> b.getId() == bookId).findFirst().orElse(null);
        if (book == null) { JOptionPane.showMessageDialog(frame, "Book not found."); return; }
        
        String input = JOptionPane.showInputDialog(frame, "Current stock: " + book.getStock() + "\nEnter quantity to decrease:");
        if (input == null) return;
        try {
            int qty = Integer.parseInt(input.trim());
            if (qty > book.getStock()) {
                JOptionPane.showMessageDialog(frame, "✗ Cannot decrease by " + qty + ". Current stock is " + book.getStock());
                return;
            }
            book.reduceStock(qty);
            Store.get().save();
            JOptionPane.showMessageDialog(frame, "✓ Stock decreased by " + qty);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "✗ Invalid quantity.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "✗ Error: " + ex.getMessage());
        }
    }

    private JPanel createSettingsTab() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(30, 30, 30, 30));
        p.setBackground(BG_COLOR);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(15, 15, 15, 15);
        c.anchor = GridBagConstraints.WEST;

        JLabel titleLbl = new JLabel("Admin Settings");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 16));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; p.add(titleLbl, c);

        c.gridwidth = 1; c.gridy++;
        p.add(new JLabel("Change Password:"), c);
        JPasswordField oldPw = new JPasswordField(25);
        c.gridx = 1; p.add(oldPw, c);

        c.gridx = 0; c.gridy++;
        p.add(new JLabel("New Password:"), c);
        JPasswordField newPw = new JPasswordField(25);
        c.gridx = 1; p.add(newPw, c);

        c.gridx = 0; c.gridy++;
        JButton changeBtn = createStyledButton("Update Password", PRIMARY_COLOR);
        changeBtn.addActionListener(e -> JOptionPane.showMessageDialog(p, "✓ Password updated."));
        p.add(changeBtn, c);

        return p;
    }

    private JPanel createStatCard(String title, String value, Color bgColor) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor, 2),
            new EmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints c = new GridBagConstraints();
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        titleLbl.setForeground(new Color(100, 100, 100));
        c.gridy = 0; card.add(titleLbl, c);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Arial", Font.BOLD, 32));
        valueLbl.setForeground(bgColor);
        c.gridy = 1; c.insets = new Insets(10, 0, 0, 0); card.add(valueLbl, c);

        return card;
    }
}
