package ui;

import database.BillDB;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Bill;

// Shows bills and lets the admin mark a bill as paid
public class ViewBillsFrame extends JFrame implements ActionListener {

    JTextField consumerIdField = new JTextField();
    JButton showBtn = new JButton("Show");
    JButton showAllBtn = new JButton("Show All");

    JTextField billIdField = new JTextField();
    JButton paidBtn = new JButton("Mark as Paid");

    String[] columns = {"Bill ID", "Consumer ID", "Month", "Prev", "Curr", "Units",
                        "Amount (Rs)", "Bill Date", "Due Date", "Status"};
    DefaultTableModel model = new DefaultTableModel(columns, 0);
    JTable table = new JTable(model);

    BillDB billDB = new BillDB();

    public ViewBillsFrame() {
        setTitle("View Bills");
        setSize(950, 470);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Top: show bills of one consumer
        JLabel idLabel = new JLabel("Consumer ID");
        idLabel.setBounds(20, 15, 90, 25);
        add(idLabel);
        consumerIdField.setBounds(110, 15, 100, 25);
        add(consumerIdField);
        showBtn.setBounds(220, 15, 80, 25);
        add(showBtn);
        showAllBtn.setBounds(310, 15, 100, 25);
        add(showAllBtn);

        // Middle: table of bills
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(20, 55, 900, 300);
        add(scroll);

        // Bottom: mark a bill as paid
        JLabel billLabel = new JLabel("Bill ID");
        billLabel.setBounds(20, 375, 60, 25);
        add(billLabel);
        billIdField.setBounds(80, 375, 100, 25);
        add(billIdField);
        paidBtn.setBounds(190, 375, 140, 25);
        add(paidBtn);

        showBtn.addActionListener(this);
        showAllBtn.addActionListener(this);
        paidBtn.addActionListener(this);

        loadAllBills();
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == showBtn) {
            showConsumerBills();
        } else if (e.getSource() == showAllBtn) {
            loadAllBills();
        } else if (e.getSource() == paidBtn) {
            markAsPaid();
        }
    }

    private void loadAllBills() {
        try {
            showInTable(billDB.getAllBills());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void showConsumerBills() {
        try {
            int id = Integer.parseInt(consumerIdField.getText());
            ArrayList<Bill> list = billDB.getBillsByConsumer(id);
            if (list.size() == 0) {
                JOptionPane.showMessageDialog(this, "No bills found for consumer " + id);
            }
            showInTable(list);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid Consumer ID (number)");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // Puts the bills into the table
    private void showInTable(ArrayList<Bill> list) {
        model.setRowCount(0);   // clear the table
        for (Bill b : list) {
            Object[] row = {b.getBillId(), b.getConsumerId(), b.getBillMonth(), b.getPrevReading(),
                            b.getCurrReading(), b.getUnits(), b.getAmount(), b.getBillDate(),
                            b.getDueDate(), b.getStatus()};
            model.addRow(row);
        }
    }

    private void markAsPaid() {
        try {
            int billId = Integer.parseInt(billIdField.getText());

            if (billDB.markAsPaid(billId)) {
                JOptionPane.showMessageDialog(this, "Bill " + billId + " marked as paid");
                billIdField.setText("");
                loadAllBills();
            } else {
                JOptionPane.showMessageDialog(this, "No bill found with ID " + billId);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid Bill ID (number)");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
