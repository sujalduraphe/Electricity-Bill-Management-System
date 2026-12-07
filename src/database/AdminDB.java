package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

// SQL for the admin table (login check)
public class AdminDB {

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
