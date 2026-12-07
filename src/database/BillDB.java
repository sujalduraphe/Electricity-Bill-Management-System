package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import model.Bill;

// All SQL for the bills table
public class BillDB {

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
