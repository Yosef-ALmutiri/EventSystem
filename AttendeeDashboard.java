import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AttendeeDashboard extends JFrame {

    private int userId;
    private DefaultTableModel ticketsModel;

    public AttendeeDashboard(int userId) {
        this.userId = userId;
        setTitle("Attendee Dashboard");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel browsePanel = createBrowsePanel();
        tabbedPane.addTab("Browse Events", browsePanel);

        JPanel ticketsPanel = createMyTicketsPanel();
        tabbedPane.addTab("My Tickets", ticketsPanel);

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

    private JPanel createBrowsePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"ID", "Event", "Location", "Date", "Category", "Seats Available"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton bookBtn = new JButton("Book Ticket");
        JPanel btnPanel = new JPanel();
        btnPanel.add(bookBtn);

        loadAvailableEvents(model);

        bookBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row == -1) {
                JOptionPane.showMessageDialog(this, "Please select an event first!");
                return;
            }

            int eventId = (int) table.getValueAt(row, 0);
            int capacity = (int) table.getValueAt(row, 5);

            if(capacity > 0) {
                bookTicket(eventId);
                loadAvailableEvents(model);
            } else {
                JOptionPane.showMessageDialog(this, "Sorry, this event is fully booked!");
            }
        });

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadAvailableEvents(model));
        btnPanel.add(refreshBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createMyTicketsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"Ticket ID", "Event Title", "Date", "Status"};
        ticketsModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(ticketsModel);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton refreshBtn = new JButton("Refresh My Tickets");
        refreshBtn.addActionListener(e -> loadMyTickets(ticketsModel));

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);

        loadMyTickets(ticketsModel);

        return panel;
    }

    private void loadAvailableEvents(DefaultTableModel model) {
        model.setRowCount(0);
        String sql = "SELECT * FROM events WHERE capacity > 0";

        try (Connection conn = DatabaseHelper.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while(rs.next()) {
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

    private void loadMyTickets(DefaultTableModel model) {
        model.setRowCount(0);
        String sql = "SELECT t.id, e.title, e.date_time, t.status " +
                     "FROM tickets t JOIN events e ON t.event_id = e.id " +
                     "WHERE t.user_id = ?";

        try (Connection conn = DatabaseHelper.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while(rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("date_time"),
                    rs.getString("status")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void bookTicket(int eventId) {
        String checkSql = "SELECT 1 FROM tickets WHERE user_id = ? AND event_id = ?";
        // "capacity > 0" makes the seat check and the update one atomic step,
        // so an event can never go below 0 seats, even if the table on screen is out of date
        String updateSql = "UPDATE events SET capacity = capacity - 1 WHERE id = ? AND capacity > 0";
        String insertSql = "INSERT INTO tickets(user_id, event_id) VALUES(?, ?)";

        try (Connection conn = DatabaseHelper.connect()) {
            conn.setAutoCommit(false);

            try (PreparedStatement check = conn.prepareStatement(checkSql);
                 PreparedStatement pstmt1 = conn.prepareStatement(insertSql);
                 PreparedStatement pstmt2 = conn.prepareStatement(updateSql)) {

                check.setInt(1, userId);
                check.setInt(2, eventId);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        conn.rollback();
                        JOptionPane.showMessageDialog(this, "You already have a ticket for this event!");
                        return;
                    }
                }

                pstmt2.setInt(1, eventId);
                if (pstmt2.executeUpdate() == 0) {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this, "Sorry, this event is fully booked!");
                    return;
                }

                pstmt1.setInt(1, userId);
                pstmt1.setInt(2, eventId);
                pstmt1.executeUpdate();

                conn.commit();
                JOptionPane.showMessageDialog(this, "Ticket booked successfully!");
                loadMyTickets(ticketsModel);

            } catch (Exception e) {
                conn.rollback();
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error booking ticket.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
