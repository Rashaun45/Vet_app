package com.vet_clinic.vet_app.model;

import java.io.Serial;
import java.io.Serializable;

/**
 * A person who can sign in to the application (one row of the app_user table).
 * The password is never stored: only a random salt and the SHA-256 hash of salt + password.
 */
public class AppUser implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int userId;
    private String username;
    private String passwordSalt;
    private String passwordHash;

    public AppUser() { }

    /** A new user that has not been saved yet (the database gives it an id). */
    public AppUser(String username, String passwordSalt, String passwordHash) {
        this.username = username;
        this.passwordSalt = passwordSalt;
        this.passwordHash = passwordHash;
    }

    /** A user read from the database. */
    public AppUser(int userId, String username, String passwordSalt, String passwordHash) {
        this(username, passwordSalt, passwordHash);
        this.userId = userId;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPasswordSalt() { return passwordSalt; }
    public String getPasswordHash() { return passwordHash; }

    @Override
    public String toString() {
        return "AppUser{userId=" + userId + ", username=" + username + "}";   // never print the hash
    }
}