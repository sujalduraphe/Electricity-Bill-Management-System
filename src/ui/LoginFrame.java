package ui;

import database.AdminDB;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

// First window: admin login
public class LoginFrame extends JFrame implements ActionListener {

    JTextField usernameField = new JTextField();
    JPasswordField passwordField = new JPasswordField();
    JButton loginBtn = new JButton("Login");

    AdminDB adminDB = new AdminDB();

    public LoginFrame() {
        setTitle("Electricity Bill System - Login");
        setSize(350, 230);
        setLayout(null);                 // we place each component ourselves
        setLocationRelativeTo(null);     // open in the centre of the screen
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel heading = new JLabel("Admin Login");
        heading.setBounds(130, 15, 150, 25);
        add(heading);

        JLabel userLabel = new JLabel("Username");
        userLabel.setBounds(40, 60, 80, 25);
        add(userLabel);
        usernameField.setBounds(130, 60, 160, 25);
        add(usernameField);

        JLabel passLabel = new JLabel("Password");
        passLabel.setBounds(40, 100, 80, 25);
        add(passLabel);
        passwordField.setBounds(130, 100, 160, 25);
        add(passwordField);

        loginBtn.setBounds(130, 145, 100, 30);
        add(loginBtn);

        loginBtn.addActionListener(this);
    }

    // Runs when the Login button is clicked
    public void actionPerformed(ActionEvent e) {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            if (adminDB.isValidLogin(username, password)) {
                DashboardFrame dashboard = new DashboardFrame();
                dashboard.setVisible(true);
                dispose();   // close the login window
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
}
