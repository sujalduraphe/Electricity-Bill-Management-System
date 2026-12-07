package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import model.Consumer;

// All SQL for the consumers table
public class ConsumerDB {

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
