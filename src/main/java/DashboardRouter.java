import javax.swing.*;
import java.awt.*;

/**
 * DashboardRouter is responsible for checking the authenticated user's role
 * and launching the corresponding dashboard UI. The placeholder UIs are
 * defined internally as private nested classes.
 */
public class DashboardRouter {

    /**
     * Examines the user's role and routes the application flow.
     * * @param username The authenticated user's username.
     * @param userRole The role string of the authenticated user (e.g., "ADMIN", "OFFICER").
     */
    public static void routeToDashboard(String username, String userRole) {
        // Ensure the role is uppercase for reliable checking
        String role = userRole.toUpperCase();

        // --- START ROLE-BASED ROUTING LOGIC ---

        if (role.equals("ADMIN")) {
            // PATH 1: Admin Dashboard
            AdminDashboardUI.main(null);

            // TODO FOR ADMIN TEAM: Replace 'new AdminPagePlaceholder(...)' with the final Admin Dashboard class

        } else if (role.equals("OFFICER") || role.equals("USER")) {
            // PATH 2: Officer/User Dashboard
             DashboardUI.main(null);

            // TODO FOR OFFICER TEAM: Replace 'new OfficerPagePlaceholder(...)' with the final Officer Dashboard class

        } else {
            JOptionPane.showMessageDialog(null, "Login successful, but role is unrecognized: " + role, "Routing Error", JOptionPane.ERROR_MESSAGE);
        }
        // --- END ROLE-BASED ROUTING LOGIC ---
    }


}
