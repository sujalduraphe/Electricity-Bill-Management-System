package ebms;

import java.awt.*;
import java.awt.event.*;
import java.time.YearMonth;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Enter a meter reading and generate the bill
class GenerateBillFrame extends JFrame implements ActionListener {

    JTextField consumerIdField = new JTextField();
    JTextField monthField = new JTextField(YearMonth.now().toString());   // current month, e.g. 2026-12
    JTextField readingField = new JTextField();
    JLabel consumerInfo = new JLabel("Enter ID and click Load");
    JButton loadBtn = new JButton("Load");
    JButton generateBtn = new JButton("Generate Bill");
    JTextArea billArea = new JTextArea();

    ConsumerDB consumerDB = new ConsumerDB();
    BillService billService = new BillService();

    public GenerateBillFrame() {
        setTitle("Generate Bill");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        // Form on top: 3 rows, 4 columns
        JPanel form = new JPanel(new GridLayout(3, 4, 5, 5));
        form.add(new JLabel("Consumer ID")); form.add(consumerIdField);
        form.add(loadBtn);
        form.add(new JLabel(""));
        form.add(new JLabel("Month (YYYY-MM)")); form.add(monthField);
        form.add(new JLabel(""));
        form.add(new JLabel(""));
        form.add(new JLabel("Current Reading")); form.add(readingField);
        form.add(generateBtn);
        billArea.setEditable(false);
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(billArea), BorderLayout.CENTER);   // bill shown below
        add(consumerInfo, BorderLayout.SOUTH);   // consumer details at the bottom
        loadBtn.addActionListener(this);
        generateBtn.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loadBtn) loadConsumer();
        else if (e.getSource() == generateBtn) generateBill();
    }

    // Shows the consumer's name, type and previous reading
    private void loadConsumer() {
        try {
            int id = Integer.parseInt(consumerIdField.getText());
            Consumer c = consumerDB.getConsumerById(id);
            if (c == null) {
                consumerInfo.setText("Consumer " + id + " not found");
            } else {
                consumerInfo.setText(c.getName() + " | " + c.getConnectionType()
                        + " | Prev reading: " + c.getLastReading());
            }
        } catch (NumberFormatException ex) {
            consumerInfo.setText("Consumer ID must be a number");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void generateBill() {
        try {
            int consumerId = Integer.parseInt(consumerIdField.getText());
            int reading = Integer.parseInt(readingField.getText());
            String month = monthField.getText();
            Bill bill = billService.generateBill(consumerId, reading, month);
            Consumer c = consumerDB.getConsumerById(consumerId);
            billArea.setText(makeBillText(bill, c));
            JOptionPane.showMessageDialog(this, "Bill generated");
            readingField.setText("");
            loadConsumer();   // shows the updated previous reading
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Consumer ID and Current Reading must be numbers");
        } catch (InvalidReadingException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Reading", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // Builds the bill text
    private String makeBillText(Bill b, Consumer c) {
        String line = "----------------------------------------\n";
        String text = "           ELECTRICITY BILL\n" + line;
        text = text + "Bill Month       : " + b.getBillMonth() + "\n";
        text = text + "Bill Date        : " + b.getBillDate() + "\n";
        text = text + "Due Date         : " + b.getDueDate() + "\n" + line;
        text = text + "Consumer ID      : " + c.getConsumerId() + "\n";
        text = text + "Name             : " + c.getName() + "\n";
        text = text + "Address          : " + c.getAddress() + "\n";
        text = text + "Meter No         : " + c.getMeterNo() + "\n";
        text = text + "Connection Type  : " + c.getConnectionType() + "\n" + line;
        text = text + "Previous Reading : " + b.getPrevReading() + "\n";
        text = text + "Current Reading  : " + b.getCurrReading() + "\n";
        text = text + "Units Consumed   : " + b.getUnits() + "\n" + line;
        text = text + "Energy Charge    : Rs. " + b.getEnergyCharge() + "\n";
        text = text + "Fixed Charge     : Rs. " + b.getFixedCharge() + "\n";
        text = text + "Duty (16%)       : Rs. " + b.getDuty() + "\n" + line;
        text = text + "TOTAL AMOUNT     : Rs. " + b.getAmount() + "\n";
        text = text + "Status           : " + b.getStatus() + "\n";
        return text;
    }
}

// Shows bills and lets the admin mark a bill as paid
class ViewBillsFrame extends JFrame implements ActionListener {

    JTextField consumerIdField = new JTextField(8);
    JButton showBtn = new JButton("Show");
    JButton showAllBtn = new JButton("Show All");
    JTextField billIdField = new JTextField(8);
    JButton paidBtn = new JButton("Mark as Paid");

    String[] columns = {"Bill ID", "Consumer ID", "Month", "Prev", "Curr", "Units",
                        "Amount (Rs)", "Bill Date", "Due Date", "Status"};
    DefaultTableModel model = new DefaultTableModel(columns, 0);
    JTable table = new JTable(model);
    BillDB billDB = new BillDB();

    public ViewBillsFrame() {
        setTitle("View Bills");
        setSize(950, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        // All controls in one row on top (FlowLayout = left to right)
        JPanel top = new JPanel(new FlowLayout());
        top.add(new JLabel("Consumer ID")); top.add(consumerIdField);
        top.add(showBtn);
        top.add(showAllBtn);
        top.add(new JLabel("     Bill ID")); top.add(billIdField);
        top.add(paidBtn);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        showBtn.addActionListener(this);
        showAllBtn.addActionListener(this);
        paidBtn.addActionListener(this);
        loadAllBills();
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == showBtn) showConsumerBills();
        else if (e.getSource() == showAllBtn) loadAllBills();
        else if (e.getSource() == paidBtn) markAsPaid();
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
