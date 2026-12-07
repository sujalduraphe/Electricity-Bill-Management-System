package ebms;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// Opens a connection to the XAMPP MySQL database
class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/electricity_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";   // XAMPP default: empty password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

// SQL for the admin table (login check)
class AdminDB {

    public boolean isValidLogin(String username, String password) throws Exception {
        Connection con = DBConnection.getConnection();

        String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, username);
        ps.setString(2, password);

        ResultSet rs = ps.executeQuery();
        boolean found = rs.next();   // true if a matching row exists

        con.close();
        return found;
    }
}

// All SQL for the consumers table
class ConsumerDB {

    public void addConsumer(Consumer c) throws Exception {
        Connection con = DBConnection.getConnection();

        String sql = "INSERT INTO consumers (name, address, phone, meter_no, connection_type) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, c.getName());
        ps.setString(2, c.getAddress());
        ps.setString(3, c.getPhone());
        ps.setString(4, c.getMeterNo());
        ps.setString(5, c.getConnectionType());
        ps.executeUpdate();

        con.close();
    }

    public ArrayList<Consumer> getAllConsumers() throws Exception {
        Connection con = DBConnection.getConnection();

        String sql = "SELECT * FROM consumers ORDER BY consumer_id";
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        ArrayList<Consumer> list = new ArrayList<Consumer>();
        while (rs.next()) {
            Consumer c = new Consumer(
                    rs.getInt("consumer_id"),
                    rs.getString("name"),
                    rs.getString("address"),
                    rs.getString("phone"),
                    rs.getString("meter_no"),
                    rs.getString("connection_type"),
                    rs.getInt("last_reading"));
            list.add(c);
        }

        con.close();
        return list;
    }

    // Returns the consumer, or null if the ID does not exist
    public Consumer getConsumerById(int id) throws Exception {
        Connection con = DBConnection.getConnection();

        String sql = "SELECT * FROM consumers WHERE consumer_id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();

        Consumer c = null;
        if (rs.next()) {
            c = new Consumer(
                    rs.getInt("consumer_id"),
                    rs.getString("name"),
                    rs.getString("address"),
                    rs.getString("phone"),
                    rs.getString("meter_no"),
                    rs.getString("connection_type"),
                    rs.getInt("last_reading"));
        }

        con.close();
        return c;
    }

    public void updateConsumer(Consumer c) throws Exception {
        Connection con = DBConnection.getConnection();

        String sql = "UPDATE consumers SET name = ?, address = ?, phone = ?, meter_no = ?, connection_type = ? WHERE consumer_id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, c.getName());
        ps.setString(2, c.getAddress());
        ps.setString(3, c.getPhone());
        ps.setString(4, c.getMeterNo());
        ps.setString(5, c.getConnectionType());
        ps.setInt(6, c.getConsumerId());
        ps.executeUpdate();

        con.close();
    }

    // Deleting a consumer also deletes their bills (ON DELETE CASCADE in the table)
    public void deleteConsumer(int id) throws Exception {
        Connection con = DBConnection.getConnection();

        String sql = "DELETE FROM consumers WHERE consumer_id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        ps.executeUpdate();

        con.close();
    }

    public void updateLastReading(int id, int reading) throws Exception {
        Connection con = DBConnection.getConnection();

        String sql = "UPDATE consumers SET last_reading = ? WHERE consumer_id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, reading);
        ps.setInt(2, id);
        ps.executeUpdate();

        con.close();
    }
}

// All SQL for the bills table
class BillDB {

    public void addBill(Bill b) throws Exception {
        Connection con = DBConnection.getConnection();

        String sql = "INSERT INTO bills (consumer_id, bill_month, prev_reading, curr_reading, units, amount, bill_date, due_date, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, b.getConsumerId());
        ps.setString(2, b.getBillMonth());
        ps.setInt(3, b.getPrevReading());
        ps.setInt(4, b.getCurrReading());
        ps.setInt(5, b.getUnits());
        ps.setDouble(6, b.getAmount());
        ps.setString(7, b.getBillDate());
        ps.setString(8, b.getDueDate());
        ps.setString(9, b.getStatus());
        ps.executeUpdate();

        con.close();
    }

    public ArrayList<Bill> getAllBills() throws Exception {
        Connection con = DBConnection.getConnection();

        String sql = "SELECT * FROM bills ORDER BY bill_id DESC";
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        ArrayList<Bill> list = new ArrayList<Bill>();
        while (rs.next()) {
            list.add(makeBill(rs));
        }

        con.close();
        return list;
    }

    public ArrayList<Bill> getBillsByConsumer(int consumerId) throws Exception {
        Connection con = DBConnection.getConnection();

        String sql = "SELECT * FROM bills WHERE consumer_id = ? ORDER BY bill_id DESC";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, consumerId);
        ResultSet rs = ps.executeQuery();

        ArrayList<Bill> list = new ArrayList<Bill>();
        while (rs.next()) {
            list.add(makeBill(rs));
        }

        con.close();
        return list;
    }

    // Checks if a bill already exists for this consumer and month
    public boolean billExists(int consumerId, String month) throws Exception {
        Connection con = DBConnection.getConnection();

        String sql = "SELECT * FROM bills WHERE consumer_id = ? AND bill_month = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, consumerId);
        ps.setString(2, month);
        ResultSet rs = ps.executeQuery();
        boolean found = rs.next();

        con.close();
        return found;
    }

    // Returns true if the bill was found and updated
    public boolean markAsPaid(int billId) throws Exception {
        Connection con = DBConnection.getConnection();

        String sql = "UPDATE bills SET status = 'PAID' WHERE bill_id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, billId);
        int rows = ps.executeUpdate();   // number of rows changed

        con.close();
        return rows > 0;
    }

    // Converts one database row into a Bill object
    private Bill makeBill(ResultSet rs) throws Exception {
        return new Bill(
                rs.getInt("bill_id"),
                rs.getInt("consumer_id"),
                rs.getString("bill_month"),
                rs.getInt("prev_reading"),
                rs.getInt("curr_reading"),
                rs.getInt("units"),
                rs.getDouble("amount"),
                rs.getString("bill_date"),
                rs.getString("due_date"),
                rs.getString("status"));
    }
}
