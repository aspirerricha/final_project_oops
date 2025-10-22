// Must be placed at a location where AdminDashboardUI can access it.
// If you put it in the same file, remove the 'public' if it conflicts with the file name.
import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.table.DefaultTableModel;


class DisplayRecordsUI extends JFrame {

    // NOTE: This class assumes the existence of CrimeRecordDAO, CrimeRecord,
    // and the required database connectivity and dependencies are met.

    public DisplayRecordsUI() {
        setTitle("Display Crime Records");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Table model
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Case ID","Name", "Crime Type", "Date", "Location", "Status"}, 0);
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        try {

            CrimeRecordDAO dao = new CrimeRecordDAO(); // Assumed to exist
            List<CrimeRecord> records = dao.getAllCrimeRecords(); // Assumed to exist

            // Populate the table
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
            for (CrimeRecord crime : records) {
                model.addRow(new Object[]{
                        crime.getCaseId(),
                        crime.getDescription(),
                        crime.getCrimeType(),
                        sdf.format(crime.getDate()), // Format date for display
                        crime.getLocation(),
                        crime.getStatus(),
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching data from database: " + ex.getMessage());
        }
    }
}