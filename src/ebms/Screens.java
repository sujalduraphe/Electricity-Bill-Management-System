package ebms;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// First window: admin login
class LoginFrame extends JFrame implements ActionListener {

    JTextField usernameField = new JTextField();
    JPasswordField passwordField = new JPasswordField();
    JButton loginBtn = new JButton("Login");
    AdminDB adminDB = new AdminDB();

    public LoginFrame() {
        setTitle("Electricity Bill System - Login");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 2, 5, 5));   // 3 rows, 2 columns
        add(new JLabel("Username")); add(usernameField);
        add(new JLabel("Password")); add(passwordField);
        add(new JLabel("")); add(loginBtn);
        loginBtn.addActionListener(this);
    }

    // Runs when the Login button is clicked
    public void actionPerformed(ActionEvent e) {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        try {
            if (adminDB.isValidLogin(username, password)) {
                new DashboardFrame().setVisible(true);
                dispose();   // close the login window
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
}

// Main menu: opens the other screens. Closing this window exits the app.
class DashboardFrame extends JFrame implements ActionListener {

    JButton consumersBtn = new JButton("Manage Consumers");
    JButton generateBtn = new JButton("Generate Bill");
    JButton viewBtn = new JButton("View Bills");

    public DashboardFrame() {
        setTitle("Electricity Bill System - Dashboard");
        setSize(300, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 1, 5, 5));   // 3 buttons, one below the other
        add(consumersBtn);
        add(generateBtn);
        add(viewBtn);
        consumersBtn.addActionListener(this);
        generateBtn.addActionListener(this);
        viewBtn.addActionListener(this);
    }

    // getSource() tells us which button was clicked
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == consumersBtn) new ConsumerFrame().setVisible(true);
        else if (e.getSource() == generateBtn) new GenerateBillFrame().setVisible(true);
        else if (e.getSource() == viewBtn) new ViewBillsFrame().setVisible(true);
    }
}

// Add, search, update and delete consumers
class ConsumerFrame extends JFrame implements ActionListener {

    JTextField idField = new JTextField();
    JTextField nameField = new JTextField();
    JTextField addressField = new JTextField();
    JTextField phoneField = new JTextField();
    JTextField meterField = new JTextField();
    String[] types = {"DOMESTIC", "COMMERCIAL"};
    JComboBox<String> typeBox = new JComboBox<String>(types);

    JButton addBtn = new JButton("Add");
    JButton searchBtn = new JButton("Search");
    JButton updateBtn = new JButton("Update");
    JButton deleteBtn = new JButton("Delete");
    JButton clearBtn = new JButton("Clear");
    JButton showAllBtn = new JButton("Show All");

    String[] columns = {"ID", "Name", "Address", "Phone", "Meter No", "Type", "Last Reading"};
    DefaultTableModel model = new DefaultTableModel(columns, 0);
    JTable table = new JTable(model);
    ConsumerDB consumerDB = new ConsumerDB();

    public ConsumerFrame() {
        setTitle("Manage Consumers - to update or delete, enter ID and click Search first");
        setSize(1000, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);   // closes only this window
        // Form on the left: 9 rows, 2 columns
        JPanel form = new JPanel(new GridLayout(9, 2, 5, 5));
        form.add(new JLabel("Consumer ID")); form.add(idField);
        form.add(new JLabel("Name")); form.add(nameField);
        form.add(new JLabel("Address")); form.add(addressField);
        form.add(new JLabel("Phone")); form.add(phoneField);
        form.add(new JLabel("Meter No")); form.add(meterField);
        form.add(new JLabel("Connection")); form.add(typeBox);
        JButton[] buttons = {addBtn, searchBtn, updateBtn, deleteBtn, clearBtn, showAllBtn};
        for (JButton b : buttons) {
            form.add(b);
            b.addActionListener(this);
        }

        add(form, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);   // table on the right
        loadAllConsumers();
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) addConsumer();
        else if (e.getSource() == searchBtn) searchConsumer();
        else if (e.getSource() == updateBtn) updateConsumer();
        else if (e.getSource() == deleteBtn) deleteConsumer();
        else if (e.getSource() == clearBtn) clearForm();
        else if (e.getSource() == showAllBtn) loadAllConsumers();
    }

    private void loadAllConsumers() {
        try {
            ArrayList<Consumer> list = consumerDB.getAllConsumers();
            model.setRowCount(0);   // clear the table
            for (Consumer c : list) {
                Object[] row = {c.getConsumerId(), c.getName(), c.getAddress(), c.getPhone(),
                                c.getMeterNo(), c.getConnectionType(), c.getLastReading()};
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void addConsumer() {
        if (!isFormValid()) return;
        try {
            Consumer c = new Consumer(nameField.getText(), addressField.getText(), phoneField.getText(),
                    meterField.getText(), typeBox.getSelectedItem().toString());
            consumerDB.addConsumer(c);
            JOptionPane.showMessageDialog(this, "Consumer added");
            clearForm();
            loadAllConsumers();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // Finds a consumer by ID and fills the form
    private void searchConsumer() {
        try {
            int id = Integer.parseInt(idField.getText());
            Consumer c = consumerDB.getConsumerById(id);
            if (c == null) {
                JOptionPane.showMessageDialog(this, "No consumer found with ID " + id);
            } else {
                nameField.setText(c.getName());
                addressField.setText(c.getAddress());
                phoneField.setText(c.getPhone());
                meterField.setText(c.getMeterNo());
                typeBox.setSelectedItem(c.getConnectionType());
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid Consumer ID (number)");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateConsumer() {
        if (!isFormValid()) return;
        try {
            int id = Integer.parseInt(idField.getText());
            Consumer c = new Consumer(id, nameField.getText(), addressField.getText(), phoneField.getText(),
                    meterField.getText(), typeBox.getSelectedItem().toString(), 0);
            consumerDB.updateConsumer(c);
            JOptionPane.showMessageDialog(this, "Consumer updated");
            loadAllConsumers();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid Consumer ID and click Search first");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteConsumer() {
        try {
            int id = Integer.parseInt(idField.getText());
            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete consumer " + id + "? Their bills will also be deleted.");
            if (choice != JOptionPane.YES_OPTION) return;
            consumerDB.deleteConsumer(id);
            JOptionPane.showMessageDialog(this, "Consumer deleted");
            clearForm();
            loadAllConsumers();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid Consumer ID (number)");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private boolean isFormValid() {
        if (nameField.getText().isEmpty() || addressField.getText().isEmpty() || meterField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, Address and Meter No are required");
            return false;
        }
        if (phoneField.getText().length() != 10) {
            JOptionPane.showMessageDialog(this, "Phone must be 10 digits");
            return false;
        }
        return true;
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        addressField.setText("");
        phoneField.setText("");
        meterField.setText("");
        typeBox.setSelectedIndex(0);
    }
}
