package edu.univ.erp.data;

import edu.univ.erp.util.DbUtil;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Connection manager for the main ERP database ONLY.
 */
public class ErpDbConnection {

    private static final String URL = DbUtil.getProperty("erp.db.url");
    private static final String USER = DbUtil.getProperty("erp.db.user");
    private static final String PASS = DbUtil.getProperty("erp.db.pass");

    /**
     * Gets a new connection to the university_erp_db.
     * @return A SQL Connection
     * @throws SQLException
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}