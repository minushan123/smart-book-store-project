import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.List;

public class EbookCheckoutForm extends JDialog {
    private boolean confirmed = false;
    private String emailAddress = "";
    private String confirmEmail = "";

    public EbookCheckoutForm(JFrame parent, List<Book> cartItems, double total) {
        super(parent, "E-Book Delivery", true);
        setSize(600, 500);
        setLocationRelativeTo(parent);
        setResizable(false);
        initUI(cartItems, total);
    }

    private void initUI(List<Book> cartItems, double total) {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        mainPanel.setBackground(new Color(248, 249, 250));

        // Header
        JPanel headerPanel = createHeaderPanel(cartItems, total);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form
        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JPanel createHeaderPanel(List<Book> cartItems, double total) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(70, 130, 180));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titleLbl = new JLabel("📧 E-Book Delivery");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 18));
        titleLbl.setForeground(Color.WHITE);

        JTextArea summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        summaryArea.setBackground(new Color(70, 130, 180));
        summaryArea.setForeground(Color.WHITE);
        summaryArea.setFont(new Font("Arial", Font.PLAIN, 11));
        summaryArea.setBorder(new EmptyBorder(10, 0, 0, 0));
        for (Book b : cartItems) {
            if (b instanceof EBook) {
                summaryArea.append("• " + b.getTitle() + " — $" + String.format("%.2f", b.getPrice()) + "\n");
            }
        }
        summaryArea.append("\nTotal: $" + String.format("%.2f", total));

        panel.add(titleLbl, BorderLayout.NORTH);
        panel.add(summaryArea, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(248, 249, 250));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(15, 15, 15, 15);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel infoLbl = new JLabel("Enter your email address to receive the e-books");
        infoLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        infoLbl.setForeground(new Color(80, 80, 80));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; panel.add(infoLbl, c);

        // Email field
        c.gridy = 1; c.gridwidth = 1;
        JLabel emailLbl = new JLabel("Email Address:");
        emailLbl.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(emailLbl, c);

        JTextField emailField = createTextField();
        emailField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                emailAddress = emailField.getText().trim();
            }
        });
        c.gridy = 2; panel.add(emailField, c);

        // Confirm email field
        c.gridy = 3;
        JLabel confirmLbl = new JLabel("Confirm Email:");
        confirmLbl.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(confirmLbl, c);

        JTextField confirmField = createTextField();
        confirmField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                confirmEmail = confirmField.getText().trim();
            }
        });
        c.gridy = 4; panel.add(confirmField, c);

        c.gridy = 5;
        JLabel noteLabel = new JLabel("E-books will be sent to your email within 5 minutes");
        noteLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        noteLabel.setForeground(new Color(100, 100, 100));
        panel.add(noteLabel, c);

        return panel;
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField(35);
        tf.setFont(new Font("Arial", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(10, 10, 10, 10)
        ));
        return tf;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setBackground(new Color(248, 249, 250));

        JButton confirmBtn = new JButton("✓ Confirm & Place Order");
        confirmBtn.setFont(new Font("Arial", Font.BOLD, 13));
        confirmBtn.setBackground(new Color(70, 130, 180));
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
        if (emailAddress.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your email address.", "Required Field", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!emailAddress.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Invalid Email", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!emailAddress.equals(confirmEmail)) {
            JOptionPane.showMessageDialog(this, "Email addresses do not match.", "Mismatch", JOptionPane.WARNING_MESSAGE);
            return;
        }
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }
    public String getEmail() { return emailAddress; }
}
