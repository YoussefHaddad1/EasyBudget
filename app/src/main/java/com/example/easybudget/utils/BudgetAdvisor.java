package com.example.easybudget.utils;

import com.example.easybudget.data.entities.Expense;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BudgetAdvisor {
    
    public static class BudgetAdvice {
        public final String message;
        public final Severity severity;
        public final String suggestion;
        
        public BudgetAdvice(String message, Severity severity, String suggestion) {
            this.message = message;
            this.severity = severity;
            this.suggestion = suggestion;
        }
    }
    
    public enum Severity {
        INFO, WARNING, ALERT
    }
    
    public static BudgetAdvice getAdvice(double weeklySpent, double weeklyBudget, List<Expense> expenses, int percentageUsed) {
        double remaining = weeklyBudget - weeklySpent;
        
        if (percentageUsed > 100) {
            double overage = weeklySpent - weeklyBudget;
            return new BudgetAdvice(
                String.format("Over budget by %.2f TND", overage),
                Severity.ALERT,
                "You've exceeded your budget. Consider reducing discretionary spending and reviewing your largest expenses."
            );
        } else if (percentageUsed > 85) {
            return new BudgetAdvice(
                String.format("Only %.2f TND remaining this week", remaining),
                Severity.WARNING,
                "You're getting close to your limit. Try to minimize spending for the rest of the week."
            );
        } else if (percentageUsed > 70) {
            return new BudgetAdvice(
                String.format("%.2f TND spent (%.0f%%)", weeklySpent, (double) percentageUsed),
                Severity.INFO,
                "You're at 70% of your budget. Keep an eye on your spending and prioritize essential expenses."
            );
        } else if (percentageUsed > 50) {
            String topCategory = getTopCategory(expenses);
            return new BudgetAdvice(
                "Mid-way through your budget",
                Severity.INFO,
                "You're spending more on " + topCategory + ". Consider adjusting your spending pattern."
            );
        } else if (percentageUsed > 30) {
            return new BudgetAdvice(
                "Good spending pace!",
                Severity.INFO,
                "You're on track! Keep up the good spending habits."
            );
        } else {
            return new BudgetAdvice(
                "Just getting started",
                Severity.INFO,
                "You're well under budget. Continue at this pace or adjust your budget if needed."
            );
        }
    }
    
    public static String getSpendingRecommendation(List<Expense> expenses, double weeklyBudget) {
        if (expenses.isEmpty()) return "No spending data available yet.";
        
        double dailySpent = expenses.stream().mapToDouble(Expense::getAmount).sum() / 7;
        double dailyBudget = weeklyBudget / 7;
        
        if (dailySpent > dailyBudget * 1.2) {
            return String.format(
                "You're spending %.0f%% more than your daily budget of %.2f TND. Try to reduce daily expenses.",
                ((dailySpent - dailyBudget) / dailyBudget * 100),
                dailyBudget
            );
        } else if (dailySpent > dailyBudget) {
            return String.format(
                "You're slightly over your daily budget of %.2f TND (%.2f TND spent). Monitor your spending closely.",
                dailyBudget,
                dailySpent
            );
        } else {
            return String.format(
                "Your daily average (%.2f TND) is below your daily budget (%.2f TND). Keep it up!",
                dailySpent,
                dailyBudget
            );
        }
    }
    
    private static String getTopCategory(List<Expense> expenses) {
        if (expenses.isEmpty()) return "expenses";
        
        Map<String, Double> categoryTotals = expenses.stream()
            .collect(Collectors.groupingBy(
                Expense::getCategory,
                Collectors.summingDouble(Expense::getAmount)
            ));
        
        return categoryTotals.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("expenses");
    }
}

