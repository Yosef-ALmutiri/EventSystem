import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;

public class LoginFrame extends JFrame {
    
    JTextField userField = new JTextField(15);
    JPasswordField passField = new JPasswordField(15);
    JButton loginButton = new JButton("Login");
    JButton signupButton = new JButton("Sign Up");

    public LoginFrame() {
        setTitle("Event System - Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        gbc.gridx = 1; gbc.gridy = 3; 
        add(signupButton, gbc);

        signupButton.addActionListener(e -> {
            new RegisterFrame();
            dispose(); 
        });
        
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 1;
        add(userField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Password:"), gbc);
        
        gbc.gridx = 1;
        add(passField, gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        add(loginButton, gbc);

        loginButton.addActionListener(e -> authenticateUser());
        
        setVisible(true);
    }

    private void authenticateUser() {
        String user = userField.getText();
        String pass = DatabaseHelper.hashPassword(new String(passField.getPassword()));

        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        
        try (Connection conn = DatabaseHelper.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user);
            pstmt.setString(2, pass);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int id = rs.getInt("id");
                String username = rs.getString("username");
                String role = rs.getString("role");
                
                dispose(); 

                if(role.equals("Admin")) {
                    new AdminDashboard();
                } else if(role.equals("Organizer")) {
                    new OrganizerDashboard(id, username);
                } else {
                    new AttendeeDashboard(id);
                }
                
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}