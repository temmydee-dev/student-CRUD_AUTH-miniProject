package org.meetDotun;

import at.favre.lib.crypto.bcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PasswordHasher {
    private static final int COST_FACTOR = 12;

    // method handling hashing of the password using bcrypt
    public static String hashPassword(String plainPassword){
        if (plainPassword == null || plainPassword.isEmpty()){
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return BCrypt.withDefaults().hashToString(COST_FACTOR, plainPassword.toCharArray());
    }

    // method handling verifying of the "hashed password" against the newly inserted password
    public static boolean verifyPassword(String plainPassword, String bcryptHash){
        if (plainPassword == null || bcryptHash == null || bcryptHash.isEmpty()){
            return false;
        }
        BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), bcryptHash);
        return result.verified;
    }

    // register new users and see the passwordhash work.
    public boolean register(String fullName, String email, String plainPassword) throws SQLException{
        String bcryptHash = PasswordHasher.hashPassword(plainPassword);

        String sql = """
                INSERT INTO users(
                fullName, email, passwordHash
                )
                VALUES (?, ?, ?)
                """;

        try (Connection connect = DbConnectionTest.getConnection();
             PreparedStatement prepState = connect.prepareStatement(sql)){
            prepState.setString(1, fullName.trim());
            prepState.setString(2, email.trim().toLowerCase());
            prepState.setString(3, bcryptHash);

            return prepState.executeUpdate() == 1;
        }
    }
}