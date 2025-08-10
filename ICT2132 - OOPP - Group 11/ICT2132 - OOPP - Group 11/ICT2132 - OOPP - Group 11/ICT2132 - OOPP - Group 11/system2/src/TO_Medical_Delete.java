import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TO_Medical_Delete {
    private JPanel panal1;
    private JButton logoutButton;
    private JButton attendenceButton;
    private JButton timetableButton;
    private JButton noticeButton;
    private JButton medicalButton;
    private JTextField textField1;
    private JTextField textField2;
    private JTextField textField3;
    private JLabel Course_code;
    private JLabel StudentID;
    private JLabel Session_Type;
    private JButton viewButton;
    private JButton deleteButton;
    private JTextArea textArea1;
    private JButton Back;

    public TO_Medical_Delete() {
        JFrame frame = new JFrame("TO_Medical_Delete");
        frame.setContentPane(this.panal1);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setSize(1000, 500);

        viewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String medicalId = textField1.getText().trim();
                String studentUsername = textField2.getText().trim();
                String courseCode = textField3.getText().trim();

                if (medicalId.isEmpty() || studentUsername.isEmpty() || courseCode.isEmpty()) {
                    textArea1.setText("Please enter all the required fields (Medical ID, Student Username, and Course Code).");
                    return;
                }

                String query = "SELECT * FROM medical WHERE Medical_id = ? AND Student_Username = ? AND Course_code = ?";

                try {
                    Dbconnector dbc = new Dbconnector();
                    Connection con = dbc.getConnection();

                    PreparedStatement ps = con.prepareStatement(query);
                    ps.setString(1, medicalId);
                    ps.setString(2, studentUsername);
                    ps.setString(3, courseCode);

                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        String status = rs.getString("Status");
                        String startDate = rs.getString("Start_date");
                        String endDate = rs.getString("End_date");
                        String reason = rs.getString("Reason");

                        // Debugging the result set
                        System.out.println("Medical record found:");
                        System.out.println("Status: " + status);
                        System.out.println("Start Date: " + startDate);
                        System.out.println("End Date: " + endDate);
                        System.out.println("Reason: " + reason);

                        textArea1.setText("Medical ID: " + medicalId +
                                "\nStudent Username: " + studentUsername +
                                "\nCourse Code: " + courseCode +
                                "\nStatus: " + status +
                                "\nStart Date: " + startDate +
                                "\nEnd Date: " + endDate +
                                "\nReason: " + reason);
                    } else {
                        textArea1.setText("No medical record found.");
                    }

                    rs.close();
                    ps.close();
                    con.close();

                } catch (SQLException ex) {
                    textArea1.setText("Error: " + ex.getMessage());
                    ex.printStackTrace(); // for debugging
                }
            }
        });


        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String medicalId = textField1.getText().trim();
                String studentUsername = textField2.getText().trim();
                String courseCode = textField3.getText().trim();

                if (medicalId.isEmpty() || studentUsername.isEmpty() || courseCode.isEmpty()) {
                    textArea1.setText("Please enter all the required fields (Medical ID, Student Username, and Course Code).");
                    return;
                }

                // Debugging values before deleting
                System.out.println("Deleting record with:");
                System.out.println("Medical ID: " + medicalId);
                System.out.println("Student Username: " + studentUsername);
                System.out.println("Course Code: " + courseCode);

                String deleteQuery = "DELETE FROM medical WHERE Medical_id = ? AND Student_Username = ? AND Course_code = ?";

                try {
                    Dbconnector dbc = new Dbconnector();
                    Connection con = dbc.getConnection();
                    PreparedStatement ps = con.prepareStatement(deleteQuery);

                    ps.setString(1, medicalId);
                    ps.setString(2, studentUsername);
                    ps.setString(3, courseCode);

                    int rowsAffected = ps.executeUpdate();

                    if (rowsAffected > 0) {
                        textArea1.setText("Medical record deleted successfully.");
                    } else {
                        textArea1.setText("No matching medical record found to delete.");
                    }

                    ps.close();
                    con.close();

                } catch (SQLException ex) {
                    textArea1.setText("Error: " + ex.getMessage());
                    ex.printStackTrace();  // Debugging for SQLException
                }
            }
        });

        Back.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new TO_Medical();
            }
        });
    }

    public static void main(String[] args) {

        new TO_Medical_Delete();
    }
}
