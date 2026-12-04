package com.vet_clinic.vet_app.dao.jdbc;

import com.vet_clinic.vet_app.config.DatabaseConnection;
import com.vet_clinic.vet_app.dao.UserDao;
import com.vet_clinic.vet_app.model.AppUser;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UserDAOJdbc implements UserDao {

    private static final Logger LOGGER = LogManager.getLogger(UserDAOJdbc.class);

    // INSERT - returns the generated user_id
    @Override
    public int createUser(AppUser user) throws SQLException {
        String sql = "INSERT INTO app_user (username, password_salt, password_hash) VALUES (?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordSalt());
            ps.setString(3, user.getPasswordHash());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : -1;
                LOGGER.info("{} succeeded, new id = {}", "createUser", id);
                return id;
            }
        }
    }

    // SELECT with a condition (one row)
    @Override
    public AppUser findByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, password_salt, password_hash FROM app_user WHERE username = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LOGGER.debug("{} found a user named {}", "findByUsername", username);
                    return new AppUser(rs.getInt("user_id"), rs.getString("username"),
                            rs.getString("password_salt"), rs.getString("password_hash"));
                }
                LOGGER.debug("{} found no user named {}", "findByUsername", username);
                return null;
            }
        }
    }
}