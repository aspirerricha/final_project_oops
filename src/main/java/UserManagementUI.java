import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import org.mindrot.jbcrypt.BCrypt; // Required for secure password hashing


public class UserManagementUI extends JFrame implements ActionListener {

    private JTextArea displayArea;
    // userIdField is used for Search, Delete, and Update Role actions.
    private JTextField userIdField, usernameField, roleField, passwordField;
    private JButton addButton, searchButton, deleteButton, updateRoleButton, viewAllButton;

    // ====================================================================
    // 1. DATABASE UTILITY (BACKEND LOGIC)
    // ====================================================================

    private static class UserDatabaseUtil {
        // --- JDBC CONNECTION DETAILS ---
        private static final String DB_URL = "jdbc:mysql://localhost:3306/crimerecords?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        private static final String USER = "root";
        private static final String PASS = "Galaxy18@"; // Update this if your password is not 'root'

        private static Connection getConnection() throws SQLException {
            return DriverManager.getConnection(DB_URL, USER, PASS);
        }

        public static boolean addUser(Integer id, String username, String role, String rawPassword) {
            // Core Security Step: Hash the password using BCrypt
            String hashedPassword = BCrypt.hashpw(rawPassword, BCrypt.gensalt());

            String sql = "INSERT INTO users (id, username, password_hash, user_role, is_active) VALUES (?, ?, ?, ?, TRUE)";

            try (Connection conn = getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.setString(2, username);
                pstmt.setString(3, hashedPassword);
                pstmt.setString(4, role.toUpperCase());

                return pstmt.executeUpdate() > 0;

            } catch (SQLException ex) {
                System.err.println("Database error during user addition:");
                ex.printStackTrace();
                return false;
            }
        }

        public static ResultSet searchUserById(int userId) throws SQLException {
            String sql = "SELECT id, username, user_role, is_active FROM users WHERE id = ?";
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);

            // Caller (UI method) is responsible for closing the ResultSet AND the Connection
            return pstmt.executeQuery();
        }

        public static boolean deleteUser(int userId) {
            String sql = "DELETE FROM users WHERE id = ?";
            try (Connection conn = getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, userId);
                return pstmt.executeUpdate() > 0;

            } catch (SQLException ex) {
                System.err.println("Database error during user deletion:");
                ex.printStackTrace();
                return false;
            }
        }

        public static boolean updateRole(int userId, String newRole) {
            String sql = "UPDATE users SET user_role = ? WHERE id = ?";
            try (Connection conn = getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, newRole.toUpperCase());
                pstmt.setInt(2, userId);
                return pstmt.executeUpdate() > 0;

            } catch (SQLException ex) {
                System.err.println("Database error during role update:");
                ex.printStackTrace();
                return false;
            }
        }

        public static ResultSet viewAllUsers() throws SQLException {
            String sql = "SELECT id, username, user_role, is_active FROM users ORDER BY id ASC";
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            return pstmt.executeQuery();
        }
    }

    // ====================================================================
    // 2. FRONTEND UI (UserManagementUI)
    // ====================================================================

    public UserManagementUI() {
        setTitle("CRMS Secure User Management");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- Input Panel ---
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("User Details / Search"));

        userIdField = new JTextField(10);
        usernameField = new JTextField(10);
        roleField = new JTextField(10);
        passwordField = new JPasswordField(10);

        inputPanel.add(new JLabel("User ID (Add/Search/Delete/Update):"));
        inputPanel.add(userIdField);
        inputPanel.add(new JLabel("Username:"));
        inputPanel.add(usernameField);
        inputPanel.add(new JLabel("Role (ADMIN/OFFICER/USER):"));
        inputPanel.add(roleField);
        inputPanel.add(new JLabel("Password (For New User):"));
        inputPanel.add(passwordField);

        // --- Button Panel ---
        JPanel controlPanel = new JPanel(new FlowLayout());
        addButton = new JButton("Add User (SECURE)");
        searchButton = new JButton("Search by ID");
        deleteButton = new JButton("Delete User");
        updateRoleButton = new JButton("Update Role");
        viewAllButton = new JButton("View All Users");

        // Style buttons slightly
        addButton.setBackground(new Color(46, 139, 87));
        addButton.setForeground(Color.WHITE);

        searchButton.setBackground(new Color(30, 144, 255));
        searchButton.setForeground(Color.WHITE);

        deleteButton.setBackground(new Color(255, 69, 0));
        deleteButton.setForeground(Color.WHITE);

        updateRoleButton.setBackground(new Color(255, 165, 0));
        updateRoleButton.setForeground(Color.BLACK);

        viewAllButton.setBackground(new Color(192, 192, 192));
        viewAllButton.setForeground(Color.BLACK);


        addButton.addActionListener(this);
        searchButton.addActionListener(this);
        deleteButton.addActionListener(this);
        updateRoleButton.addActionListener(this);
        viewAllButton.addActionListener(this);

        controlPanel.add(addButton);
        controlPanel.add(searchButton);
        controlPanel.add(deleteButton);
        //controlPanel.add(updateRoleButton);
        //controlPanel.add(viewAllButton);

        inputPanel.add(new JLabel()); // Placeholder
        inputPanel.add(controlPanel);

        add(inputPanel, BorderLayout.NORTH);

        // --- Display Panel ---
        displayArea = new JTextArea("User data will appear here...", 20, 50);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        displayArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(displayArea);
        add(scrollPane, BorderLayout.CENTER);

        // Initial load
        viewAllUsers();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addButton) {
            addNewUser();
        } else if (e.getSource() == searchButton) {
            searchUserById();
        } else if (e.getSource() == deleteButton) {
            deleteUser();
        } else if (e.getSource() == updateRoleButton) {
            updateRole();
        } else if (e.getSource() == viewAllButton) {
            viewAllUsers();
        }
    }

    private void addNewUser() {
        String userIdText = userIdField.getText().trim();
        String username = usernameField.getText().trim();
        String role = roleField.getText().trim();
        String password = passwordField.getText();

        int id;
        id = Integer.parseInt(userIdText);

        if (username.isEmpty() || role.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username, Role, and Password are required for adding a user.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Call the secure utility method
        if (UserDatabaseUtil.addUser(id, username, role, password)) {
            JOptionPane.showMessageDialog(this, "User " + username + " added and securely hashed.", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            viewAllUsers();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add user (check console for DB error or if username exists).", "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchUserById() {
        String userIdText = userIdField.getText().trim();
        if (userIdText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a User ID to search.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int userId = Integer.parseInt(userIdText);

            // Use try-with-resources to ensure both ResultSet and Connection are closed
            try (ResultSet rs = UserDatabaseUtil.searchUserById(userId);
                 Connection conn = rs.getStatement().getConnection()) { // Get the connection from the statement for closing

                displayArea.setText("");
                if (rs.next()) {
                    String result = String.format("User Found:\nID: %d\nUsername: %s\nRole: %s\nStatus: %s\n",
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("user_role"),
                            rs.getBoolean("is_active") ? "ACTIVE" : "INACTIVE");
                    displayArea.append(result);
                } else {
                    displayArea.setText("No user found with ID: " + userId);
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Database error during search.", "DB Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "User ID must be a number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteUser() {
        String userIdText = userIdField.getText().trim();
        if (userIdText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a User ID to delete.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int userId = Integer.parseInt(userIdText);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete user ID " + userId + "?",
                    "Confirm Deletion", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (UserDatabaseUtil.deleteUser(userId)) {
                    JOptionPane.showMessageDialog(this, "User ID " + userId + " deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearFields();
                    viewAllUsers();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete user. ID might not exist.", "DB Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "User ID must be a number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateRole() {
        String userIdText = userIdField.getText().trim();
        String newRole = roleField.getText().trim();

        if (userIdText.isEmpty() || newRole.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter User ID and the New Role to update.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int userId = Integer.parseInt(userIdText);

            if (UserDatabaseUtil.updateRole(userId, newRole)) {
                JOptionPane.showMessageDialog(this, "Role for User ID " + userId + " updated to " + newRole + ".", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                viewAllUsers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update role. ID might not exist.", "DB Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "User ID must be a number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewAllUsers() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(" %-5s | %-20s | %-10s | %s\n", "ID", "USERNAME", "ROLE", "ACTIVE"));
        sb.append("----------------------------------------------------------------\n");

        // Use try-with-resources to ensure both ResultSet and Connection are closed
        try (ResultSet rs = UserDatabaseUtil.viewAllUsers();
             Connection conn = rs.getStatement().getConnection()) {

            if (!rs.isBeforeFirst() && !rs.isLast()) { // Check if the ResultSet is empty
                displayArea.setText("The database currently contains no users.");
                return;
            }

            while (rs.next()) {
                String status = rs.getBoolean("is_active") ? "YES" : "NO";
                sb.append(String.format("%-5d | %-20s | %-10s | %s\n",
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("user_role"),
                        status));
            }
            displayArea.setText(sb.toString());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error loading all users.", "DB Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void clearFields() {
        // Clear all fields except User ID (which is often reused for follow-up actions)
        usernameField.setText("");
        roleField.setText("");
        passwordField.setText("");
        // userIdField.setText(""); // Keeping this for quick reuse in subsequent search/delete/update actions
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new UserManagementUI().setVisible(true);
        });
    }
}
