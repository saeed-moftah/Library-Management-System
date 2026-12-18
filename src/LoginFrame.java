
package library;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("تسجيل الدخول - نظام إدارة المكتبة");
        setSize(430, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel main = new JPanel();
        main.setBackground(new Color(15, 35, 65));
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBorder(BorderFactory.createEmptyBorder(35, 45, 35, 45));

        JLabel icon = new JLabel("📚");
        icon.setFont(new Font("Arial", Font.PLAIN, 55));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("نظام إدارة المكتبة");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(225, 190, 105));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("مرحباً بك، يرجى تسجيل الدخول");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.WHITE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        styleField(usernameField);
        styleField(passwordField);

        JLabel userLabel = makeLabel("اسم المستخدم");
        JLabel passLabel = makeLabel("كلمة المرور");

        JButton loginButton = new JButton("تسجيل الدخول");
        loginButton.setFont(new Font("Arial", Font.BOLD, 17));
        loginButton.setBackground(new Color(205, 165, 85));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setMaximumSize(new Dimension(340, 45));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.addActionListener(e -> login());

        main.add(icon);
        main.add(Box.createVerticalStrut(10));
        main.add(title);
        main.add(Box.createVerticalStrut(8));
        main.add(subtitle);
        main.add(Box.createVerticalStrut(35));
        main.add(userLabel);
        main.add(Box.createVerticalStrut(8));
        main.add(usernameField);
        main.add(Box.createVerticalStrut(20));
        main.add(passLabel);
        main.add(Box.createVerticalStrut(8));
        main.add(passwordField);
        main.add(Box.createVerticalStrut(30));
        main.add(loginButton);

        add(main);
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setAlignmentX(Component.RIGHT_ALIGNMENT);
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 16));
        field.setMaximumSize(new Dimension(340, 42));
        field.setPreferredSize(new Dimension(340, 42));
        field.setHorizontalAlignment(JTextField.RIGHT);
    }

    private String hashPassword(char[] password) throws Exception {
        String value = new String(password);
        byte[] bytes = value.getBytes(StandardCharsets.UTF_16LE);
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(bytes);

        StringBuilder result = new StringBuilder();
        for (byte b : hash) {
            result.append(String.format("%02X", b));
        }
        return result.toString();
    }

    private void login() {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "يرجى إدخال اسم المستخدم وكلمة المرور");
            return;
        }

        try {
            String passwordHash = hashPassword(password);

            String sql = "SELECT FullName FROM LibraryUsers "
                       + "WHERE Username = ? AND PasswordHash = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, username);
                ps.setString(2, passwordHash);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                    new LibraryMainWindow().setVisible(true);
                                      dispose();
                        new LibraryMainWindow().setVisible(true);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "اسم المستخدم أو كلمة المرور غير صحيحة");
                    }
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "حدث خطأ أثناء تسجيل الدخول:\n" + ex.getMessage());
        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
