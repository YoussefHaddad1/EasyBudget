package com.example.easybudget.ui.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.easybudget.data.database.AppDatabase;
import com.example.easybudget.data.entities.Expense;
import com.example.easybudget.data.repository.ExpenseRepository;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExpenseViewModel extends AndroidViewModel {
    private final ExpenseRepository expenseRepository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    
    private final MutableLiveData<List<Expense>> _expenses = new MutableLiveData<>();
    public LiveData<List<Expense>> expenses = _expenses;

    private final MutableLiveData<Double> _weeklyTotal = new MutableLiveData<>(0.0);
    public LiveData<Double> weeklyTotal = _weeklyTotal;

    private final MutableLiveData<BudgetStatus> _budgetStatus = new MutableLiveData<>(BudgetStatus.GREEN);
    public LiveData<BudgetStatus> budgetStatus = _budgetStatus;

    private final MutableLiveData<OperationState> _operationState = new MutableLiveData<>();
    public LiveData<OperationState> operationState = _operationState;

    private int currentUserId = 0;
    private final androidx.lifecycle.Observer<List<Expense>> expensesObserver = expenses -> {
        _expenses.setValue(expenses);
    };
    private final androidx.lifecycle.Observer<Double> weeklyTotalObserver = total -> {
        double amount = (total != null) ? total : 0.0;
        _weeklyTotal.setValue(amount);
        updateBudgetStatus(amount);
    };

    public ExpenseViewModel(Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        expenseRepository = new ExpenseRepository(database.expenseDao());
    }

    public void loadUserExpenses(int userId) {
        // Remove previous observer if userId changed
        if (currentUserId != userId && currentUserId != 0) {
            expenseRepository.getUserExpenses(currentUserId).removeObserver(expensesObserver);
        }
        currentUserId = userId;
        expenseRepository.getUserExpenses(userId).observeForever(expensesObserver);
    }

    public void loadWeeklyData(int userId) {
        // Remove previous observer if userId changed
        if (currentUserId != userId && currentUserId != 0) {
            expenseRepository.getWeeklyTotal(currentUserId).removeObserver(weeklyTotalObserver);
        }
        expenseRepository.getWeeklyTotal(userId).observeForever(total -> {
            android.util.Log.d("ExpenseViewModel", "Weekly total updated: " + total + " for userId: " + userId);
            double amount = (total != null) ? total : 0.0;
            _weeklyTotal.setValue(amount);
            updateBudgetStatus(amount);
        });
    }

    public void addExpense(int userId, String title, double amount, String category, long dateMillis) {
        executor.execute(() -> {
            try {
                expenseRepository.addExpense(userId, title, amount, category, dateMillis);
                _operationState.postValue(new OperationState.Success("Expense added successfully"));
                // Reload data to refresh the UI
                loadUserExpenses(userId);
                loadWeeklyData(userId);
            } catch (Exception e) {
                _operationState.postValue(new OperationState.Error(e.getMessage() != null ? e.getMessage() : "Failed to add expense"));
            }
        });
    }

    public void updateExpense(int expenseId, int userId, String title, double amount, String category, long dateMillis) {
        executor.execute(() -> {
            try {
                expenseRepository.updateExpense(expenseId, userId, title, amount, category, dateMillis);
                _operationState.postValue(new OperationState.Success("Expense updated successfully"));
                loadUserExpenses(userId);
                loadWeeklyData(userId);
            } catch (Exception e) {
                _operationState.postValue(new OperationState.Error(e.getMessage() != null ? e.getMessage() : "Failed to update expense"));
            }
        });
    }

    public void deleteExpense(Expense expense, int userId) {
        executor.execute(() -> {
            try {
                expenseRepository.deleteExpense(expense);
                _operationState.postValue(new OperationState.Success("Expense deleted successfully"));
                loadUserExpenses(userId);
                loadWeeklyData(userId);
            } catch (Exception e) {
                _operationState.postValue(new OperationState.Error(e.getMessage() != null ? e.getMessage() : "Failed to delete expense"));
            }
        });
    }

    private void updateBudgetStatus(double weeklySpent) {
        // Assuming budget limit is managed in Auth/User context
        // Status will be updated based on actual budget limit
        if (weeklySpent > 0 && weeklySpent <= 150.0 * 0.7) {
            _budgetStatus.setValue(BudgetStatus.GREEN);
        } else if (weeklySpent > 150.0 * 0.7 && weeklySpent <= 150.0 * 0.95) {
            _budgetStatus.setValue(BudgetStatus.ORANGE);
        } else {
            _budgetStatus.setValue(BudgetStatus.RED);
        }
    }

    public static abstract class OperationState {
        public static class Success extends OperationState {
            public final String message;
            public Success(String message) {
                this.message = message;
            }
        }

        public static class Error extends OperationState {
            public final String message;
            public Error(String message) {
                this.message = message;
            }
        }
    }

    public enum BudgetStatus {
        GREEN, ORANGE, RED
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}

