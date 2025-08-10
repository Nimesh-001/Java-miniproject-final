import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class View_Marks {

    public JPanel panal1;
    private JPanel panal2;
    private JButton backButton;
    private JComboBox<String> comboBox1; // Student ID
    private JComboBox<String> comboBox2; // Course Code
    private JButton viewButton;
    private JButton logoutButton;
    private JComboBox<String> comboBox3; // Course Code (for full table)
    private JButton viewButtonwhole;
    private JTable table1;
    private JComboBox<String> comboBox4; // Mark Type (CA Marks / Final Marks)
    private JButton GPAButton;

    public View_Marks() {
        JFrame frame = new JFrame("View Marks");
        frame.setContentPane(this.panal1);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setSize(1000, 500);
        frame.setVisible(true);

        // View full table for a course
        viewButtonwhole.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selectedCourse = (String) comboBox3.getSelectedItem();
                String selectedType = (String) comboBox4.getSelectedItem();

                try {
                    Dbconnector db = new Dbconnector();
                    try (Connection con = db.getConnection()) {
                        if (con == null) {
                            JOptionPane.showMessageDialog(null, "Failed to connect to the database.");
                            return;
                        }

                        String query = "SELECT * FROM Marks WHERE Course_code = ?";
                        PreparedStatement stmt = con.prepareStatement(query);
                        stmt.setString(1, selectedCourse);
                        ResultSet rs = stmt.executeQuery();

                        DefaultTableModel model;
                        if ("CA Marks".equals(selectedType)) {
                            model = new DefaultTableModel(new String[]{"Student ID", "CA Marks", "Eligible"}, 0);
                        } else if ("Final Marks".equals(selectedType)) {
                            model = new DefaultTableModel(new String[]{"Student ID", "Final Marks", "Grade"}, 0);
                        } else if ("GPA".equals(selectedType)) {
                            model = new DefaultTableModel(new String[]{"Student ID", "GPA"}, 0);
                        } else {
                            model = new DefaultTableModel(new String[]{"Student ID", "Invalid Selection"}, 0);
                        }

                        while (rs.next()) {
                            String sid = rs.getString("Student_Username");

                            float q1 = rs.getFloat("Quiz1");
                            float q2 = rs.getFloat("Quiz2");
                            float q3 = rs.getFloat("Quiz3");
                            float q4 = rs.getFloat("Quiz4");

                            float assess1 = rs.getFloat("Assessment_01");
                            float assess2 = rs.getFloat("Assessment_02");
                            float assessmentTotal = assess1 + assess2;

                            float midT = rs.getFloat("Mid_Theory");
                            float midP = rs.getFloat("Mid_Practical");
                            float endT = rs.getFloat("End_Theory");
                            float endP = rs.getFloat("End_Practical");

                            float quizTotal = calculateQuizMarks(selectedCourse, q1, q2, q3, q4);
                            float assessPart = (assessmentTotal / 100.0f) * 10;

                            float midPart, endPart;
                            if (selectedCourse.equals("ICT2113") || selectedCourse.equals("TCS2133")) {
                                midPart = ((midT + midP) / 200.0f) * 20;
                                endPart = ((endT + endP) / 200.0f) * 60;
                            } else {
                                midPart = ((midT + midP) / 100.0f) * 20;
                                endPart = ((endT + endP) / 100.0f) * 60;
                            }

                            float ca = quizTotal + assessPart + midPart;
                            float finalMark = ca + endPart;
                            float roundedCa = Math.round(ca * 100.0f) / 100.0f;
                            float roundedFinal = Math.round(finalMark * 100.0f) / 100.0f;

                            if ("CA Marks".equals(selectedType)) {
                                String eligibility = "Not Eligible";
                                if ((selectedCourse.equals("ICT2152") || selectedCourse.equals("ICT2113") || selectedCourse.equals("ICT2133")) && ca > 15) {
                                    eligibility = "Eligible";
                                } else if ((selectedCourse.equals("ICT2122") || selectedCourse.equals("ICT2142")) && ca > 20) {
                                    eligibility = "Eligible";
                                }
                                model.addRow(new Object[]{sid, roundedCa, eligibility});
                            } else if ("Final Marks".equals(selectedType)) {
                                String grade = calculateGrade(roundedFinal);
                                model.addRow(new Object[]{sid, roundedFinal, grade});
                            } else if ("GPA".equals(selectedType)) {
                                float gpa = calculateGPA(roundedFinal);
                                String roundedGpa = String.valueOf(Math.round(gpa * 100.0f) / 100.0f);
                                model.addRow(new Object[]{sid, roundedGpa});
                            }

                        }

                        table1.setModel(model);
                        table1.revalidate();
                        table1.repaint();

                        rs.close();
                        stmt.close();
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Error fetching marks: " + ex.getMessage());
                }
            }
        });


        // View single student marks
        viewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String studentId = (String) comboBox1.getSelectedItem();
                String courseCode = (String) comboBox2.getSelectedItem();
                String selectedType = (String) comboBox4.getSelectedItem();

                if (studentId == null || courseCode == null) {
                    JOptionPane.showMessageDialog(null, "Please select both Student and Course.");
                    return;
                }

                try {
                    Dbconnector db = new Dbconnector();
                    try (Connection con = db.getConnection()) {
                        if (con == null) {
                            JOptionPane.showMessageDialog(null, "Failed to connect to the database.");
                            return;
                        }

                        String sql = "SELECT * FROM Marks WHERE Student_Username = ? AND Course_code = ?";
                        PreparedStatement stmt = con.prepareStatement(sql);
                        stmt.setString(1, studentId);
                        stmt.setString(2, courseCode);
                        ResultSet rs = stmt.executeQuery();

                        DefaultTableModel model;
                        if ("CA Marks".equals(selectedType)) {
                            model = new DefaultTableModel(new String[]{"CA Marks", "Eligible"}, 0);
                        }else if ("Final Marks".equals(selectedType)) {
                                model = new DefaultTableModel(new String[]{"Final Marks", "Grade"}, 0);
                        } else if ("GPA".equals(selectedType)) {
                            model = new DefaultTableModel(new String[]{"GPA"}, 0);
                        } else {
                            model = new DefaultTableModel(new String[]{"Student ID", "Invalid Selection"}, 0);
                        }

                        if (rs.next()) {
                            float q1 = rs.getFloat("Quiz1");
                            float q2 = rs.getFloat("Quiz2");
                            float q3 = rs.getFloat("Quiz3");
                            float q4 = rs.getFloat("Quiz4");

                            float assess1 = rs.getFloat("Assessment_01");
                            float assess2 = rs.getFloat("Assessment_02");

                            float midT = rs.getFloat("Mid_Theory");
                            float midP = rs.getFloat("Mid_Practical");
                            float endT = rs.getFloat("End_Theory");
                            float endP = rs.getFloat("End_Practical");

                            float quizTotal = calculateQuizMarks(courseCode, q1, q2, q3, q4);
                            float assessPart = ((assess1 + assess2) / 100.0f) * 10;
                            float midPart = calculateMidtermMarks(courseCode, midT, midP);
                            float endPart = ((endT + endP) / (courseCode.equals("ICT2113") || courseCode.equals("TCS2133") ? 200.0f : 100.0f)) * 60;

                            float caMarks = quizTotal + assessPart + midPart;
                            float finalMarks = caMarks + endPart;

                            float roundedCA = Math.round(caMarks * 100.0f) / 100.0f;
                            float roundedFinal = Math.round(finalMarks * 100.0f) / 100.0f;

                            String eligibility = "Not Eligible";
                            if ((courseCode.equals("ICT2152") || courseCode.equals("ICT2113") || courseCode.equals("ICT2133")) && caMarks > 15) {
                                eligibility = "Eligible";
                            } else if ((courseCode.equals("ICT2122") || courseCode.equals("ICT2142")) && caMarks > 20) {
                                eligibility = "Eligible";
                            }

                            if ("CA Marks".equals(selectedType)) {
                                model.addRow(new Object[]{roundedCA, eligibility});
                            } else {
                                String grade = calculateGrade(roundedFinal);
                                model.addRow(new Object[]{roundedFinal, grade});
                            }

                            table1.setModel(model);
                        } else {
                            JOptionPane.showMessageDialog(null, "No data found for this student and course.");
                        }

                        rs.close();
                        stmt.close();
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Error retrieving marks: " + ex.getMessage());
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
        GPAButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new GPA_GradeDashbord2();
            }
        });
    }

    public static void main(String[] args) {

        new View_Marks();
    }

    private float calculateQuizMarks(String courseCode, float q1, float q2, float q3, float q4) {
        if (courseCode.equals("ICT2122") || courseCode.equals("ICT2142")) {
            float least = Math.min(Math.min(q1, q2), Math.min(q3, q4));
            return ((q1 + q2 + q3 + q4 - least) / 300.0f) * 10;
        } else {
            float least = Math.min(q1, Math.min(q2, q3));
            return ((q1 + q2 + q3 - least) / 200.0f) * 10;
        }
    }

    private float calculateMidtermMarks(String courseCode, float midT, float midP) {
        if (courseCode.equals("ICT2113") || courseCode.equals("TCS2133")) {
            return ((midT + midP) / 200.0f) * 20;
        } else {
            return ((midT + midP) / 100.0f) * 20;
        }
    }

    private String calculateGrade(float finalMark) {
        if (finalMark <= 100 && finalMark >= 85) {
            return "A+";
        } else if (finalMark < 85 && finalMark >= 75) {
            return "A";
        } else if (finalMark < 75 && finalMark >= 70) {
            return "A-";
        } else if (finalMark < 70 && finalMark >= 65) {
            return "B+";
        } else if (finalMark < 65 && finalMark >= 60) {
            return "B";
        } else if (finalMark < 60 && finalMark >= 55) {
            return "B-";
        } else if (finalMark < 55 && finalMark >= 50) {
            return "C+";
        } else if (finalMark < 50 && finalMark >= 45) {
            return "C";
        } else if (finalMark < 45 && finalMark >= 40) {
            return "C-";
        } else if (finalMark < 40 && finalMark >= 35) {
            return "D+";
        } else if (finalMark < 35 && finalMark >= 30) {
            return "D";
        } else {
            return "E";
        }
    }

    // Renamed to avoid conflict
    private float calculateGPAFromGrade(String grade) {
        switch (grade) {
            case "A+": case "A": return 4.00f;
            case "A-": return 3.70f;
            case "B+": return 3.30f;
            case "B": return 3.00f;
            case "B-": return 2.70f;
            case "C+": return 2.30f;
            case "C": return 2.00f;
            case "C-": return 1.70f;
            case "F": return 0.00f;
            default: return 0.00f;
        }
    }

    // Modified to handle float input
    private float calculateGPA(float finalMark) {
        String grade = calculateGrade(finalMark);
        return calculateGPAFromGrade(grade);
    }


}



