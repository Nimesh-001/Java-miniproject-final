import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class TO_Medical_Add {
    public JPanel panal1;
    private JTextField textField1;  // Medical ID
    private JTextField textField2;  // Submission Date
    private JTextField textField4;  // Start Date
    private JTextField textField5;  // End Date
    private JTextField textField6;  // Reason
    private JTextField textField7;  // Course Code
    private JTextField textField8;  // Student Username
    private JLabel Medical_id;
    private JLabel Submission_Date;
    private JLabel status;
    private JLabel Start_Date;
    private JLabel End_Date;
    private JLabel Reason;
    private JLabel Course_code;
    private JLabel Student_ID;
    private JLabel TO_ID;
    private JTextArea textArea1;
    private JButton Addbutton;
    private JButton Back;
    private JTable table1;
    private JComboBox<String> comboBoxStatus; // New dropdown for status
    private JComboBox<String> comboBoxToID;   // New dropdown for TO ID

    private DefaultTableModel tableModel;

    public TO_Medical_Add() {
        JFrame frame = new JFrame("TO_Medical_Add");
        frame.setContentPane(this.panal1);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setSize(1000, 650);

        // Initialize dropdowns
        comboBoxStatus.addItem("Approved");
        comboBoxStatus.addItem("Pending");
        comboBoxStatus.setSelectedIndex(-1);

        comboBoxToID.addItem("TO0001");
        comboBoxToID.addItem("TO0002");
        comboBoxToID.addItem("TO0003");
        comboBoxToID.addItem("TO0004");
        comboBoxToID.setSelectedIndex(-1);

        tableModel = new DefaultTableModel(
                new String[]{"Medical_id", "Submission_date", "Status", "Start_date", "End_date", "Reason", "Course_code", "Student_Username", "TO_Username"},
                0
        );
        table1.setModel(tableModel);

        loadMedicalRecords();

        Addbutton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String medicalId = textField1.getText().trim();
                String submissionDate = textField2.getText().trim();
                String status = (String) comboBoxStatus.getSelectedItem();
                String startDate = textField4.getText().trim();
                String endDate = textField5.getText().trim();
                String reason = textField6.getText().trim();
                String courseCode = textField7.getText().trim();
                String studentUsername = textField8.getText().trim();
                String toUsername = (String) comboBoxToID.getSelectedItem();

                if (medicalId.isEmpty() || submissionDate.isEmpty() || status == null || startDate.isEmpty() ||
                        endDate.isEmpty() || reason.isEmpty() || courseCode.isEmpty() ||
                        studentUsername.isEmpty() || toUsername == null) {
                    textArea1.setText("Please fill in all fields.");
                    return;
                }

                String insertQuery = "INSERT INTO medical (Medical_id, Submission_date, Status, Start_date, End_date, Reason, Course_code, Student_Username, TO_Username) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

                try {
                    Dbconnector dbc = new Dbconnector();
                    Connection con = dbc.getConnection();

                    if (con != null) {
                        con.setAutoCommit(false);  // Start transaction

                        PreparedStatement ps = con.prepareStatement(insertQuery);
                        ps.setString(1, medicalId);
                        ps.setString(2, submissionDate);
                        ps.setString(3, status);
                        ps.setString(4, startDate);
                        ps.setString(5, endDate);
                        ps.setString(6, reason);
                        ps.setString(7, courseCode);
                        ps.setString(8, studentUsername);
                        ps.setString(9, toUsername);

                        int insertResult = ps.executeUpdate();

                        String updateQuery = "UPDATE attendance SET Medical_id = ? WHERE Course_code = ? AND Student_Username = ? AND Session_date BETWEEN ? AND ? AND LOWER(Status) = 'absent'";
                        PreparedStatement updatePs = con.prepareStatement(updateQuery);
                        updatePs.setString(1, medicalId);
                        updatePs.setString(2, courseCode);
                        updatePs.setString(3, studentUsername);
                        updatePs.setString(4, startDate);
                        updatePs.setString(5, endDate);

                        int updatedRows = updatePs.executeUpdate();

                        if (insertResult > 0) {
                            con.commit();

                            textArea1.setText("Medical record added successfully.\n" +
                                    updatedRows + " attendance record(s) updated.");
                            tableModel.addRow(new Object[]{
                                    medicalId, submissionDate, status, startDate, endDate, reason,
                                    courseCode, studentUsername, toUsername
                            });
                        } else {
                            con.rollback();
                            textArea1.setText("Failed to add medical record.");
                        }

                        ps.close();
                        updatePs.close();
                        con.close();
                    } else {
                        textArea1.setText("Database connection failed.");
                    }

                } catch (SQLException ex) {
                    textArea1.setText("Error: " + ex.getMessage());
                }
            }
        });

        Back.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new TO_Medical();  // Adjust class name if different
            }
        });
    }

    private void loadMedicalRecords() {
        String query = "SELECT * FROM medical";
        try {
            Dbconnector dbc = new Dbconnector();
            Connection con = dbc.getConnection();

            if (con != null) {
                PreparedStatement ps = con.prepareStatement(query);
                ResultSet rs = ps.executeQuery();

                tableModel.setRowCount(0);

                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                            rs.getString("Medical_id"),
                            rs.getString("Submission_date"),
                            rs.getString("Status"),
                            rs.getString("Start_date"),
                            rs.getString("End_date"),
                            rs.getString("Reason"),
                            rs.getString("Course_code"),
                            rs.getString("Student_Username"),
                            rs.getString("TO_Username")
                    });
                }

                rs.close();
                ps.close();
                con.close();
            } else {
                textArea1.setText("Database connection failed.");
            }

        } catch (SQLException ex) {
            textArea1.setText("Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new TO_Medical_Add();
    }
}
