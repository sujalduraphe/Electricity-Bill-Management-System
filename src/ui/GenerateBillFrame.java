package ui;

import database.ConsumerDB;
import exception.InvalidReadingException;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.YearMonth;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import model.Bill;
import model.Consumer;
import service.BillService;

// Enter a meter reading and generate the bill
public class GenerateBillFrame extends JFrame implements ActionListener {

    JTextField consumerIdField = new JTextField();
    JTextField monthField = new JTextField(YearMonth.now().toString());   // current month, e.g. 2026-12
    JTextField readingField = new JTextField();
    JLabel consumerInfo = new JLabel("Enter Consumer ID and click Load");
    JButton loadBtn = new JButton("Load");
    JButton generateBtn = new JButton("Generate Bill");
    JTextArea billArea = new JTextArea();

    ConsumerDB consumerDB = new ConsumerDB();
    BillService billService = new BillService();

    public GenerateBillFrame() {
        setTitle("Generate Bill");
        setSize(850, 520);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel idLabel = new JLabel("Consumer ID");
        idLabel.setBounds(20, 20, 150, 25);
        add(idLabel);
        consumerIdField.setBounds(170, 20, 120, 25);
        add(consumerIdField);
        loadBtn.setBounds(300, 20, 80, 25);
        add(loadBtn);

        consumerInfo.setBounds(20, 55, 360, 25);
        add(consumerInfo);

        JLabel monthLabel = new JLabel("Month (YYYY-MM)");
        monthLabel.setBounds(20, 95, 150, 25);
        add(monthLabel);
        monthField.setBounds(170, 95, 120, 25);
        add(monthField);

        JLabel readingLabel = new JLabel("Current Reading");
        readingLabel.setBounds(20, 130, 150, 25);
        add(readingLabel);
        readingField.setBounds(170, 130, 120, 25);
        add(readingField);

        generateBtn.setBounds(170, 175, 150, 30);
        add(generateBtn);

        // Bill is shown here
        billArea.setEditable(false);
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(billArea);
        scroll.setBounds(400, 20, 420, 440);
        add(scroll);

        loadBtn.addActionListener(this);
        generateBtn.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loadBtn) {
            loadConsumer();
        } else if (e.getSource() == generateBtn) {
            generateBill();
        }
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
                        + " | Previous reading: " + c.getLastReading());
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

    // Builds the bill text shown on the right side
    private String makeBillText(Bill b, Consumer c) {
        String line = "----------------------------------------\n";
        String text = "";
        text = text + "========================================\n";
        text = text + "           ELECTRICITY BILL\n";
        text = text + "========================================\n";
        text = text + "Bill Month       : " + b.getBillMonth() + "\n";
        text = text + "Bill Date        : " + b.getBillDate() + "\n";
        text = text + "Due Date         : " + b.getDueDate() + "\n";
        text = text + line;
        text = text + "Consumer ID      : " + c.getConsumerId() + "\n";
        text = text + "Name             : " + c.getName() + "\n";
        text = text + "Address          : " + c.getAddress() + "\n";
        text = text + "Meter No         : " + c.getMeterNo() + "\n";
        text = text + "Connection Type  : " + c.getConnectionType() + "\n";
        text = text + line;
        text = text + "Previous Reading : " + b.getPrevReading() + "\n";
        text = text + "Current Reading  : " + b.getCurrReading() + "\n";
        text = text + "Units Consumed   : " + b.getUnits() + "\n";
        text = text + line;
        text = text + "Energy Charge    : Rs. " + b.getEnergyCharge() + "\n";
        text = text + "Fixed Charge     : Rs. " + b.getFixedCharge() + "\n";
        text = text + "Duty (16%)       : Rs. " + b.getDuty() + "\n";
        text = text + line;
        text = text + "TOTAL AMOUNT     : Rs. " + b.getAmount() + "\n";
        text = text + line;
        text = text + "Status           : " + b.getStatus() + "\n";
        text = text + "========================================\n";
        return text;
    }
}
