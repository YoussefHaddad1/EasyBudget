package com.example.easybudget.config;

import java.util.Arrays;
import java.util.List;

public class AppConfig {
    // Database
    public static final String DATABASE_NAME = "easybudget.db";
    
    // Budget constraints
    public static final double DEFAULT_WEEKLY_BUDGET = 150.0;
    public static final double BUDGET_YELLOW_THRESHOLD = 0.7; // 70% for yellow
    public static final double BUDGET_RED_THRESHOLD = 0.95; // 95% for red
    
    // Categories
    public static final List<String> EXPENSE_CATEGORIES = Arrays.asList(
        "Nourriture",
        "Transport",
        "Loisir",
        "Autre"
    );
    
    // Validation constraints
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 20;
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_TITLE_LENGTH = 100;
    public static final double MIN_AMOUNT = 0.01;
    
    // Time constants
    public static final long SPLASH_DELAY_MS = 2000L;
    public static final int SNACKBAR_DURATION_SHORT = 2000;
    public static final int SNACKBAR_DURATION_LONG = 5000;
}

