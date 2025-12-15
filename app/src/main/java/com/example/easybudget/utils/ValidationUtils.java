package com.example.easybudget.utils;

public class ValidationUtils {
    
    public static boolean isValidUsername(String username) {
        return username != null && !username.isEmpty() && username.length() >= 3 && username.length() <= 20;
    }

    public static boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isValidAmount(String amount) {
        try {
            return Double.parseDouble(amount) > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isValidTitle(String title) {
        return title != null && !title.isEmpty() && title.length() <= 100;
    }

    public static boolean isValidBudget(String budget) {
        try {
            return Double.parseDouble(budget) > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public static String getPasswordError(String password) {
        if (password == null || password.isEmpty()) {
            return "Password is required";
        }
        if (password.length() < 6) {
            return "Password must be at least 6 characters";
        }
        return null;
    }

    public static String getEmailError(String email) {
        if (email == null || email.isEmpty()) {
            return "Email is required";
        }
        if (!isValidEmail(email)) {
            return "Invalid email address";
        }
        return null;
    }

    public static String getUsernameError(String username) {
        if (username == null || username.isEmpty()) {
            return "Username is required";
        }
        if (username.length() < 3) {
            return "Username must be at least 3 characters";
        }
        if (username.length() > 20) {
            return "Username must be at most 20 characters";
        }
        return null;
    }
}

