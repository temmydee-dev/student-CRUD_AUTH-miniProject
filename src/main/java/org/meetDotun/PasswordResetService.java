package org.meetDotun;

import java.sql.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class PasswordResetService {
    // Reset tokens remain valid for 15 minutes from request time
    private static final int EXPIRY_MINTUES = 15;

    // PART 1: Generate a reset token + expiry and save them in SQL Server
    public String requestPasswordReset(String email) throws SQLException{
        // Normalize email to match how emails are stored in the users table
        String normalizedEmail = email.trim().toLowerCase();

        // Generate a random token string (in a real app, send this inside a reset link/email)
        String token = UUID.randomUUID().toString();

        // Compute expiration timestamp = current time + 15 minutes
        Timestamp expireAt = Timestamp.from(Instant.now().plus(EXPIRY_MINTUES, ChronoUnit.MINUTES));

        // 3 IN parameters (email, token, expiresAt) + 1 OUT parameter (@RowsUpdated)
        String sql = "{CALL sp_SetPasswordResetToken(?, ?, ?, ?)}";

        try (Connection connect = DbConnectionTest.getConnection()){
            // Use an explicit transaction for the update
            connect.setAutoCommit(false);
            try (CallableStatement callState =  connect.prepareCall(sql)){
                callState.setString(1, normalizedEmail);
                callState.setString(2, token);
                callState.setTimestamp(3, expireAt);

                // Register index 4 as an INTEGER output parameter before executing
                callState.registerOutParameter(4, Types.INTEGER);

                callState.execute();
                int rows = callState.getInt(4);

                connect.commit();

                if (rows > 0){
                    System.out.println("Reset token generated (expires in " + EXPIRY_MINTUES + " minutes): " + token);
                    return token;
                } else{
                    System.out.println("No account found for email: " + normalizedEmail);
                    return null;
                }
            } catch (SQLException e){
                // roll back, if any SQL error occurs
                connect.rollback();
                throw e;
            } finally {
                // restore auto-commit to default true
                connect.setAutoCommit(true);
            }
        }
    }

    // PART 2: Verify token + expiry, hash new password with BCrypt, and update the database
    public boolean resetPassword(String email, String token, String newPlainPassword) throws SQLException{
        // Reject blank tokens or blank new passwords early
        if (token == null || token.isBlank() || newPlainPassword == null || newPlainPassword.isBlank()){
            System.out.println("Invalid reset token or new password");
            return false;
        }

        String normalizedEmail = email.trim().toLowerCase();

        // hash the new password with BCrypt before sending to SQL server
        String newBcryptHash = PasswordHasher.hashPassword(newPlainPassword);

        // 3 IN parameters (email, token, newBcryptHash) + 1 OUT parameter (@ResetSuccess)
        String sql = "{CALL sp_CompletePasswordReset(?, ?, ?, ?)}";

        try(Connection connect = DbConnectionTest.getConnection()){
            connect.setAutoCommit(false);
            try (CallableStatement callState = connect.prepareCall(sql)){
                callState.setString(1, normalizedEmail);
                callState.setString(2, token.trim());
                callState.setString(3, newBcryptHash);

                // register index 4 as a BIT output parameter
                callState.registerOutParameter(4, Types.BIT);

                callState.execute();
                boolean success = callState.getBoolean(4);
                connect.commit();

                if (success){
                    System.out.println("Password reset successful for " + normalizedEmail + ".\nKindly log in with your new password.");
                } else {
                    System.out.println("Password reset failed: token is invalid or expired");
                }
                return success;
            } catch (SQLException e){
                connect.rollback();
                throw e;
            } finally {
                connect.setAutoCommit(true);
            }
        }
    }
}
