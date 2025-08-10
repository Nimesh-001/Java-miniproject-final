import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class TO_Attendance_ADD {
    public JPanel panel1;
    private JTextField textField1;  // Course Code
    private JTextField textField2;  // Student Username
    private JComboBox<String> comboBox1;  // Session Type (T, P, TP)
    private JTextField textField4;  // Session Date
    private JComboBox<String> comboBoxStatus;  // Status (Present, Absent)
    private JComboBox<String> comboBoxTOID;    // TO Username (TO0001 - TO0004)
    private JTextField textField7;  // Medical ID
    private JTextArea textArea1;
    private JButton addButton;
    private JButton Back;
    private JTable table1;
    private JLabel Course_code;
    private JLabel StudentID;
    private JLabel Session_Type;
    private JLabel Session_Date;
    private JLabel Status;
    private JLabel To_ID;
    private JLabel Medical_Id;
    private JScrollPane scrollPane1;

    private DefaultTableModel tableModel;

    public TO_Attendance_ADD() {

        JFrame frame = new JFrame("TO_Attendance_ADD");
        frame.setContentPane(this.panel1);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setSize(1000, 500);

        // Initialize comboBox1 (Session Type)
        comboBox1.addItem("T");
        comboBox1.addItem("P");
        comboBox1.addItem("TP");
        comboBox1.setSelectedIndex(-1);

        // Initialize Status comboBox
        comboBoxStatus.addItem("Present");
        comboBoxStatus.addItem("Absent");
        comboBoxStatus.setSelectedIndex(-1);

        // Initialize TO ID comboBox
        comboBoxTOID.addItem("TO0001");
        comboBoxTOID.addItem("TO0002");
        comboBoxTOID.addItem("TO0003");
        comboBoxTOID.addItem("TO0004");
        comboBoxTOID.setSelectedIndex(-1);

        // Initialize table model
        tableModel = new DefaultTableModel(
                new String[]{"Course_code", "Student_Username", "Session_Type", "Session_date", "Status", "TO_Username", "Medical_id"},
                0
        );
        table1.setModel(tableModel);

        // Improve table appearance
        table1.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table1.setRowHeight(25);
        table1.getColumnModel().getColumn(0).setPreferredWidth(120);
        table1.getColumnModel().getColumn(1).setPreferredWidth(150);
        table1.getColumnModel().getColumn(2).setPreferredWidth(120);
        table1.getColumnModel().getColumn(3).setPreferredWidth(120);
        table1.getColumnModel().getColumn(4).setPreferredWidth(100);
        table1.getColumnModel().getColumn(5).setPreferredWidth(130);
        table1.getColumnModel().getColumn(6).setPreferredWidth(120);

        // Add Button Action
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String courseCode = textField1.getText().trim();
                String studentId = textField2.getText().trim();
                String sessionType = (String) comboBox1.getSelectedItem();
                String sessionDate = textField4.getText().trim();
                String status = (String) comboBoxStatus.getSelectedItem();
                String toId = (String) comboBoxTOID.getSelectedItem();
                String medicalId = textField7.getText().trim();

                if (courseCode.isEmpty() || studentId.isEmpty() || sessionType == null || sessionDate.isEmpty()) {
                    textArea1.setText("Course Code, Student Username, Session Type, and Session Date are required.");
                    return;
                }

                Dbconnector db = new Dbconnector();
                Connection con = db.getConnection();

                String query = "INSERT INTO Attendance (Course_code, Student_Username, Session_Type, Session_date, Status, TO_Username, Medical_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(query)) {
                    ps.setString(1, courseCode);
                    ps.setString(2, studentId);
                    ps.setString(3, sessionType);
                    ps.setString(4, sessionDate);
                    ps.setString(5, status);
                    ps.setString(6, toId);
                    ps.setString(7, medicalId.isEmpty() ? null : medicalId);

                    int rowsAffected = ps.executeUpdate();

                    if (rowsAffected > 0) {
                        textArea1.setText("Data inserted successfully!");
                        textField1.setText("");
                        textField2.setText("");
                        comboBox1.setSelectedIndex(-1);
                        textField4.setText("");
                        comboBoxStatus.setSelectedIndex(-1);
                        comboBoxTOID.setSelectedIndex(-1);
                        textField7.setText("");

                        tableModel.addRow(new Object[]{
                                courseCode, studentId, sessionType, sessionDate, status, toId, medicalId
                        });
                    } else {
                        textArea1.setText("Insertion failed.");
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    textArea1.setText("Database error: " + ex.getMessage());
                } finally {
                    try {
                        if (con != null && !con.isClosed()) {
                            con.close();
                        }
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
            }
        });

        // Back Button Action
        Back.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new TO_Attendance();  // Make sure this class exists
            }
        });
    }

    public static void main(String[] args) {
        new TO_Attendance_ADD();
    }
}
