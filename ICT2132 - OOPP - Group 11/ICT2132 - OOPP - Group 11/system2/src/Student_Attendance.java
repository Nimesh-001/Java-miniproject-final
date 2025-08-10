import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.HashSet;
import java.util.Set;

public class Student_Attendance {

    public JPanel panal1;
    private JTextField textField1;
    private JTextField textField2;
    private JButton backButton;
    private JComboBox comboBox1; // For Course Selection
    private JComboBox comboBox2; // For Other Selection (e.g., Semester)
    private JButton viewButton;
    private JButton logoutButton;
    private JComboBox comboBox3; // For Whole Course Selection
    private JButton viewButtonwhole;
    private JScrollPane plane;
    private JTable table1;


    public Student_Attendance() {
        JFrame frame = new JFrame("Student_Attendance");
        frame.setContentPane(this.panal1);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.setResizable(false);
        frame.setSize(1000, 500);

        // For Whole Course Selection
        viewButtonwhole.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedCourse = (String) comboBox3.getSelectedItem();

                if (selectedCourse == null || selectedCourse.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please select a course.");
                    return;
                }

                // Split selected course to get Course Code and Session Type (Theory/Practical)
                String courseCode = selectedCourse.trim();
                String sessionType = "";

                // Check for session type (Theory/Practical) based on course code format
                if (courseCode.endsWith(" T")) {
                    courseCode = courseCode.substring(0, courseCode.length() - 2).trim();
                    sessionType = "T";  // Theory
                } else if (courseCode.endsWith(" P")) {
                    courseCode = courseCode.substring(0, courseCode.length() - 2).trim();
                    sessionType = "P";  // Practical
                }

                Dbconnector dbc = new Dbconnector();
                try (Connection con = dbc.getConnection()) {
                    if (con == null) {
                        JOptionPane.showMessageDialog(null, "Failed to connect to the database.");
                        return;
                    }

                    // Query for students' attendance for the selected course and session type
                    String studentQuery = "SELECT DISTINCT Student_Username FROM attendance WHERE LOWER(Course_code) = LOWER(?) AND LOWER(Session_Type) = LOWER(?) ORDER BY Student_Username";
                    try (PreparedStatement pst = con.prepareStatement(studentQuery)) {
                        pst.setString(1, courseCode);
                        pst.setString(2, sessionType);

                        try (ResultSet rs = pst.executeQuery()) {
                            DefaultTableModel model = new DefaultTableModel();
                            model.addColumn("Student Username");
                            model.addColumn("Attendance (%)");
                            model.addColumn("Eligibility");

                            boolean hasData = false;

                            while (rs.next()) {
                                String studentUsername = rs.getString("Student_Username");

                                int presentCount = 0;
                                int totalCount = 0;

                                // Query for attendance status based on the course, session type, and student
                                String countQuery = "SELECT Status FROM attendance WHERE LOWER(Course_code) = LOWER(?) AND LOWER(Session_Type) = LOWER(?) AND Student_Username = ?";
                                try (PreparedStatement pst2 = con.prepareStatement(countQuery)) {
                                    pst2.setString(1, courseCode);
                                    pst2.setString(2, sessionType);
                                    pst2.setString(3, studentUsername);

                                    try (ResultSet rs2 = pst2.executeQuery()) {
                                        while (rs2.next()) {
                                            String status = rs2.getString("Status");
                                            if ("Present".equalsIgnoreCase(status)) {
                                                presentCount++;
                                            }
                                            totalCount++;
                                        }
                                    }
                                }

                                int percentage = totalCount > 0 ? (int) ((presentCount * 100.0) / totalCount) : 0;
                                String eligibility = percentage >= 80 ? "Eligible" : "Not Eligible";

                                model.addRow(new Object[]{studentUsername, percentage + "%", eligibility});
                                hasData = true;
                            }

                            if (!hasData) {
                                model.addRow(new Object[]{"No data", "-", "-"});
                            }

                            table1.setModel(model);
                            table1.repaint();  // Refresh table display
                            plane.setViewportView(table1);
                        }
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Database error: " + ex.getMessage());
                }
            }
        });




        // For Course and Semester Selection
        viewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedUsername = (String) comboBox1.getSelectedItem();  // Student Username
                String selectedCourse = (String) comboBox2.getSelectedItem();    // Course Code

                if (selectedUsername == null || selectedUsername.isEmpty() ||
                        selectedCourse == null || selectedCourse.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please select both student username and course code.");
                    return;
                }

                Dbconnector dbc = new Dbconnector();
                try (Connection con = dbc.getConnection()) {
                    if (con == null) {
                        JOptionPane.showMessageDialog(null, "Failed to connect to the database.");
                        return;
                    }

                    // Query to select the session types (T/P)
                    String sessionTypeQuery = "SELECT DISTINCT Session_Type FROM attendance WHERE Student_Username = ? AND Course_code = ?";
                    try (PreparedStatement pstSessionType = con.prepareStatement(sessionTypeQuery)) {
                        pstSessionType.setString(1, selectedUsername);
                        pstSessionType.setString(2, selectedCourse);

                        try (ResultSet rsSessionType = pstSessionType.executeQuery()) {
                            DefaultTableModel model = new DefaultTableModel();
                            model.addColumn("Student Username");
                            model.addColumn("Session Type");
                            model.addColumn("Attendance (%)");
                            model.addColumn("Eligibility");

                            boolean hasData = false;

                            while (rsSessionType.next()) {
                                String sessionType = rsSessionType.getString("Session_Type"); // keep it T or P

                                int presentCount = 0;
                                int totalCount = 0;

                                String attendanceQuery = "SELECT Status FROM attendance WHERE Student_Username = ? AND Course_code = ? AND Session_Type = ?";
                                try (PreparedStatement pstAttendance = con.prepareStatement(attendanceQuery)) {
                                    pstAttendance.setString(1, selectedUsername);
                                    pstAttendance.setString(2, selectedCourse);
                                    pstAttendance.setString(3, sessionType);

                                    try (ResultSet rsAttendance = pstAttendance.executeQuery()) {
                                        while (rsAttendance.next()) {
                                            String status = rsAttendance.getString("Status");
                                            if ("Present".equalsIgnoreCase(status)) {
                                                presentCount++;
                                            }
                                            totalCount++;
                                        }
                                    }
                                }

                                int percentage = totalCount > 0 ? (int) (presentCount * 100.0 / totalCount) : 0;
                                String eligibility = percentage >= 80 ? "Eligible" : "Not Eligible";

                                // Display "T" as "Theory" and "P" as "Practical"
                                String displaySessionType = sessionType.equalsIgnoreCase("T") ? "Theory" :
                                        sessionType.equalsIgnoreCase("P") ? "Practical" : sessionType;

                                model.addRow(new Object[]{selectedUsername, displaySessionType, percentage + "%", eligibility});
                                hasData = true;
                            }

                            if (!hasData) {
                                model.addRow(new Object[]{"No data", "-", "-", "-"});
                            }

                            table1.setModel(model);
                        }
                    }

                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Database error: " + ex.getMessage());
                }
            }
        });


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
    }

    public static void main(String[] args) {
        new Student_Attendance();
    }
}
