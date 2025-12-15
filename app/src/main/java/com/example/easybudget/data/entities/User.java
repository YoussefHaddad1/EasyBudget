package com.example.easybudget.data.entities;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import java.security.MessageDigest;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    private int id = 0;
    private String username;
    private String email;
    private String passwordHash;
    private double weeklyBudgetLimit = 150.0;
    private long createdAt = System.currentTimeMillis();

    public User() {
    }

    @Ignore
    public User(int id, String username, String email, String passwordHash, double weeklyBudgetLimit, long createdAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.weeklyBudgetLimit = weeklyBudgetLimit;
        this.createdAt = createdAt;
    }

    @Ignore
    public User(String username, String email, String passwordHash) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.weeklyBudgetLimit = 150.0;
        this.createdAt = System.currentTimeMillis();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public double getWeeklyBudgetLimit() {
        return weeklyBudgetLimit;
    }

    public void setWeeklyBudgetLimit(double weeklyBudgetLimit) {
        this.weeklyBudgetLimit = weeklyBudgetLimit;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public static String hashPassword(String password) {
        try {
            byte[] bytes = password.getBytes();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = digest.digest(bytes);
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    public boolean verifyPassword(String password) {
        return this.passwordHash.equals(hashPassword(password));
    }
}

