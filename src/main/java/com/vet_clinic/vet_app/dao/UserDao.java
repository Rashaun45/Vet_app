package com.vet_clinic.vet_app.dao;

import com.vet_clinic.vet_app.model.AppUser;
import java.sql.SQLException;

/** Reads and writes the app_user table (the people who can sign in). */
public interface UserDao {

    // INSERT - returns the generated user_id
    int createUser(AppUser user) throws SQLException;

    // SELECT with a condition (one row) - returns null when the username does not exist
    AppUser findByUsername(String username) throws SQLException;
}