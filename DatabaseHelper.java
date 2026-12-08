import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseHelper {

    private static final String URL = "jdbc:sqlite:events.db";

    public static Connection connect() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL);
    }

    public static void initializeDatabase() {
        try (Connection conn = connect();
                Statement stmt = conn.createStatement()) {

            String sqlUsers = "CREATE TABLE IF NOT EXISTS users ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "username TEXT NOT NULL UNIQUE,"
                    + "password TEXT NOT NULL,"
                    + "role TEXT NOT NULL"
                    + ");";

            String sqlEvents = "CREATE TABLE IF NOT EXISTS events ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "title TEXT NOT NULL,"
                    + "location TEXT,"
                    + "date_time TEXT,"
                    + "capacity INTEGER,"
                    + "organizer_id INTEGER,"
                    + "FOREIGN KEY (organizer_id) REFERENCES users(id)"
                    + ");";

            String sqlTickets = "CREATE TABLE IF NOT EXISTS tickets ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "user_id INTEGER,"
                    + "event_id INTEGER,"
                    + "status TEXT DEFAULT 'Confirmed',"
                    + "FOREIGN KEY (user_id) REFERENCES users(id),"
                    + "FOREIGN KEY (event_id) REFERENCES events(id)"
                    + ");";

            stmt.execute(sqlUsers);
            stmt.execute(sqlEvents);

            try {
                stmt.execute("ALTER TABLE events ADD COLUMN category TEXT");
            } catch (Exception ignored) {

            }

            stmt.execute(sqlTickets);

            createDefaultAdmin(conn);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static String hashPassword(String base) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(base.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private static void createDefaultAdmin(Connection conn) {
        String checkSql = "SELECT id FROM users WHERE username = 'admin'";
        String insertSql = "INSERT INTO users(username, password, role) VALUES('admin', '" + hashPassword("1234") + "', 'Admin')";

        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(checkSql)) {

            if (!rs.next()) {
                stmt.execute(insertSql);
                System.out.println("Admin account created");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
