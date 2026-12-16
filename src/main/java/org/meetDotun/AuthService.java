package org.meetDotun;

import java.sql.*;

public class AuthService {

    // Holds basic info for whichever user is currently signed in
    public static class Session{
        private final int userId;
        private final String fullName;
        private final String email;

        public Session(int userId, String fullName, String email){
            this.userId = userId;
            this.fullName = fullName;
            this.email = email;
        }

        public int getUserId() { return userId; }
        public String getFullName() { return fullName; }
        public String getEmail() { return email; }
    }

    // Null means no user is logged in; non-null means an active session exists
    private Session currentSession;

    public Session getCurrentSession(){
        return currentSession;
    }
    // LOGIN: Fetch user by email -> verify BCrypt hash -> mark user logged in via stored procedure
    public boolean login(String email, String plainPassword) throws SQLException {
        String sql = """
                SELECT id, fullName, passwordHash
                FROM users
                WHERE email = ?
                """;
        String normalizedEmail = email.trim().toLowerCase();

        try (Connection connect = DbConnectionTest.getConnection()){
            // -1 means "no user found yet", valid DB ids starts from 1
            int userId = -1;
            String fullName = null;
            String storedHash = null;

            // Step 1: Query by email to get ID, name, and stored BCrypt hash
            try (PreparedStatement prepState = connect.prepareStatement(sql)){
                prepState.setString(1, normalizedEmail);
                try (ResultSet reSet = prepState.executeQuery()){
                    if (reSet.next()){
                        userId = reSet.getInt("id");
                        fullName = reSet.getString("fullName");
                        storedHash = reSet.getString("passwordHash");
                    }
                }
            }
            // Step 2: Reject if email wasn't found (userId == -1) or password doesn't match hash
            if (userId == -1 || !PasswordHasher.verifyPassword(plainPassword, storedHash)){
                System.out.println("Login failed: Invalid email or password");
                return false;
            }

            // Step 3: Update is_logged_in and last_login inside a JDBC transaction
            connect.setAutoCommit(false);
            try (CallableStatement callState = connect.prepareCall("{CALL sp_MarkUserLoggedIn(?, ?)}")){
                callState.setInt(1, userId);
                callState.setString(2, "A console/JBDC login");
                callState.execute();

                connect.commit();
                // Save active session in memory after DB commit succeeds
                this.currentSession = new Session(userId, fullName, normalizedEmail);
                System.out.println("---------------");
                System.out.println("Login successful!\nWelcome, " + fullName + "!");
                System.out.println("---------------");
                return true;
            } catch (SQLException e){
                connect.rollback();
                throw e;
            } finally {
                connect.setAutoCommit(true);
            }
        }
    }

    // LOGOUT: Set is_logged_in = 0 in DB and clear the active session
    public boolean logout() throws SQLException {
        // No active user is signed in, so return false immediately
        if (currentSession == null) {
            System.out.println("No active user session to log out from.");
            return false;
        }

        int activeUserId = currentSession.getUserId();
        String sql = """
            UPDATE users
            SET islogggedIn = 0
            WHERE id = ?
            """;

        Connection conn = null;
        try {
            conn = DbConnectionTest.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, activeUserId);
                ps.executeUpdate();
            }

            conn.commit();
            System.out.println("Logged out user ID: " + activeUserId);

            // Clear in-memory session only after commit succeeds
            this.currentSession = null;
            return true;

        } catch (SQLException ex) {
            // Roll back if the update or commit fails, then rethrow so caller knows an SQL error occurred
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Rollback failed: " + rollbackEx.getMessage());
                }
            }
            throw ex;
        } finally {
            // Restore auto-commit and close the connection cleanly
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    System.err.println("Failed to close connection: " + closeEx.getMessage());
                }
            }
        }
    }
}
