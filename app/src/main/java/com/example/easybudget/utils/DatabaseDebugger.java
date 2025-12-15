package com.example.easybudget.utils;

import android.content.Context;
import android.util.Log;
import com.example.easybudget.data.database.AppDatabase;
import com.example.easybudget.data.entities.Expense;
import com.example.easybudget.data.entities.User;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DatabaseDebugger {
    private static final String TAG = "DatabaseDebugger";
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    public static void logAllUsers(Context context) {
        executor.execute(() -> {
            try {
                AppDatabase database = AppDatabase.getInstance(context);
                User user = database.userDao().getUserByIdSync(1);
                
                Log.d(TAG, "=== USERS TABLE ===");
                if (user != null) {
                    Log.d(TAG, "User ID: " + user.getId());
                    Log.d(TAG, "Username: " + user.getUsername());
                    Log.d(TAG, "Email: " + user.getEmail());
                    Log.d(TAG, "Budget Limit: " + user.getWeeklyBudgetLimit());
                    Log.d(TAG, "Created At: " + user.getCreatedAt());
                } else {
                    Log.d(TAG, "No users found");
                }
            } catch (Exception e) {
                Log.e(TAG, "Error loading users: " + e.getMessage());
            }
        });
    }

    public static void logAllExpenses(Context context, int userId) {
        executor.execute(() -> {
            try {
                AppDatabase database = AppDatabase.getInstance(context);
                List<Expense> expenses = database.expenseDao().getUserExpensesSync(userId);
                
                Log.d(TAG, "=== EXPENSES TABLE (User " + userId + ") ===");
                if (expenses.isEmpty()) {
                    Log.d(TAG, "No expenses found for user " + userId);
                } else {
                    Log.d(TAG, "Total expenses: " + expenses.size());
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
                    for (Expense expense : expenses) {
                        Log.d(TAG, "---");
                        Log.d(TAG, "Expense ID: " + expense.getId());
                        Log.d(TAG, "Title: " + expense.getTitle());
                        Log.d(TAG, "Amount: " + expense.getAmount() + " TND");
                        Log.d(TAG, "Category: " + expense.getCategory());
                        Log.d(TAG, "Date: " + dateFormat.format(new Date(expense.getDate())));
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error loading expenses: " + e.getMessage());
            }
        });
    }

    public static void logDatabaseStats(Context context) {
        executor.execute(() -> {
            try {
                AppDatabase database = AppDatabase.getInstance(context);
                Log.d(TAG, "=== DATABASE STATS ===");
                androidx.sqlite.db.SupportSQLiteDatabase db = database.getOpenHelper().getWritableDatabase();
                Log.d(TAG, "Database path: " + context.getDatabasePath("easybudget.db").getAbsolutePath());
                Log.d(TAG, "Database version: " + db.getVersion());
            } catch (Exception e) {
                Log.e(TAG, "Error getting stats: " + e.getMessage());
            }
        });
    }
}

