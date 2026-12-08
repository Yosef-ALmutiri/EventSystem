import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class OrganizerDashboard extends JFrame {

    private int organizerId;
    private String organizerUsername;

    public OrganizerDashboard(int userId, String username) {
        this.organizerId = userId;
        this.organizerUsername = username;

        setTitle("Organizer Dashboard - " + username);
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel eventsPanel = createEventsManagementPanel();
        tabbedPane.addTab("Manage My Events", eventsPanel);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });

        add(tabbedPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(logoutBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel createEventsManagementPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Create New Event"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField titleField = new JTextField(15);
        JTextField locField = new JTextField(15);

        SpinnerDateModel dateModel = new SpinnerDateModel();
        JSpinner dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setValue(new Date());

        JTextField capField = new JTextField(5);
        String[] categories = {"Conference", "Workshop", "Concert", "Sports", "Exhibition", "Other"};
        JComboBox<String> categoryCombo = new JComboBox<>(categories);
        JButton addBtn = new JButton("Add Event");

        gbc.gridx=0; gbc.gridy=0; formPanel.add(new JLabel("Title:"), gbc);
        gbc.gridx=1; gbc.gridy=0; formPanel.add(titleField, gbc);

        gbc.gridx=0; gbc.gridy=1; formPanel.add(new JLabel("Location:"), gbc);
        gbc.gridx=1; gbc.gridy=1; formPanel.add(locField, gbc);

        gbc.gridx=2; gbc.gridy=0; formPanel.add(new JLabel("Date:"), gbc);
        gbc.gridx=3; gbc.gridy=0; formPanel.add(dateSpinner, gbc);

        gbc.gridx=2; gbc.gridy=1; formPanel.add(new JLabel("Capacity:"), gbc);
        gbc.gridx=3; gbc.gridy=1; formPanel.add(capField, gbc);

        gbc.gridx=0; gbc.gridy=2; formPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx=1; gbc.gridy=2; formPanel.add(categoryCombo, gbc);

        gbc.gridx=1; gbc.gridy=3; gbc.gridwidth=2;
        formPanel.add(addBtn, gbc);

        String[] columns = {"ID", "Title", "Location", "Date", "Category", "Seats Left"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        loadMyEvents(model);

        addBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String loc = locField.getText().trim();
            String capStr = capField.getText().trim();
            String category = (String) categoryCombo.getSelectedItem();

            Date selectedDate = (Date) dateSpinner.getValue();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String date = dateFormat.format(selectedDate);

            if(title.isEmpty() || loc.isEmpty() || capStr.isEmpty()){
                JOptionPane.showMessageDialog(this, "Please fill all fields");
                return;
            }

            try {
                int capacity = Integer.parseInt(capStr);
                if (capacity <= 0) {
                    JOptionPane.showMessageDialog(this, "Capacity must be greater than 0!");
                    return;
                }
                if (addNewEvent(title, loc, date, category, capacity)) {
                    loadMyEvents(model);
                    titleField.setText(""); locField.setText("");
                    capField.setText("");
                    JOptionPane.showMessageDialog(this, "Event Added Successfully!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Capacity must be a number!");
            }
        });

        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        return mainPanel;
    }

    private void loadMyEvents(DefaultTableModel model) {
        model.setRowCount(0);
        String sql = "SELECT * FROM events WHERE organizer_id = ?";

        try (Connection conn = DatabaseHelper.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, this.organizerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("location"),
                    rs.getString("date_time"),
                    rs.getString("category"),
                    rs.getInt("capacity")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean addNewEvent(String title, String loc, String date, String category, int cap) {
        String sql = "INSERT INTO events(title, location, date_time, category, capacity, organizer_id) VALUES(?,?,?,?,?,?)";

        try (Connection conn = DatabaseHelper.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, title);
            pstmt.setString(2, loc);
            pstmt.setString(3, date);
            pstmt.setString(4, category);
            pstmt.setInt(5, cap);
            pstmt.setInt(6, this.organizerId);

            pstmt.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding event: " + e.getMessage());
            return false;
        }
    }
}
