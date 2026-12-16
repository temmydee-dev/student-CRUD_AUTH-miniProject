package org.meetDotun;

import java.sql.*;
import java.util.Scanner;

public class UserRepository {

    /**
     *
     * @param fullName
     * @param email
     * @param passwordHash
     * @return
     * @throws SQLException
     */
//    CREATE: new user using PreparedStatement
    public int createUser (String fullName, String email, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users (fullName, email, passwordHash)      VALUES (?, ?, ?)        ";

        try(Connection connect  = DbConnectionTest.getConnection();
            PreparedStatement prepState = connect.prepareStatement(sql)) {
            prepState.setString(1, fullName.trim());
            prepState.setString(2, email.toLowerCase());
            prepState.setString(3, passwordHash);

            return prepState.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // READ: all user using ResultSet
    public void printAllUsers(){
        String sql = """
                SELECT id, fullName, email, isLogggedIn, lastLogin, createdAt
                FROM users
                ORDER BY id ASC
                """;

        try (Connection connect =  DbConnectionTest.getConnection();
            PreparedStatement prepState = connect
                    .prepareStatement(sql);
        ResultSet reSet = prepState.executeQuery())
        {
            // commented below are for inspecting columns
//            ResultSetMetaData meta = reSet.getMetaData();
//            int columncount = meta.getColumnCount();

//            System.out.println("\n----- Columns (" + columncount + ") ----");
//            for (int i = 1; i <=columncount; i++){
//                System.out.printf("%s. %s (%s)%n", i, meta.getColumnLabel(i), meta.getColumnType(i));
//            }

            System.out.println("\t\t\t\t\t\t\t\t\t\t\t\t\t---- Existing Student Records -----");
            boolean hasRows = false;
            while(reSet.next()){
                hasRows = true;
                int id = reSet.getInt("id");
                String fullName = reSet.getString("fullName");
                String email = reSet.getString("email");
                boolean isLogggedIn = reSet.getBoolean("isLogggedIn");
                Timestamp lastLogin = reSet.getTimestamp("lastLogin");
                Timestamp createdAt = reSet.getTimestamp("createdAt");

                System.out.printf("ID: %d | Full Name: %s | Email: %s | Logged in?: %s | Last Login?: %s | Created at: %s %n",
                        id, fullName, email, isLogggedIn, lastLogin != null ? lastLogin : "Never", createdAt );

                if (!hasRows) {
                    System.out.println("No users found.");
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            System.out.println("Error from printAllUsers");
        }
    }

    // BONUS: READ a specific user by email
    public void findUserByEmail(String email) throws SQLException{
        String sql = """
                SELECT id, fullName, email, isLogggedIn
                FROM users
                WHERE email = ?
                """;

        try (Connection connect = DbConnectionTest.getConnection();
            PreparedStatement prepState = connect.prepareStatement(sql)){
            prepState.setString(1, email.trim().toLowerCase());

            try (ResultSet reSet = prepState.executeQuery()){
                System.out.println("Fetching specific user..");
                Thread.sleep(2000);

                if (reSet.next()){
                    System.out.printf("Found -> ID: %d | Name: %s | Email: %s | is Logged?: %s %n",
                            reSet.getInt("id"),
                            reSet.getString("fullName"),
                            reSet.getString("email"),
                            reSet.getBoolean("isLogggedIn")
                    );
                }
                else {
                    System.out.println("No user found with the email: " + email);
                }
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
