package com.example.easybudget.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.example.easybudget.data.entities.Expense;
import java.util.List;

@Dao
public interface ExpenseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertExpense(Expense expense);

    @Update
    void updateExpense(Expense expense);

    @Delete
    void deleteExpense(Expense expense);

    @Query("SELECT * FROM expenses WHERE id = :expenseId LIMIT 1")
    LiveData<Expense> getExpenseById(int expenseId);

    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY date DESC")
    LiveData<List<Expense>> getUserExpenses(int userId);

    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY date DESC")
    List<Expense> getUserExpensesSync(int userId);

    @Query("SELECT * FROM expenses " +
           "WHERE userId = :userId " +
           "AND date >= :weekStartMillis " +
           "AND date < :weekEndMillis " +
           "ORDER BY date DESC")
    LiveData<List<Expense>> getWeeklyExpenses(int userId, long weekStartMillis, long weekEndMillis);

    @Query("SELECT SUM(amount) FROM expenses " +
           "WHERE userId = :userId " +
           "AND date >= :weekStartMillis " +
           "AND date < :weekEndMillis")
    LiveData<Double> getWeeklyTotal(int userId, long weekStartMillis, long weekEndMillis);

    @Query("DELETE FROM expenses WHERE userId = :userId")
    void deleteAllUserExpenses(int userId);
}

