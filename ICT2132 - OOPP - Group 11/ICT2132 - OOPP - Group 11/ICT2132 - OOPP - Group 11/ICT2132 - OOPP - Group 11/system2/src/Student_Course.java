import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;


public class Student_Course {
    public JPanel panal1;
    private JButton backButton;
    private JPanel panel2;
    private JButton DSAButton;
    private JButton EcommerceButton;
    private JButton OOPButton;
    private JButton OOADButton;
    private JButton OOPpracticumButton;
    private JButton logoutButton;

    public Student_Course() {
        JFrame frame = new JFrame("Student_Course");
        frame.setContentPane(this.panal1);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.setResizable(false);
        frame.setSize(1000, 700);

        DSAButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new ViewLectureMaterials("ICT2113");


            }
        });

        EcommerceButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Create Course_Details form
                frame.dispose();
                new ViewLectureMaterials("ICT2152");
            }
        });


        OOPButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new ViewLectureMaterials("ICT2122");
            }
        });
        OOADButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new ViewLectureMaterials("ICT2133");
            }
        });
        OOPpracticumButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new ViewLectureMaterials("ICT2142");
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

        new Student_Course();
    }
}
