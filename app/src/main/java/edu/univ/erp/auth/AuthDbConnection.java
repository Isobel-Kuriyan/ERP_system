package edu.univ.erp.auth;

import edu.univ.erp.util.DbUtil;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Connection manager for the AUTHENTICATION database ONLY.
 */
public class AuthDbConnection {

    private static final String URL = DbUtil.getProperty("auth.db.url");
    private static final String USER = DbUtil.getProperty("auth.db.user");
    private static final String PASS = DbUtil.getProperty("auth.db.pass");

    /**
     * Gets a new connection to the university_auth_db.
     * @return A SQL Connection
     * @throws SQLException
     */
    public static Connection getConnection() throws SQLException {
        // This line dynamically loads the MySQL driver you added in build.gradle
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}