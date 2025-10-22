import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
// Note: BCrypt is not needed for viewing users, so we omit the import.

public class ViewLogsUI extends JFrame {

    // Columns matching the fields selected by the database query
    private static final String[] COLUMN_NAMES = {"ID", "Username", "Role", "Active Status"};

    // ====================================================================
    // 1. DATABASE UTILITY (BACKEND LOGIC) - Copied and adapted from UserManagementUI
    // ====================================================================

    private static class UserDatabaseUtil {
        // --- JDBC CONNECTION DETAILS (Must be correct for your environment) ---
        private static final String DB_URL = "jdbc:mysql://localhost:3306/crimerecords?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        private static final String USER = "root";
        private static final String PASS = "Galaxy18@";

        private static Connection getConnection() throws SQLException {
            // Note: The driver is automatically registered since Java 6
            return DriverManager.getConnection(DB_URL, USER, PASS);
        }

        // This is the only method needed for viewing all users
        public static ResultSet viewAllUsers() throws SQLException {
            String sql = "SELECT id, username, user_role, is_active FROM users ORDER BY id ASC";
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            // Caller is responsible for closing the ResultSet AND the Connection via the statement
            return pstmt.executeQuery();
        }
    }

    // ====================================================================
    // 2. FRONTEND UI (ViewUsersTableUI)
    // ====================================================================

    public ViewLogsUI() {
        setTitle("CRMS - All Users List (Table View)");
        setSize(800, 500);
        setLocationRelativeTo(null);
        // Closing this window won't terminate the main application (if running)
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Setup Table Model (Data Structure)
        DefaultTableModel model = new DefaultTableModel(COLUMN_NAMES, 0) {
            // Override method to make all cells non-editable
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);

        // Add the table to a scroll pane and put it in the frame
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Fetch data and populate the table
        loadUserData(model);

        setVisible(true);
    }

    private void loadUserData(DefaultTableModel model) {
        // Use try-with-resources to ensure both ResultSet and Connection are closed safely
        try (ResultSet rs = UserDatabaseUtil.viewAllUsers();
             Connection conn = rs.getStatement().getConnection()) {

            if (rs == null) {
                JOptionPane.showMessageDialog(this, "Failed to connect to the database or execute query.", "Database Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if the ResultSet is empty
            if (!rs.isBeforeFirst() && !rs.isLast()) {
                JOptionPane.showMessageDialog(this, "The database currently contains no users.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            model.setRowCount(0); // Clear any existing rows

            // Loop through the results and populate the table model
            while (rs.next()) {
                String status = rs.getBoolean("is_active") ? "ACTIVE" : "INACTIVE";

                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("user_role"),
                        status
                });
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error fetching user data. Check DB status: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ViewLogsUI();
        });
    }
}