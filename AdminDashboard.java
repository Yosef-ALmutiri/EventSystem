import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class AdminDashboard extends JFrame {

    public AdminDashboard() {
        setTitle("Admin Dashboard - Event System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutBtn = new JButton("Logout");

        logoutBtn.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });

        topPanel.add(logoutBtn);
        add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel usersPanel = createUsersPanel();
        tabbedPane.addTab("Manage Users", usersPanel);

        JPanel statsPanel = createStatsPanel();
        tabbedPane.addTab("System Reports", statsPanel);

        add(tabbedPane);
        setVisible(true);
    }

    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = { "ID", "Username", "Role" };
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        loadUsersData(model, "");

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton refreshBtn = new JButton("Refresh List");
        JButton deleteBtn = new JButton("Delete Selected User");
        JButton switchBtn = new JButton("Switch Role");

        buttonPanel.add(refreshBtn);
        buttonPanel.add(switchBtn);
        buttonPanel.add(deleteBtn);

        JPanel searchJPanel = new JPanel();
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");

        searchJPanel.add(new JLabel("Find user: "));
        searchJPanel.add(searchField);
        searchJPanel.add(searchButton);

        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            loadUsersData(model, "");
        });

        searchButton.addActionListener(e -> {
            String text = searchField.getText();
            loadUsersData(model, text);
        });

        switchBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a user first!");
            } else {
                int id = (int) table.getValueAt(selectedRow, 0);
                String currentRole = (String) table.getValueAt(selectedRow, 2);

                if(currentRole.equals("Admin")) {
                     JOptionPane.showMessageDialog(this, "Cannot change Admin role!");
                } else {
                    switchUserRole(id, currentRole);
                    loadUsersData(model, "");
                }
            }
        });

        deleteBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a user to delete!");
            } else {
                int id = (int) table.getValueAt(selectedRow, 0);
                String role = (String) table.getValueAt(selectedRow, 2);

                if (role.equals("Admin")) {
                    JOptionPane.showMessageDialog(this, "Cannot delete an Admin account!");
                } else {
                    deleteUser(id);
                    loadUsersData(model, "");
                }
            }
        });

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(searchJPanel, BorderLayout.NORTH);

        return panel;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] reportNames = {
                "Total Registrations per Event",
                "Most Attended Categories",
                "Capacity Utilization"
        };

        JComboBox<String> reportSelector = new JComboBox<>(reportNames);
        JButton generateBtn = new JButton("Generate Report");
        JTable table = new JTable();
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Choose report: "));
        top.add(reportSelector);
        top.add(generateBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        generateBtn.addActionListener(e -> {
            int idx = reportSelector.getSelectedIndex();
            String sql;

            if (idx == 0) {
                sql = """
                            SELECT
                              e.id AS event_id,
                              e.title AS event_title,
                              COUNT(t.id) AS total_registrations
                            FROM events e
                            LEFT JOIN tickets t
                              ON t.event_id = e.id
                            GROUP BY e.id, e.title
                            ORDER BY total_registrations DESC;
                        """;
            } else if (idx == 1) {
                sql = """
                            SELECT
                              e.category,
                              COUNT(t.id) AS total_registrations
                            FROM events e
                            JOIN tickets t
                              ON t.event_id = e.id
                            GROUP BY e.category
                            ORDER BY total_registrations DESC;
                        """;
            } else {
                sql = """
                            SELECT
                              e.id AS event_id,
                              e.title AS event_title,
                              e.capacity + COUNT(t.id) AS total_capacity,
                              COUNT(t.id) AS total_registrations,
                              ROUND((COUNT(t.id) * 100.0) / (e.capacity + COUNT(t.id)), 2) AS utilization_percent
                            FROM events e
                            LEFT JOIN tickets t
                              ON t.event_id = e.id
                            GROUP BY e.id, e.title, e.capacity
                            ORDER BY utilization_percent DESC;
                        """;
            }

            try {
                table.setModel(runQueryToTableModel(sql));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        return panel;
    }

    private DefaultTableModel runQueryToTableModel(String sql) throws Exception {
        try (Connection conn = DatabaseHelper.connect();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            var meta = rs.getMetaData();
            int cols = meta.getColumnCount();

            DefaultTableModel model = new DefaultTableModel();
            for (int i = 1; i <= cols; i++) {
                model.addColumn(meta.getColumnLabel(i));
            }

            while (rs.next()) {
                Object[] row = new Object[cols];
                for (int i = 1; i <= cols; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                model.addRow(row);
            }
            return model;
        }
    }

    private void loadUsersData(DefaultTableModel model, String searchTerm) {
        model.setRowCount(0);

        String sql;
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            sql = "SELECT id, username, role FROM users";
        } else {
            sql = "SELECT id, username, role FROM users WHERE username LIKE ?";
        }

        try (Connection conn = DatabaseHelper.connect();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                pstmt.setString(1, "%" + searchTerm + "%");
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[] { rs.getInt("id"), rs.getString("username"), rs.getString("role") });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteUser(int id) {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this user?", "Warning",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            // Delete the user's tickets first, so no ticket points to a missing user
            String deleteTicketsSql = "DELETE FROM tickets WHERE user_id = ?";
            String deleteUserSql = "DELETE FROM users WHERE id = ?";

            try (Connection conn = DatabaseHelper.connect();
                    PreparedStatement deleteTickets = conn.prepareStatement(deleteTicketsSql);
                    PreparedStatement deleteUser = conn.prepareStatement(deleteUserSql)) {
                conn.setAutoCommit(false);
                deleteTickets.setInt(1, id);
                deleteTickets.executeUpdate();
                deleteUser.setInt(1, id);
                deleteUser.executeUpdate();
                conn.commit();
                JOptionPane.showMessageDialog(this, "User deleted successfully!");

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting user: " + e.getMessage());
            }
        }
    }

    private void switchUserRole(int id, String currentRole) {
        String newRole = currentRole.equals("Organizer") ? "Attendee" : "Organizer";
        String sql = "UPDATE users SET role = ? WHERE id = ?";

        try (Connection conn = DatabaseHelper.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newRole);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "User role changed to: " + newRole);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating role: " + e.getMessage());
        }
    }
}
