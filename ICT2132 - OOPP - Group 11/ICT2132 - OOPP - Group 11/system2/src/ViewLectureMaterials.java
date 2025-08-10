import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.util.Vector;

public class ViewLectureMaterials {
    private JPanel panel1;
    private JTable table1;
    private JButton viewLectureMaterialsButton;
    private JButton backButton;
    private JButton downloadButton;
    private JComboBox<String> comboBox1;

    // Updated constructor with default course parameter
    public ViewLectureMaterials(String defaultCourse) {

        JFrame frame = new JFrame("View Lecture Materials");
        frame.setContentPane(this.panel1);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.setResizable(false);
        frame.setSize(1000, 500);

        // Add items to the comboBox
        comboBox1.addItem("ICT2113");
        comboBox1.addItem("ICT2122");
        comboBox1.addItem("ICT2142");
        comboBox1.addItem("ICT2152");
        comboBox1.addItem("ICT2133");

        // Set the selected item to the passed default course
        comboBox1.setSelectedItem(defaultCourse);

        viewLectureMaterialsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadLectureMaterials();
            }
        });

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new Student_Course();
            }
        });
        downloadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table1.getSelectedRow();
                if (selectedRow != -1) {
                    // Get the file path from the table (column index 4)
                    String rawPath = (String) table1.getValueAt(selectedRow, 4);

                    // Convert backslashes to slashes
                    String relativePath = rawPath.replace("\\", "/");

                    // Optional: Define the base directory where the files are actually stored
                    String basePath = "C:/Users/LENOVO/Desktop/ICT2132 - OOPP - Group 11/system2/";

                    // Combine to make full absolute path
                    String fullPath = basePath + relativePath;

                    File sourceFile = new File(fullPath);
                    if (!sourceFile.exists()) {
                        JOptionPane.showMessageDialog(null, "File does not exist:\n" + fullPath, "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // Ask user where to save the file
                    JFileChooser fileChooser = new JFileChooser();
                    fileChooser.setSelectedFile(new File(sourceFile.getName()));
                    int userSelection = fileChooser.showSaveDialog(null);

                    if (userSelection == JFileChooser.APPROVE_OPTION) {
                        File destinationFile = fileChooser.getSelectedFile();

                        try {
                            // Copy the file using Files.copy
                            Files.copy(sourceFile.toPath(), destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                            JOptionPane.showMessageDialog(null, "File downloaded successfully to:\n" + destinationFile.getAbsolutePath());
                        } catch (IOException ex) {
                            ex.printStackTrace();
                            JOptionPane.showMessageDialog(null, "Error downloading file:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Please select a row first.", "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

    }

    private void loadLectureMaterials() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            Dbconnector dbc = new Dbconnector();
            conn = dbc.getConnection();

            if (conn != null) {
                String selectedCourse = (String) comboBox1.getSelectedItem(); // Get selected course code
                String query = "SELECT * FROM lecturematerials WHERE Course_Code = ?";

                pstmt = conn.prepareStatement(query);
                pstmt.setString(1, selectedCourse);
                rs = pstmt.executeQuery();

                DefaultTableModel model = new DefaultTableModel();
                model.addColumn("Material ID");
                model.addColumn("Course Code");
                model.addColumn("Title");
                model.addColumn("Description");
                model.addColumn("File Path");
                model.addColumn("Uploaded Date");

                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    row.add(String.valueOf(rs.getInt("Material_ID")));
                    row.add(rs.getString("Course_Code"));
                    row.add(rs.getString("Title"));
                    row.add(rs.getString("Description"));
                    row.add(rs.getString("File_Path"));
                    row.add(rs.getString("Uploaded_Date"));
                    model.addRow(row);
                }

                table1.setModel(model);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading materials from database.");
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Default constructor for regular instantiation
    public ViewLectureMaterials() {
        this("ICT2113"); // Default course
    }

    public static void main(String[] args) {
        new ViewLectureMaterials();
    }
}
