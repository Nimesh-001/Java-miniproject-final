import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ToDashbord {
    private JPanel panel1;
    private JButton logoutButton;
    private JButton attendenceButton1;
    private JButton medicalButton1;
    private JButton noticeButton1;
    private JButton timetableButton1;
    private JPanel panal2;
    private JLabel profilePicLabel;
    private JButton editProfileButton;
    private JLabel toUsernameLabel;

    public ToDashbord() {
        JFrame frame = new JFrame("ToDashbord");
        frame.setContentPane(this.panel1);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setSize(1000,500);

        loadprofileimage();

        attendenceButton1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new TO_Attendance();


            }
        });
        medicalButton1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new TO_Medical();


            }
        });
        noticeButton1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                //new TOViewNotice();
                new TOViewNotice();


            }
        });
        timetableButton1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                //new TOViewTimetable();
                new TOViewTimetable();

            }
        });


        editProfileButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new EditTOProfile();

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


    public void loadprofileimage(){
        Dbconnector dbc = new Dbconnector();
        Connection con = dbc.getConnection();

        String sql= "SELECT Profile_Pic_Path,First_Name FROM USER WHERE Username='TO0001'";
        try {
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            if(rs.next()){
                String path = rs.getString("Profile_Pic_Path");
                String first_name = rs.getString("First_Name");
                toUsernameLabel.setText("WELCOME "+first_name);

                if(path!=null && !path.isEmpty()){
                    ImageIcon image = new ImageIcon(path);
                    Image img = image.getImage().getScaledInstance(200,200,Image.SCALE_SMOOTH);
                    profilePicLabel.setIcon(new ImageIcon(img));

                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "error loading image:"+e.getMessage());
        }
    }

    public static void main(String[] args) {
        new ToDashbord();

    }
}
