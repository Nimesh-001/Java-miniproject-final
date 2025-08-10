import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.text.DecimalFormat;

public class ViewGPA2 {
    private JPanel panel1;
    private JTextField textField1;
    private JComboBox comboBox1;
    private JButton VIEWButton;
    private JComboBox comboBox2;
    private JButton VIEWButton2;
    private JTable table1;
    private JButton backButton;
    private JButton logoutButton;

    public ViewGPA2() {
        JFrame frame = new JFrame("ViewGPA");
        frame.setContentPane(this.panel1);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setSize(1000, 500);
        frame.setVisible(true);

        // Add course codes
        String[] courseCodes = {"ICT2113", "ICT2122", "ICT2142", "ICT2152", "ICT2133"};
        for (String code : courseCodes) {
            comboBox1.addItem(code);
            comboBox2.addItem(code);
        }

        // View GPA for a specific student + course
        VIEWButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String studentUsername = textField1.getText().trim();
                String courseCode = (String) comboBox1.getSelectedItem();

                if (studentUsername.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please enter student username.");
                    return;
                }

                Dbconnector db = new Dbconnector();
                Connection con = db.getConnection();

                try {
                    PreparedStatement ps = con.prepareStatement(
                            "SELECT m.*, cu.Credits FROM Marks m " +
                                    "JOIN Course_unit cu ON m.Course_code = cu.Course_code " +
                                    "WHERE m.Student_Username = ? AND m.Course_code = ?"
                    );
                    ps.setString(1, studentUsername);
                    ps.setString(2, courseCode);
                    ResultSet rs = ps.executeQuery();

                    DefaultTableModel model = new DefaultTableModel();
                    model.addColumn("Student");
                    model.addColumn("Course");
                    model.addColumn("Final Mark");
                    model.addColumn("Grade");
                    model.addColumn("Course GPA");

                    while (rs.next()) {
                        double finalMark = calculateFinalMark(courseCode, rs);
                        String grade = getGrade(finalMark);
                        double gpaValue = getGPAValue(finalMark);
                        double credit = rs.getDouble("Credits");
                        double weightedGPA = gpaValue * credit;

                        model.addRow(new Object[]{
                                studentUsername,
                                courseCode,
                                roundToOneDecimal(finalMark),
                                grade,
                                roundToOneDecimal(weightedGPA)
                        });
                    }

                    table1.setModel(model);

                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        });

        // View GPA for all students in a selected course
        VIEWButton2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String courseCode = (String) comboBox2.getSelectedItem();

                Dbconnector db = new Dbconnector();
                Connection con = db.getConnection();

                try {
                    PreparedStatement ps = con.prepareStatement(
                            "SELECT m.*, cu.Credits FROM Marks m " +
                                    "JOIN Course_unit cu ON m.Course_code = cu.Course_code " +
                                    "WHERE m.Course_code = ?"
                    );
                    ps.setString(1, courseCode);
                    ResultSet rs = ps.executeQuery();

                    DefaultTableModel model = new DefaultTableModel();
                    model.addColumn("Student");
                    model.addColumn("Course");
                    model.addColumn("Final Mark");
                    model.addColumn("Grade");
                    model.addColumn("Course GPA");

                    while (rs.next()) {
                        String studentUsername = rs.getString("Student_Username");
                        double finalMark = calculateFinalMark(courseCode, rs);
                        String grade = getGrade(finalMark);
                        double gpaValue = getGPAValue(finalMark);
                        double credit = rs.getDouble("Credits");
                        double weightedGPA = gpaValue * credit;

                        model.addRow(new Object[]{
                                studentUsername,
                                courseCode,
                                roundToOneDecimal(finalMark),
                                grade,
                                roundToOneDecimal(weightedGPA)
                        });
                    }

                    table1.setModel(model);

                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        });

        // Back and Logout buttons


        logoutButton.addActionListener(e -> {
            frame.dispose();
            new form(); // Opens your login or home screen
        });
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new GPA_GradeDashbord2();
            }
        });
    }

    // Calculate final mark based on course-specific rules
    private double calculateFinalMark(String courseCode, ResultSet rs) throws SQLException {
        double q1 = rs.getFloat("Quiz1");
        double q2 = rs.getFloat("Quiz2");
        double q3 = rs.getFloat("Quiz3");
        double q4 = rs.getFloat("Quiz4");
        double a1 = rs.getFloat("Assessment_01");
        double a2 = rs.getFloat("Assessment_02");
        double midP = rs.getFloat("Mid_Practical");
        double midT = rs.getFloat("Mid_Theory");
        double endP = rs.getFloat("End_Practical");
        double endT = rs.getFloat("End_Theory");

        double quizAvg = getBestTwoAvg(q1, q2, q3, q4);

        switch (courseCode) {
            case "ICT2113":
                return (quizAvg + midP + midT + endP + endT) / 6.0;
            case "ICT2122":
                return (quizAvg + midT + endT + a1) / 5.0;
            case "ICT2133":
                return (quizAvg + a1 + a2 + endP + endT) / 6.0;
            case "ICT2142":
                return (a1 + midP + endP) / 3.0;
            case "ICT2152":
                return (quizAvg + a1 + a2 + endT) / 5.0;
            default:
                return 0.0; // fallback
        }
    }

    // Round double to one decimal place
    private double roundToOneDecimal(double value) {
        DecimalFormat df = new DecimalFormat("#.#");
        return Double.parseDouble(df.format(value));
    }

    // Util: Get best two quizzes average
    private double getBestTwoAvg(double q1, double q2, double q3, double q4) {
        double[] quizzes = {q1, q2, q3, q4};
        java.util.Arrays.sort(quizzes); // ascending
        return (quizzes[2] + quizzes[3]) / 2.0;
    }

    // Util: Get letter grade
    private String getGrade(double mark) {
        if (mark >= 85) return "A+";
        else if (mark >= 75) return "A";
        else if (mark >= 70) return "A-";
        else if (mark >= 65) return "B+";
        else if (mark >= 60) return "B";
        else if (mark >= 55) return "B-";
        else if (mark >= 50) return "C+";
        else if (mark >= 45) return "C";
        else if (mark >= 40) return "C-";
        else return "F";
    }

    // Util: Get GPA value
    private double getGPAValue(double mark) {
        if (mark >= 85) return 4.0;
        else if (mark >= 75) return 4.0;
        else if (mark >= 70) return 3.7;
        else if (mark >= 65) return 3.3;
        else if (mark >= 60) return 3.0;
        else if (mark >= 55) return 2.7;
        else if (mark >= 50) return 2.3;
        else if (mark >= 45) return 2.0;
        else if (mark >= 40) return 1.7;
        else return 0.0;
    }

    public static void main(String[] args) {
        new ViewGPA2();
    }
}
