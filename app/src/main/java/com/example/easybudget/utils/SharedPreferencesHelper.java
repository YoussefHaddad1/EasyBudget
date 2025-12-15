package com.example.easybudget.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.easybudget.data.entities.User;

public class SharedPreferencesHelper {
    private static final String PREFS_NAME = "EasyBudget_Prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_USERNAME = "user_username";
    private static final String KEY_WEEKLY_BUDGET = "weekly_budget";

    public static void saveCurrentUser(Context context, User user) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
            .putInt(KEY_USER_ID, user.getId())
            .putString(KEY_USER_USERNAME, user.getUsername())
            .putFloat(KEY_WEEKLY_BUDGET, (float) user.getWeeklyBudgetLimit())
            .apply();
    }

    public static int getCurrentUserId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_USER_ID, 0);
    }

    public static String getCurrentUsername(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_USERNAME, null);
    }

    public static double getWeeklyBudget(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getFloat(KEY_WEEKLY_BUDGET, 150f);
    }

    public static void updateWeeklyBudget(Context context, double budget) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
            .putFloat(KEY_WEEKLY_BUDGET, (float) budget)
            .apply();
    }

    public static void clearCurrentUser(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }

    public static boolean isUserLoggedIn(Context context) {
        return getCurrentUserId(context) != -1;
    }
}

