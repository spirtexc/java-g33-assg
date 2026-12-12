/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg.StudentForms;
import javax.swing.*;

import g33_assg.*;

import java.awt.*;

/**
 *
 * @author DELL
 */
public class StudentMain {
    private final String fullName, id;
    LoadTables tables = new LoadTables();
    private Users.User currentUser;
    public static void main(String args[])
    {
        
    }
    
    public StudentMain(Users.User user) {
        this.currentUser = user;
        this.fullName = user.getFullName();
        this.id = user.getUserId();

        JFrame mainFrame = new JFrame("Student Dashboard");
        mainFrame.setSize(500, 500);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setLocationRelativeTo(null);
        
        StudentBookClass sbc = new StudentBookClass(fullName, id);
        StudentPayment sp = new StudentPayment(fullName, id);
        StudentInstructorRating sir = new StudentInstructorRating(fullName, id);
        
        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Booking", sbc.getContentPane());
        tab.addTab("Payment", sp.getContentPane());
        tab.addTab("Rating", sir.getContentPane());
        
        tab.addChangeListener(e -> {
            if (tab.getSelectedComponent() == sp.getContentPane()) 
            {
                try 
                {
                    sp.setTableModel(tables.loadPayment("All", id));
                    sp.loadAvailablePayments();
                } 
                catch (java.io.IOException ex) 
                {
                    JOptionPane.showMessageDialog(
                        mainFrame,
                        ex.getMessage(),
                        "Could not refresh payments",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });
        
        BorderLayout bl = new BorderLayout();
        JPanel header = new JPanel(bl);
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 14, 12));

        JLabel welcomeLabel = new JLabel("Welcome Back");
        header.add(welcomeLabel, bl.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JPanel headerRight2 = new JPanel(new GridLayout(2,1,0,4));
        JLabel lblName = new JLabel("Name: " + fullName);
        JLabel lblId = new JLabel("ID: " + id);
        JButton btnLogout = new JButton("Logout");
        JButton btnProfile = new JButton("Profile");

        headerRight2.add(lblName);
        headerRight2.add(lblId);
        headerRight.add(headerRight2);
        headerRight.add(btnProfile);
        headerRight.add(btnLogout);
        header.add(headerRight, BorderLayout.EAST);
        
        JPanel root = new JPanel(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(tab, BorderLayout.CENTER);
        mainFrame.setContentPane(root);
        mainFrame.setVisible(true);
        
        btnLogout.addActionListener(e -> 
        {
            new g33_assg.login().setVisible(true);
            mainFrame.dispose();
        });

        btnProfile.addActionListener(e ->
        {
            new Manager(currentUser).openProfile();
        });
    }
}
