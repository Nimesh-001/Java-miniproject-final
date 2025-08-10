import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.sql.*;

public class Student_Medical {
    public JPanel panal1;
    private JTable table1;
    private JTextField textField7; // For future use
    private JButton tables;
    private JPanel panal2;
    private JButton backButton;
    private JComboBox comboBox1;
    private JButton logoutButton;
    private JButton viewButton;

    public Student_Medical() {
        JFrame frame = new JFrame("Student_Medical");
        frame.setContentPane(this.panal1);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.setResizable(false);
        frame.setSize(1000, 500);

        // Display medical records from the 'medical' table
        Dbconnector dbc = new Dbconnector();  // Using your Dbconnector class
        Connection con = dbc.getConnection();

        if (con != null) {
            try {
                // SQL query updated to match the new table structure
                String sql = "SELECT Student_Username, Course_code, Submission_date, Start_date, End_date, Status FROM medical ORDER BY Submission_date DESC";
                PreparedStatement pst = con.prepareStatement(sql);
                ResultSet rs = pst.executeQuery();

                DefaultTableModel model = new DefaultTableModel();
                model.addColumn("Username");
                model.addColumn("Course Code");
                model.addColumn("Submission Date");
                model.addColumn("Start Date");
                model.addColumn("End Date");
                model.addColumn("Status");

                while (rs.next()) {
                    String username = rs.getString("Student_Username");
                    String courseCode = rs.getString("Course_code");
                    String submissionDate = rs.getString("Submission_date");
                    String startDate = rs.getString("Start_date");
                    String endDate = rs.getString("End_date");
                    String status = rs.getString("Status");

                    // Add the data to the table model
                    model.addRow(new Object[]{username, courseCode, submissionDate, startDate, endDate, status});
                }

                // Set the table model to the table
                table1.setModel(model);

                // Optional: Adjust column widths
                table1.getColumnModel().getColumn(0).setPreferredWidth(150); // Username
                table1.getColumnModel().getColumn(1).setPreferredWidth(100); // Course Code
                table1.getColumnModel().getColumn(2).setPreferredWidth(120); // Submission Date
                table1.getColumnModel().getColumn(3).setPreferredWidth(120); // Start Date
                table1.getColumnModel().getColumn(4).setPreferredWidth(120); // End Date
                table1.getColumnModel().getColumn(5).setPreferredWidth(100); // Status
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Database error: " + ex.getMessage());
            } finally {
                try {
                    con.close(); // Always close the connection after use
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        } else {
            JOptionPane.showMessageDialog(null, "Database connection failed.");
        }



        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new Studentdashboard();
            }
        });

        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new form();
            }
        });
        viewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedUsername = (String) comboBox1.getSelectedItem();  // Get selected student username

                if (selectedUsername == null || selectedUsername.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please select a student username.");
                    return;
                }

                Dbconnector dbc = new Dbconnector();
                try (Connection con = dbc.getConnection()) {
                    if (con == null) {
                        JOptionPane.showMessageDialog(null, "Failed to connect to the database.");
                        return;
                    }

                    // Query to fetch data from the medical table for the selected username
                    String sql = "SELECT Medical_id, Submission_date, Start_date, End_date, Status FROM medical WHERE Student_Username = ?";
                    try (PreparedStatement pst = con.prepareStatement(sql)) {
                        pst.setString(1, selectedUsername);

                        try (ResultSet rs = pst.executeQuery()) {
                            DefaultTableModel model = new DefaultTableModel();
                            model.addColumn("Medical ID");
                            model.addColumn("Submission Date");
                            model.addColumn("Start Date");
                            model.addColumn("End Date");
                            model.addColumn("Status");

                            boolean dataFound = false;

                            while (rs.next()) {
                                // If records are found, populate the table
                                String medicalId = rs.getString("Medical_id");
                                String submissionDate = rs.getString("Submission_date");
                                String startDate = rs.getString("Start_date");
                                String endDate = rs.getString("End_date");
                                String status = rs.getString("Status");

                                model.addRow(new Object[]{medicalId, submissionDate, startDate, endDate, status});
                                dataFound = true;
                            }

                            if (dataFound) {
                                table1.setModel(model);  // Display the data in the table
                            } else {
                                // Add a row with the message when no data is found
                                model.addRow(new Object[]{"No medicals submitted", "", "", "", ""});
                                table1.setModel(model);  // Display the message in the table
                            }
                        }
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Database error: " + ex.getMessage());
                }
            }
        });
    }

    public static void main(String[] args) {

        new Student_Medical();
    }
}
