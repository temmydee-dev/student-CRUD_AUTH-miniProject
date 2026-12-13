package org.meetDotun;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnectionTest {
    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=studentAuthDB;encrypt=false;trustServerCertificate=true";
    private static final String USER = "tutorAdmin";
    private static final String PASSWORD = "tutorAdmin001";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL,USER, PASSWORD );
    }
}
