package com.example.easybudget.data.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import java.time.LocalDate;

@Entity(
    tableName = "expenses",
    foreignKeys = {
        @ForeignKey(
            entity = User.class,
            parentColumns = {"id"},
            childColumns = {"userId"},
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index(value = {"userId"})
    }
)
public class Expense {
    @PrimaryKey(autoGenerate = true)
    private int id = 0;
    private int userId;
    private String title;
    private double amount;
    private String category; // Nourriture, Transport, Loisir, Autre
    private long date; // Stored as milliseconds
    private long createdAt = System.currentTimeMillis();

    public Expense() {
    }

    @Ignore
    public Expense(int id, int userId, String title, double amount, String category, long date, long createdAt) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.createdAt = createdAt;
    }

    @Ignore
    public Expense(int userId, String title, double amount, String category, long date) {
        this.userId = userId;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.createdAt = System.currentTimeMillis();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDate getLocalDate() {
        return LocalDate.ofEpochDay(date / (24 * 60 * 60 * 1000));
    }
}

