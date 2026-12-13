package org.meetDotun;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UserUpdateDeleteDemo {

    // updating student info, fullname, and email only, using preparedStatement
    public int updateUserProfile(int userID, String newFullName, String newEmail) throws SQLException{
        String sql = """
                UPDATE users
                SET fullName = ?, email = ?
                WHERE id = ?
                """;

        try (Connection connect = DbConnectionTest.getConnection();
             PreparedStatement prepState = connect.prepareStatement(sql))
        {
            prepState.setString(1, newFullName.trim());
            prepState.setString(2, newEmail.trim().toLowerCase());
            prepState.setInt(3, userID);

            return prepState.executeUpdate();
        }
    }

    // deleting user by email only, using preparedStatement
    public int deleteUserEmail(String toBeDeletedEmail) throws SQLException{
        String sql = """
                DELETE FROM users WHERE email = ?;
                """;
        try (Connection connect = DbConnectionTest.getConnection();
             PreparedStatement prepState =  connect.prepareStatement(sql))
        {
            prepState.setString(1, toBeDeletedEmail);
            return prepState.executeUpdate();
        }
    }
}