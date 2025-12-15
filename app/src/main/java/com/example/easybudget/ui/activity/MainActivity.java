package com.example.easybudget.ui.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.easybudget.R;
import com.example.easybudget.data.entities.Expense;
import com.example.easybudget.databinding.ActivityMainBinding;
import com.example.easybudget.databinding.DialogBudgetBinding;
import com.example.easybudget.databinding.DialogExpenseBinding;
import com.example.easybudget.ui.adapter.ExpenseAdapter;
import com.example.easybudget.ui.viewmodel.AuthViewModel;
import com.example.easybudget.ui.viewmodel.ExpenseViewModel;
import com.example.easybudget.utils.BudgetAdvisor;
import com.example.easybudget.utils.CategoryManager;
import com.example.easybudget.utils.SharedPreferencesHelper;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private ExpenseViewModel expenseViewModel;
    private AuthViewModel authViewModel;
    private ExpenseAdapter expenseAdapter;
    private int currentUserId = 0;
    private Integer editingExpenseId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            Log.d("MainActivity", "onCreate - starting");
            binding = ActivityMainBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());
            Log.d("MainActivity", "onCreate - layout set");

            currentUserId = getIntent().getIntExtra("userId", 0);
            Log.d("MainActivity", "onCreate - currentUserId: " + currentUserId);
            
            expenseViewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);
            Log.d("MainActivity", "onCreate - expenseViewModel created");
            
            authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
            Log.d("MainActivity", "onCreate - authViewModel created");
            
            // Load the user by ID to fetch budget from database
            if (currentUserId > 0) {
                authViewModel.loadUserById(currentUserId);
                Log.d("MainActivity", "onCreate - loading user from database");
            }

            setupRecyclerView();
            setupObservers();
            setupListeners();
            loadData();
            Log.d("MainActivity", "onCreate - complete");
        } catch (Exception e) {
            Log.e("MainActivity", "onCreate error", e);
            throw e;
        }
    }

    private void setupRecyclerView() {
        expenseAdapter = new ExpenseAdapter(
            expense -> showExpenseDialog(expense),
            expense -> confirmDeleteExpense(expense)
        );
        binding.expensesList.setLayoutManager(new LinearLayoutManager(this));
        binding.expensesList.setAdapter(expenseAdapter);
    }

    private void setupObservers() {
        // Observe current user to sync budget from database
        authViewModel.currentUser.observe(this, user -> {
            if (user != null) {
                Log.d("MainActivity", "Current user updated: " + user.getUsername() + ", budget: " + user.getWeeklyBudgetLimit());
                // Sync the budget from the user's database record to SharedPreferences
                SharedPreferencesHelper.updateWeeklyBudget(this, user.getWeeklyBudgetLimit());
                binding.budgetLimit.setText(user.getWeeklyBudgetLimit() + " TND");
            }
        });
        
        expenseViewModel.expenses.observe(this, expenses -> {
            expenseAdapter.submitList(expenses);
            binding.emptyMessage.setVisibility(expenses.isEmpty() ? View.VISIBLE : View.GONE);
            
            // Update statistics
            updateStatistics(expenses);
        });

        expenseViewModel.weeklyTotal.observe(this, total -> {
            double amount = (total != null) ? total : 0.0;
            binding.spentAmount.setText(String.format(Locale.getDefault(), "%.2f TND", amount));
            updateBudgetStatus(amount);
        });

        expenseViewModel.budgetStatus.observe(this, status -> {
            updateBudgetIndicatorColor(status);
        });

        expenseViewModel.operationState.observe(this, state -> {
            if (state instanceof ExpenseViewModel.OperationState.Success) {
                Snackbar.make(binding.getRoot(), ((ExpenseViewModel.OperationState.Success) state).message, Snackbar.LENGTH_SHORT).show();
            } else if (state instanceof ExpenseViewModel.OperationState.Error) {
                Snackbar.make(binding.getRoot(), ((ExpenseViewModel.OperationState.Error) state).message, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void updateStatistics(List<Expense> expenses) {
        try {
            // Count
            binding.expensesCount.setText(String.valueOf(expenses.size()));
            
            // Average
            double average = !expenses.isEmpty() ?
                expenses.stream().mapToDouble(Expense::getAmount).sum() / expenses.size() : 0.0;
            binding.averageAmount.setText(String.format(Locale.getDefault(), "%.2f TND", average));
            
            // Remaining and percentage
            double totalSpent = expenses.stream().mapToDouble(Expense::getAmount).sum();
            double budget = SharedPreferencesHelper.getWeeklyBudget(this);
            double remaining = budget - totalSpent;
            int percentage = (budget > 0) ? (int) ((totalSpent / budget) * 100) : 0;
            
            binding.remainingAmount.setText(String.format(Locale.getDefault(), "%.2f TND", remaining));
            binding.percentageText.setText(percentage + "%");
            
            // Update remaining amount color
            int remainingColor;
            if (remaining < 0) {
                remainingColor = R.color.budget_red; // Over budget
            } else if (remaining < budget * 0.25) {
                remainingColor = R.color.budget_orange; // Less than 25% remaining
            } else {
                remainingColor = R.color.budget_green; // Safe
            }
            binding.remainingAmount.setTextColor(ContextCompat.getColor(this, remainingColor));
            
            // Calculate time-based statistics
            updateTimeBasedStatistics(expenses);
            
            // Update category breakdown
            updateCategoryBreakdown(expenses);
            
            // Update budget advice
            BudgetAdvisor.BudgetAdvice advice = BudgetAdvisor.getAdvice(totalSpent, budget, expenses, percentage);
            String adviceTitle;
            int adviceTitleColor;
            if (advice.severity == BudgetAdvisor.Severity.ALERT) {
                adviceTitle = "⚠️ Alert";
                adviceTitleColor = R.color.budget_red;
            } else if (advice.severity == BudgetAdvisor.Severity.WARNING) {
                adviceTitle = "⚡ Warning";
                adviceTitleColor = R.color.budget_orange;
            } else {
                adviceTitle = "💡 Tip";
                adviceTitleColor = R.color.primary_light;
            }
            binding.adviceTitle.setText(adviceTitle);
            binding.adviceTitle.setTextColor(ContextCompat.getColor(this, adviceTitleColor));
            binding.adviceMessage.setText(advice.message);
            binding.adviceSuggestion.setText(advice.suggestion);
            
            Log.d("MainActivity", String.format(Locale.getDefault(), "Statistics updated: count=%d, avg=%.2f, spent=%.2f, remaining=%.2f", expenses.size(), average, totalSpent, remaining));
        } catch (Exception e) {
            Log.e("MainActivity", "Error updating statistics", e);
        }
    }

    private void updateTimeBasedStatistics(List<Expense> expenses) {
        try {
            Calendar calendar = Calendar.getInstance();
            long now = System.currentTimeMillis();
            
            // Today's spending
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            long todayStart = calendar.getTimeInMillis();
            
            double todaySpending = expenses.stream()
                .filter(e -> e.getDate() >= todayStart && e.getDate() <= now)
                .mapToDouble(Expense::getAmount)
                .sum();
            binding.todaySpending.setText(String.format(Locale.getDefault(), "%.2f TND", todaySpending));
            
            // This week's spending
            long weekStart = getWeekStartMillis();
            long weekEnd = getWeekEndMillis();
            double weekSpending = expenses.stream()
                .filter(e -> e.getDate() >= weekStart && e.getDate() <= weekEnd)
                .mapToDouble(Expense::getAmount)
                .sum();
            binding.weekSpending.setText(String.format(Locale.getDefault(), "%.2f TND", weekSpending));
            
            // This month's spending
            calendar.set(Calendar.DAY_OF_MONTH, 1);
            long monthStart = calendar.getTimeInMillis();
            
            double monthSpending = expenses.stream()
                .filter(e -> e.getDate() >= monthStart && e.getDate() <= now)
                .mapToDouble(Expense::getAmount)
                .sum();
            binding.monthSpending.setText(String.format(Locale.getDefault(), "%.2f TND", monthSpending));
            
            Log.d("MainActivity", String.format(Locale.getDefault(), "Time stats - Today: %.2f, Week: %.2f, Month: %.2f", todaySpending, weekSpending, monthSpending));
        } catch (Exception e) {
            Log.e("MainActivity", "Error updating time-based statistics", e);
        }
    }

    private void updateCategoryBreakdown(List<Expense> expenses) {
        try {
            ViewGroup container = binding.categoryBreakdownContainer;
            container.removeAllViews();
            
            if (expenses.isEmpty()) {
                TextView emptyView = new TextView(this);
                emptyView.setText("No expenses yet. Add some to see category breakdown!");
                emptyView.setTextSize(12f);
                emptyView.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
                emptyView.setPadding(0, dpToPx(8), 0, 0);
                container.addView(emptyView);
                return;
            }
            
            // Calculate spending by category
            Map<String, Double> categoryTotals = expenses.stream()
                .collect(Collectors.groupingBy(
                    Expense::getCategory,
                    Collectors.summingDouble(Expense::getAmount)
                ));
            
            List<Map.Entry<String, Double>> sortedCategories = categoryTotals.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .collect(Collectors.toList());
            
            double totalSpending = expenses.stream().mapToDouble(Expense::getAmount).sum();
            
            // Category icons and colors
            Map<String, CategoryInfo> categoryInfo = new HashMap<>();
            categoryInfo.put("Nourriture", new CategoryInfo("🍔", R.color.budget_orange));
            categoryInfo.put("Transport", new CategoryInfo("🚗", R.color.primary));
            categoryInfo.put("Loisir", new CategoryInfo("🎮", R.color.secondary));
            categoryInfo.put("Autre", new CategoryInfo("📦", R.color.text_secondary));
            
            for (Map.Entry<String, Double> entry : sortedCategories) {
                String category = entry.getKey();
                double amount = entry.getValue();
                int percentage = (totalSpending > 0) ? (int) ((amount / totalSpending) * 100) : 0;
                CategoryInfo info = categoryInfo.getOrDefault(category, new CategoryInfo("📦", R.color.text_secondary));
                
                MaterialCardView categoryCard = createCategoryCard(category, info.icon, amount, percentage, info.colorRes);
                container.addView(categoryCard);
            }
        } catch (Exception e) {
            Log.e("MainActivity", "Error updating category breakdown", e);
        }
    }

    private static class CategoryInfo {
        final String icon;
        final int colorRes;
        CategoryInfo(String icon, int colorRes) {
            this.icon = icon;
            this.colorRes = colorRes;
        }
    }

    private MaterialCardView createCategoryCard(String category, String icon, double amount, int percentage, int colorRes) {
        MaterialCardView card = new MaterialCardView(this);
        ViewGroup.MarginLayoutParams cardParams = new ViewGroup.MarginLayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cardParams.bottomMargin = dpToPx(8);
        card.setLayoutParams(cardParams);
        card.setRadius(dpToPx(12));
        card.setCardElevation(0f);
        card.setStrokeWidth(dpToPx(1));
        card.setStrokeColor(ContextCompat.getColor(this, R.color.text_tertiary));
        
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        layout.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
        
        // Icon and category name
        LinearLayout leftLayout = new LinearLayout(this);
        leftLayout.setOrientation(LinearLayout.HORIZONTAL);
        leftLayout.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        leftLayout.setLayoutParams(leftParams);
        
        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(20f);
        iconView.setPadding(0, 0, dpToPx(8), 0);
        
        TextView categoryView = new TextView(this);
        categoryView.setText(category);
        categoryView.setTextSize(14f);
        categoryView.setTypeface(null, android.graphics.Typeface.BOLD);
        categoryView.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        
        leftLayout.addView(iconView);
        leftLayout.addView(categoryView);
        
        // Amount and percentage
        LinearLayout rightLayout = new LinearLayout(this);
        rightLayout.setOrientation(LinearLayout.VERTICAL);
        rightLayout.setGravity(Gravity.END);
        
        TextView amountView = new TextView(this);
        amountView.setText(String.format(Locale.getDefault(), "%.2f TND", amount));
        amountView.setTextSize(14f);
        amountView.setTypeface(null, android.graphics.Typeface.BOLD);
        amountView.setTextColor(ContextCompat.getColor(this, colorRes));
        
        TextView percentageView = new TextView(this);
        percentageView.setText(percentage + "%");
        percentageView.setTextSize(11f);
        percentageView.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        percentageView.setPadding(0, dpToPx(2), 0, 0);
        
        rightLayout.addView(amountView);
        rightLayout.addView(percentageView);
        
        layout.addView(leftLayout);
        layout.addView(rightLayout);
        card.addView(layout);
        
        return card;
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }

    private long getWeekStartMillis() {
        Calendar calendar = Calendar.getInstance();
        int currentDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        int daysToSubtract = (currentDayOfWeek == Calendar.SUNDAY) ? 6 : (currentDayOfWeek - Calendar.MONDAY);
        calendar.add(Calendar.DAY_OF_MONTH, -daysToSubtract);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private long getWeekEndMillis() {
        Calendar calendar = Calendar.getInstance();
        long weekStart = getWeekStartMillis();
        calendar.setTimeInMillis(weekStart);
        calendar.add(Calendar.DAY_OF_MONTH, 6);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTimeInMillis();
    }

    private void setupListeners() {
        binding.addButton.setOnClickListener(v -> showExpenseDialog(null));

        // Settings button in header
        binding.settingsButton.setOnClickListener(v -> {
            Log.d("MainActivity", "Settings button clicked");
            showBudgetDialog();
        });

        // Edit button in Budget Status card
        binding.editBudgetButton.setOnClickListener(v -> {
            Log.d("MainActivity", "Edit budget button clicked");
            showBudgetDialog();
        });

        binding.logoutButton.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    SharedPreferencesHelper.clearCurrentUser(this);
                    authViewModel.logout();
                    startActivity(new Intent(this, AuthActivity.class));
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
        });
    }

    private void loadData() {
        Log.d("MainActivity", "loadData - currentUserId: " + currentUserId);
        
        if (currentUserId == 0) {
            Log.w("MainActivity", "⚠️ loadData - currentUserId is 0, trying SharedPreferences");
            int savedUserId = SharedPreferencesHelper.getCurrentUserId(this);
            if (savedUserId > 0) {
                currentUserId = savedUserId;
                Log.d("MainActivity", "loadData - restored userId from SharedPreferences: " + currentUserId);
            } else {
                Log.e("MainActivity", "❌ loadData - no userId found, cannot load data");
                binding.emptyMessage.setText("Error: User not found");
                binding.emptyMessage.setVisibility(View.VISIBLE);
                return;
            }
        }
        
        double budget = SharedPreferencesHelper.getWeeklyBudget(this);
        Log.d("MainActivity", "loadData - budget: " + budget);
        binding.budgetLimit.setText(budget + " TND");
        
        Log.d("MainActivity", "loadData - loading expenses for userId: " + currentUserId);
        expenseViewModel.loadUserExpenses(currentUserId);
        expenseViewModel.loadWeeklyData(currentUserId);
    }

    private void showExpenseDialog(Expense expense) {
        try {
            Log.d("MainActivity", "🔵 showExpenseDialog started");
            boolean isEditing = expense != null;
            editingExpenseId = expense != null ? expense.getId() : null;
            
            DialogExpenseBinding dialogBinding = DialogExpenseBinding.inflate(getLayoutInflater());
            Log.d("MainActivity", "Dialog binding inflated");
            
            if (isEditing && expense != null) {
                dialogBinding.dialogTitle.setText("Edit Expense");
                dialogBinding.titleInput.setText(expense.getTitle());
                dialogBinding.amountInput.setText(String.valueOf(expense.getAmount()));
                dialogBinding.categoryInput.setText(expense.getCategory());
                
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                dialogBinding.dateInput.setText(dateFormat.format(new Date(expense.getDate())));
            } else {
                dialogBinding.dialogTitle.setText("Add Expense");
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                dialogBinding.dateInput.setText(dateFormat.format(new Date()));
            }

            Log.d("MainActivity", "Setting up category and date pickers");
            setupCategorySpinner(dialogBinding);
            setupDatePicker(dialogBinding);

            Log.d("MainActivity", "Creating AlertDialog");
            AlertDialog alertDialog = new AlertDialog.Builder(this)
                .setView(dialogBinding.getRoot())
                .setCancelable(false)
                .create();

            // Make dialog wider to ensure buttons are clickable
            alertDialog.show();
            if (alertDialog.getWindow() != null) {
                alertDialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
                    ViewGroup.LayoutParams.WRAP_CONTENT
                );
            }

            Log.d("MainActivity", "Attaching save button listener");
            dialogBinding.saveButton.setOnClickListener(v -> {
                Log.d("MainActivity", "🔴 Save button clicked!");
                try {
                    if (saveExpense(dialogBinding, isEditing, expense)) {
                        Log.d("MainActivity", "✅ Expense saved successfully, closing dialog");
                        alertDialog.dismiss();
                    } else {
                        Log.w("MainActivity", "⚠️ Failed to save expense");
                    }
                } catch (Exception e) {
                    Log.e("MainActivity", "❌ Error in save button click", e);
                }
            });

            Log.d("MainActivity", "Attaching cancel button listener");
            dialogBinding.cancelButton.setOnClickListener(v -> {
                Log.d("MainActivity", "Cancel button clicked");
                alertDialog.dismiss();
            });
            
            Log.d("MainActivity", "✅ Dialog setup complete");
        } catch (Exception e) {
            Log.e("MainActivity", "❌ Error in showExpenseDialog", e);
        }
    }

    private void setupCategorySpinner(DialogExpenseBinding dialogBinding) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, CategoryManager.CATEGORIES);
        dialogBinding.categoryInput.setAdapter(adapter);
    }

    private void setupDatePicker(DialogExpenseBinding dialogBinding) {
        dialogBinding.dateInput.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
                Calendar selectedCalendar = Calendar.getInstance();
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay);
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                dialogBinding.dateInput.setText(dateFormat.format(selectedCalendar.getTime()));
            }, year, month, day).show();
        });
    }

    private boolean saveExpense(DialogExpenseBinding dialogBinding, boolean isEditing, Expense expense) {
        String title = dialogBinding.titleInput.getText().toString().trim();
        String amountStr = dialogBinding.amountInput.getText().toString().trim();
        String category = dialogBinding.categoryInput.getText().toString();
        String dateStr = dialogBinding.dateInput.getText().toString();

        if (title.isEmpty() || amountStr.isEmpty() || category.isEmpty() || dateStr.isEmpty()) {
            Log.w("MainActivity", "Empty fields");
            Snackbar.make(binding.getRoot(), "Please fill all fields", Snackbar.LENGTH_SHORT).show();
            return false;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (Exception e) {
            Log.e("MainActivity", "Invalid amount: " + amountStr, e);
            Snackbar.make(binding.getRoot(), "Invalid amount", Snackbar.LENGTH_SHORT).show();
            return false;
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        long date;
        try {
            Date parsedDate = dateFormat.parse(dateStr);
            date = parsedDate != null ? parsedDate.getTime() : System.currentTimeMillis();
            Log.d("MainActivity", "Parsed date: " + dateStr + " -> " + date + " (" + new Date(date) + ")");
        } catch (Exception e) {
            Log.e("MainActivity", "Invalid date: " + dateStr, e);
            Snackbar.make(binding.getRoot(), "Invalid date", Snackbar.LENGTH_SHORT).show();
            return false;
        }

        Log.d("MainActivity", "Saving expense: title=" + title + ", amount=" + amount + ", category=" + category + ", date=" + date + ", userId=" + currentUserId);
        if (isEditing && expense != null) {
            expenseViewModel.updateExpense(expense.getId(), currentUserId, title, amount, category, date);
        } else {
            expenseViewModel.addExpense(currentUserId, title, amount, category, date);
        }
        return true;
    }

    private void confirmDeleteExpense(Expense expense) {
        new MaterialAlertDialogBuilder(this)
            .setTitle("Delete Expense")
            .setMessage("Are you sure you want to delete this expense?")
            .setPositiveButton("Yes", (dialog, which) -> {
                expenseViewModel.deleteExpense(expense, currentUserId);
            })
            .setNegativeButton("No", null)
            .show();
    }

    private void showBudgetDialog() {
        try {
            Log.d("MainActivity", "showBudgetDialog - starting");
            DialogBudgetBinding dialogBinding = DialogBudgetBinding.inflate(getLayoutInflater());
            double currentBudget = SharedPreferencesHelper.getWeeklyBudget(this);
            dialogBinding.budgetInput.setText(String.valueOf(currentBudget));
            Log.d("MainActivity", "showBudgetDialog - current budget: " + currentBudget);

            AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogBinding.getRoot())
                .setCancelable(true)
                .create();

            // Make dialog wider to ensure buttons are clickable
            dialog.show();
            if (dialog.getWindow() != null) {
                dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
                    ViewGroup.LayoutParams.WRAP_CONTENT
                );
            }
            Log.d("MainActivity", "showBudgetDialog - dialog shown");

            // Set click listeners before showing dialog
            dialogBinding.saveButton.setOnClickListener(v -> {
                Log.d("MainActivity", "Budget dialog - Save button clicked");
                try {
                    String budgetStr = dialogBinding.budgetInput.getText().toString().trim();
                    Log.d("MainActivity", "Budget input string: '" + budgetStr + "'");
                    
                    if (budgetStr.isEmpty()) {
                        Log.w("MainActivity", "Budget input is empty");
                        Snackbar.make(dialogBinding.getRoot(), "Please enter a budget amount", Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    
                    double budget;
                    try {
                        budget = Double.parseDouble(budgetStr);
                    } catch (Exception e) {
                        Log.e("MainActivity", "Invalid budget amount: " + budgetStr, e);
                        Snackbar.make(dialogBinding.getRoot(), "Invalid budget amount", Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (budget <= 0) {
                        Log.w("MainActivity", "Budget must be greater than 0: " + budget);
                        Snackbar.make(dialogBinding.getRoot(), "Budget must be greater than 0", Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    
                    Log.d("MainActivity", "Updating budget to: " + budget + " for userId: " + currentUserId);
                    // Update both SharedPreferences and database
                    SharedPreferencesHelper.updateWeeklyBudget(this, budget);
                    authViewModel.updateWeeklyBudget(currentUserId, budget);
                    
                    binding.budgetLimit.setText(budget + " TND");
                    Snackbar.make(binding.getRoot(), "Budget updated", Snackbar.LENGTH_SHORT).show();
                    dialog.dismiss();
                    Log.d("MainActivity", "Budget updated successfully");
                } catch (Exception e) {
                    Log.e("MainActivity", "Error in save button click", e);
                    Snackbar.make(dialogBinding.getRoot(), "Error: " + e.getMessage(), Snackbar.LENGTH_SHORT).show();
                }
            });

            dialogBinding.cancelButton.setOnClickListener(v -> {
                Log.d("MainActivity", "Budget dialog - Cancel button clicked");
                dialog.dismiss();
            });
            
            // Also make buttons focusable and clickable
            dialogBinding.saveButton.setFocusable(true);
            dialogBinding.saveButton.setClickable(true);
            dialogBinding.cancelButton.setFocusable(true);
            dialogBinding.cancelButton.setClickable(true);
        } catch (Exception e) {
            Log.e("MainActivity", "Error showing budget dialog", e);
            Snackbar.make(binding.getRoot(), "Error opening budget dialog: " + e.getMessage(), Snackbar.LENGTH_SHORT).show();
        }
    }

    private void updateBudgetStatus(double weeklySpent) {
        String budgetText = binding.budgetLimit.getText().toString().replace(" TND", "");
        double budget = 150.0;
        try {
            budget = Double.parseDouble(budgetText);
        } catch (NumberFormatException e) {
            // Use default
        }
        
        if (weeklySpent <= budget * 0.7) {
            binding.budgetStatusText.setText("On track");
            binding.budgetStatusText.setTextColor(ContextCompat.getColor(this, R.color.budget_green));
        } else if (weeklySpent <= budget * 0.95) {
            binding.budgetStatusText.setText("Getting close");
            binding.budgetStatusText.setTextColor(ContextCompat.getColor(this, R.color.budget_orange));
        } else {
            binding.budgetStatusText.setText("Over budget");
            binding.budgetStatusText.setTextColor(ContextCompat.getColor(this, R.color.budget_red));
        }
    }

    private void updateBudgetIndicatorColor(ExpenseViewModel.BudgetStatus status) {
        int colorRes;
        if (status == ExpenseViewModel.BudgetStatus.GREEN) {
            colorRes = R.color.budget_green;
        } else if (status == ExpenseViewModel.BudgetStatus.ORANGE) {
            colorRes = R.color.budget_orange;
        } else {
            colorRes = R.color.budget_red;
        }
        binding.budgetIndicator.setBackgroundColor(ContextCompat.getColor(this, colorRes));
    }
}

