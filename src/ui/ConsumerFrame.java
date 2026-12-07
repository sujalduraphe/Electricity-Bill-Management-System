package ui;

import database.ConsumerDB;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Consumer;

// Add, search, update and delete consumers
public class ConsumerFrame extends JFrame implements ActionListener {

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
        setTitle("Manage Consumers");
        setSize(1000, 450);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);   // closes only this window

        // Labels and text fields (left side)
        addLabel("Consumer ID", 20);
        idField.setBounds(130, 20, 180, 25);
        add(idField);

        addLabel("Name", 55);
        nameField.setBounds(130, 55, 180, 25);
        add(nameField);

        addLabel("Address", 90);
        addressField.setBounds(130, 90, 180, 25);
        add(addressField);

        addLabel("Phone", 125);
        phoneField.setBounds(130, 125, 180, 25);
        add(phoneField);

        addLabel("Meter No", 160);
        meterField.setBounds(130, 160, 180, 25);
        add(meterField);

        addLabel("Connection", 195);
        typeBox.setBounds(130, 195, 180, 25);
        add(typeBox);

        // Buttons
        addBtn.setBounds(20, 245, 140, 30);
        searchBtn.setBounds(170, 245, 140, 30);
        updateBtn.setBounds(20, 285, 140, 30);
        deleteBtn.setBounds(170, 285, 140, 30);
        clearBtn.setBounds(20, 325, 140, 30);
        showAllBtn.setBounds(170, 325, 140, 30);
        add(addBtn);
        add(searchBtn);
        add(updateBtn);
        add(deleteBtn);
        add(clearBtn);
        add(showAllBtn);

        addBtn.addActionListener(this);
        searchBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        clearBtn.addActionListener(this);
        showAllBtn.addActionListener(this);

        // Table (right side)
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(340, 20, 630, 370);
        add(scroll);

        JLabel note = new JLabel("To update or delete: type the Consumer ID and click Search first.");
        note.setBounds(20, 370, 320, 20);
        add(note);

        loadAllConsumers();
    }

    // Small helper so we don't repeat the same 3 lines for every label
    private void addLabel(String text, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(20, y, 100, 25);
        add(label);
    }

    // Runs when any button is clicked
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) {
            addConsumer();
        } else if (e.getSource() == searchBtn) {
            searchConsumer();
        } else if (e.getSource() == updateBtn) {
            updateConsumer();
        } else if (e.getSource() == deleteBtn) {
            deleteConsumer();
        } else if (e.getSource() == clearBtn) {
            clearForm();
        } else if (e.getSource() == showAllBtn) {
            loadAllConsumers();
        }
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
        if (!isFormValid()) {
            return;
        }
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

    // Finds a consumer by ID and fills the form with their details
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
        if (!isFormValid()) {
            return;
        }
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
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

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
