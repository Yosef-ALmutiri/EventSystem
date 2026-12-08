import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.swing.*;

public class RegisterFrame extends JFrame {

    JTextField userField = new JTextField(15);
    JPasswordField passField = new JPasswordField(15);
    String[] roles = {"Attendee", "Organizer"};
    JComboBox<String> roleCombo = new JComboBox<>(roles);
    JButton registerButton = new JButton("Create Account");
    JButton backButton = new JButton("Back to Login");

    public RegisterFrame() {
        setTitle("New Account Registration");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("New Username:"), gbc);
        gbc.gridx = 1;
        add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("New Password:"), gbc);
        gbc.gridx = 1;
        add(passField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Select Role:"), gbc);
        gbc.gridx = 1;
        add(roleCombo, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        add(registerButton, gbc);

        gbc.gridx = 1; gbc.gridy = 4;
        add(backButton, gbc);

        registerButton.addActionListener(e -> registerUser());

        backButton.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });

        setVisible(true);
    }

    private void registerUser() {
        String user = userField.getText().trim();
        String rawPass = new String(passField.getPassword());
        String role = (String) roleCombo.getSelectedItem();

        // Check the password before hashing: the hash of an empty string is never empty
        if (user.isEmpty() || rawPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }

        String pass = DatabaseHelper.hashPassword(rawPass);
        String sql = "INSERT INTO users(username, password, role) VALUES(?, ?, ?)";

        try (Connection conn = DatabaseHelper.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user);
            pstmt.setString(2, pass);
            pstmt.setString(3, role);

            pstmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Account created successfully!");

            new LoginFrame();
            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: Username might already exist!");
            ex.printStackTrace();
        }
    }
}
