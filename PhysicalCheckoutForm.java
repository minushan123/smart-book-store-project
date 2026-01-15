import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class PhysicalCheckoutForm extends JDialog {
    private boolean confirmed = false;
    private String streetAddress = "";
    private String floorApt = "";
    private String phoneNumber = "";
    private String countryCode = "";
    private String city = "";
    private String postalCode = "";

    public PhysicalCheckoutForm(JFrame parent, List<Book> cartItems, double total) {
        super(parent, "Physical Book Delivery", true);
        setSize(700, 650);
        setLocationRelativeTo(parent);
        setResizable(false);
        initUI(cartItems, total);
    }

    private void initUI(List<Book> cartItems, double total) {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        mainPanel.setBackground(new Color(248, 249, 250));

        // Header with order summary
        JPanel headerPanel = createHeaderPanel(cartItems, total);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form fields
        JPanel formPanel = createFormPanel();
        mainPanel.add(new JScrollPane(formPanel), BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JPanel createHeaderPanel(List<Book> cartItems, double total) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(34, 139, 34));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titleLbl = new JLabel("📦 Delivery Address");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 18));
        titleLbl.setForeground(Color.WHITE);

        JTextArea summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        summaryArea.setBackground(new Color(34, 139, 34));
        summaryArea.setForeground(Color.WHITE);
        summaryArea.setFont(new Font("Arial", Font.PLAIN, 11));
        summaryArea.setBorder(new EmptyBorder(10, 0, 0, 0));
        for (Book b : cartItems) {
            summaryArea.append("• " + b.getTitle() + " — $" + String.format("%.2f", b.getPrice()) + "\n");
        }
        summaryArea.append("\nTotal: $" + String.format("%.2f", total));

        panel.add(titleLbl, BorderLayout.NORTH);
        panel.add(summaryArea, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(248, 249, 250));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Street Address
        panel.add(createFormSection("Street Address", createTextField(40)));

        // Floor/Apartment
        panel.add(Box.createVerticalStrut(15));
        panel.add(createFormSection("Floor / Apartment Number", createTextField(40)));

        // City
        panel.add(Box.createVerticalStrut(15));
        panel.add(createFormSection("City", createTextField(30)));

        // Phone Number
        panel.add(Box.createVerticalStrut(15));
        JPanel phonePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        phonePanel.setBackground(new Color(248, 249, 250));
        JTextField ccField = createTextField(6);
        ccField.setToolTipText("e.g., +1");
        JTextField phoneField = createTextField(25);
        phoneField.setToolTipText("Phone number");
        phonePanel.add(new JLabel("Country Code:"));
        phonePanel.add(ccField);
        phonePanel.add(new JLabel("Phone Number:"));
        phonePanel.add(phoneField);

        ccField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                countryCode = ccField.getText().trim();
            }
        });
        phoneField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                phoneNumber = phoneField.getText().trim();
            }
        });

        panel.add(phonePanel);

        // Postal Code
        panel.add(Box.createVerticalStrut(15));
        panel.add(createFormSection("Postal Code / ZIP", createTextField(20)));

        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createFormSection(String label, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBackground(new Color(248, 249, 250));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));

        field.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                if ("Street Address".equals(label)) {
                    streetAddress = field.getText().trim();
                } else if ("Floor / Apartment Number".equals(label)) {
                    floorApt = field.getText().trim();
                } else if ("City".equals(label)) {
                    city = field.getText().trim();
                } else if ("Postal Code / ZIP".equals(label)) {
                    postalCode = field.getText().trim();
                }
            }
        });

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private JTextField createTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(new Font("Arial", Font.PLAIN, 12));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(8, 8, 8, 8)
        ));
        return tf;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setBackground(new Color(248, 249, 250));

        JButton confirmBtn = new JButton("✓ Confirm & Place Order");
        confirmBtn.setFont(new Font("Arial", Font.BOLD, 13));
        confirmBtn.setBackground(new Color(34, 139, 34));
        confirmBtn.setForeground(Color.WHITE);
        confirmBtn.setFocusPainted(false);
        confirmBtn.setPreferredSize(new Dimension(200, 40));
        confirmBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        confirmBtn.addActionListener(e -> onConfirm());

        JButton cancelBtn = new JButton("✕ Cancel");
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 13));
        cancelBtn.setBackground(new Color(220, 20, 60));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setPreferredSize(new Dimension(120, 40));
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> dispose());

        panel.add(confirmBtn);
        panel.add(cancelBtn);

        return panel;
    }

    private void onConfirm() {
        if (streetAddress.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter street address.", "Required Field", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (city.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter city.", "Required Field", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (phoneNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter phone number.", "Required Field", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (postalCode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter postal code.", "Required Field", JOptionPane.WARNING_MESSAGE);
            return;
        }
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }
    public String getFullAddress() {
        return streetAddress + ", " + floorApt + ", " + city + " " + postalCode + " (Ph: " + countryCode + " " + phoneNumber + ")";
    }
}
