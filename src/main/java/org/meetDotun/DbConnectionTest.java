package org.meetDotun;

import io.github.cdimascio.dotenv.Dotenv;

import javax.script.AbstractScriptEngine;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnectionTest {
    private static final Dotenv dotenv = Dotenv.load();

    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=" + dotenv.get("DB_NAME") + ";encrypt=false;trustServerCertificate=true";
    private static final String USER = dotenv.get("DB_USER");
    private static final String PASSWORD = dotenv.get("DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL,USER, PASSWORD );
    }
}
