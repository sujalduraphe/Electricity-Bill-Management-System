package ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;

// Main menu: opens the other screens. Closing this window exits the app.
public class DashboardFrame extends JFrame implements ActionListener {

    JButton consumersBtn = new JButton("Manage Consumers");
    JButton generateBtn = new JButton("Generate Bill");
    JButton viewBtn = new JButton("View Bills");

    public DashboardFrame() {
        setTitle("Electricity Bill System - Dashboard");
        setSize(400, 300);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel heading = new JLabel("Electricity Bill Management System");
        heading.setBounds(85, 20, 250, 25);
        add(heading);

        consumersBtn.setBounds(100, 70, 200, 35);
        generateBtn.setBounds(100, 120, 200, 35);
        viewBtn.setBounds(100, 170, 200, 35);
        add(consumersBtn);
        add(generateBtn);
        add(viewBtn);

        consumersBtn.addActionListener(this);
        generateBtn.addActionListener(this);
        viewBtn.addActionListener(this);
    }

    // Runs when any button is clicked. getSource() tells us which one.
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == consumersBtn) {
            new ConsumerFrame().setVisible(true);
        } else if (e.getSource() == generateBtn) {
            new GenerateBillFrame().setVisible(true);
        } else if (e.getSource() == viewBtn) {
            new ViewBillsFrame().setVisible(true);
        }
    }
}
