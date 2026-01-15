import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class first extends JFrame {
    private static int windowCount = 0;

    public first() {
        setTitle("Book Store - Open Session Window");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(400, 250);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Title
        JLabel titleLabel = new JLabel("Book Store Application");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Description
        JLabel descLabel = new JLabel("<html>Open multiple sessions to demonstrate<br>multi-threading and synchronization<br>with shared inventory</html>");
        descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        descLabel.setForeground(new Color(100, 100, 100));
        gbc.gridy = 1;
        mainPanel.add(descLabel, gbc);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(new Color(245, 245, 245));

        // New Window Button
        JButton newWindowBtn = new JButton("📱 Open New Session");
        newWindowBtn.setFont(new Font("Arial", Font.BOLD, 14));
        newWindowBtn.setBackground(new Color(52, 152, 219));
        newWindowBtn.setForeground(Color.WHITE);
        newWindowBtn.setFocusPainted(false);
        newWindowBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        newWindowBtn.addActionListener(e -> openNewWindow());
        buttonPanel.add(newWindowBtn);

        // Exit Button
        JButton exitBtn = new JButton("❌ Exit All");
        exitBtn.setFont(new Font("Arial", Font.BOLD, 14));
        exitBtn.setBackground(new Color(231, 76, 60));
        exitBtn.setForeground(Color.WHITE);
        exitBtn.setFocusPainted(false);
        exitBtn.addActionListener(e -> {
            System.exit(0);
        });
        buttonPanel.add(exitBtn);

        gbc.gridy = 2;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);

        // Info Panel
        JPanel infoPanel = new JPanel(new GridLayout(3, 1));
        infoPanel.setBackground(new Color(245, 245, 245));
        infoPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));

        JLabel info1 = new JLabel("✓ Each window shares same inventory");
        info1.setFont(new Font("Arial", Font.PLAIN, 11));
        infoPanel.add(info1);

        JLabel info2 = new JLabel("✓ Login as different users");
        info2.setFont(new Font("Arial", Font.PLAIN, 11));
        infoPanel.add(info2);

        JLabel info3 = new JLabel("✓ Try buying same book from 2 windows");
        info3.setFont(new Font("Arial", Font.PLAIN, 11));
        infoPanel.add(info3);

        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(infoPanel, gbc);

        add(mainPanel);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
    }

    private static void openNewWindow() {
        windowCount++;
        SwingUtilities.invokeLater(() -> {
            MainApp app = new MainApp();
            app.setTitle("Book Store - Session #" + windowCount);
            app.createAndShowGUI();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            first launcher = new first();
            launcher.setVisible(true);
        });
    }
}
