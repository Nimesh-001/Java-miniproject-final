import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.text.DecimalFormat;

public class ViewFinalGPA2 {
    private JPanel panel1;
    private JButton VIEWButton;
    private JTable table1;
    private JButton backButton;
    private JButton logoutButton;

    public ViewFinalGPA2() {
        JFrame frame = new JFrame("View Final GPA");
        frame.setContentPane(panel1);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 500);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);

        VIEWButton.addActionListener(e -> loadFinalGPA());

        logoutButton.addActionListener(e -> {
            frame.dispose();
            new form(); // Your login/home screen class
        });
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new GPA_GradeDashbord2();
            }
        });
    }

    private void loadFinalGPA() {
        DecimalFormat df = new DecimalFormat("#.##");
        String[] courseCodes = {"ICT2113", "ICT2122", "ICT2142", "ICT2152", "ICT2133"};
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Student", "Total GPA", "Total Credits", "SGPA", "CGPA"}, 0
        );

        try (Connection con = new Dbconnector().getConnection()) {
            for (int i = 1; i <= 25; i++) {
                String student = String.format("TG13%02d", i);
                double totalGPA = 0;
                double totalCredits = 0;

                for (String code : courseCodes) {
                    PreparedStatement ps = con.prepareStatement(
                            "SELECT m.*, cu.Credits FROM Marks m " +
                                    "JOIN Course_unit cu ON m.Course_code = cu.Course_code " +
                                    "WHERE m.Course_code = ? AND m.Student_Username = ?"
                    );
                    ps.setString(1, code);
                    ps.setString(2, student);
                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        double finalMark = calculateFinalMark(code, rs);
                        double gpa = getGPAValue(finalMark);
                        double credit = rs.getDouble("Credits");
                        totalGPA += gpa * credit;
                        totalCredits += credit;
                    }
                }

                if (totalCredits > 0) {
                    double sgpa = totalGPA / totalCredits;
                    model.addRow(new Object[]{
                            student,
                            df.format(totalGPA),
                            df.format(totalCredits),
                            df.format(sgpa),
                            df.format(sgpa) // CGPA = SGPA
                    });
                }
            }

            table1.setModel(model);

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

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
                return 0.0;
        }
    }

    private double getBestTwoAvg(double q1, double q2, double q3, double q4) {
        double[] quizzes = {q1, q2, q3, q4};
        java.util.Arrays.sort(quizzes);
        return (quizzes[2] + quizzes[3]) / 2.0;
    }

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
        new ViewFinalGPA2();
    }
}
