package com.example.easybudget.data.repository;

import android.util.Log;
import androidx.lifecycle.LiveData;
import com.example.easybudget.data.dao.ExpenseDao;
import com.example.easybudget.data.entities.Expense;
import java.util.Calendar;
import java.util.List;

public class ExpenseRepository {
    private final ExpenseDao expenseDao;

    public ExpenseRepository(ExpenseDao expenseDao) {
        this.expenseDao = expenseDao;
    }

    public Expense addExpense(int userId, String title, double amount, String category, long date) throws Exception {
        try {
            Expense expense = new Expense(userId, title, amount, category, date);
            long expenseId = expenseDao.insertExpense(expense);
            expense.setId((int) expenseId);
            return expense;
        } catch (Exception e) {
            throw new Exception("Failed to add expense", e);
        }
    }

    public Expense updateExpense(int expenseId, int userId, String title, double amount, String category, long date) throws Exception {
        try {
            Expense expense = new Expense(expenseId, userId, title, amount, category, date, System.currentTimeMillis());
            expenseDao.updateExpense(expense);
            return expense;
        } catch (Exception e) {
            throw new Exception("Failed to update expense", e);
        }
    }

    public void deleteExpense(Expense expense) throws Exception {
        try {
            expenseDao.deleteExpense(expense);
        } catch (Exception e) {
            throw new Exception("Failed to delete expense", e);
        }
    }

    public LiveData<List<Expense>> getUserExpenses(int userId) {
        return expenseDao.getUserExpenses(userId);
    }

    public LiveData<List<Expense>> getWeeklyExpenses(int userId) {
        long[] weekRange = getWeekRange();
        return expenseDao.getWeeklyExpenses(userId, weekRange[0], weekRange[1]);
    }

    public LiveData<Double> getWeeklyTotal(int userId) {
        long[] weekRange = getWeekRange();
        Log.d("ExpenseRepository", "Getting weekly total for userId: " + userId + ", weekStart: " + weekRange[0] + ", weekEnd: " + weekRange[1]);
        return expenseDao.getWeeklyTotal(userId, weekRange[0], weekRange[1]);
    }

    private long[] getWeekRange() {
        Calendar calendar = Calendar.getInstance();
        int currentDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        
        // Calculate days to subtract to get to Monday (Calendar.MONDAY = 2)
        // If today is Sunday (1), we need to go back 6 days
        // If today is Monday (2), we need to go back 0 days
        // If today is Tuesday (3), we need to go back 1 day, etc.
        int daysToSubtract = (currentDayOfWeek == Calendar.SUNDAY) ? 6 : (currentDayOfWeek - Calendar.MONDAY);
        
        // Find the start of the week (Monday at 00:00:00)
        calendar.add(Calendar.DAY_OF_MONTH, -daysToSubtract);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long startMillis = calendar.getTimeInMillis();
        
        // Find the end of the week (Sunday at 23:59:59.999)
        calendar.add(Calendar.DAY_OF_MONTH, 6);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        long endMillis = calendar.getTimeInMillis();

        return new long[]{startMillis, endMillis};
    }
}

