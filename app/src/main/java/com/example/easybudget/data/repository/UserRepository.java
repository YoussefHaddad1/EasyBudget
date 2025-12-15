package com.example.easybudget.data.repository;

import android.util.Log;
import androidx.lifecycle.LiveData;
import com.example.easybudget.data.dao.UserDao;
import com.example.easybudget.data.entities.User;
import java.util.List;

public class UserRepository {
    private final UserDao userDao;

    public UserRepository(UserDao userDao) {
        this.userDao = userDao;
    }

    public User registerUser(String username, String email, String password) throws Exception {
        try {
            Log.d("UserRepository", "registerUser - Checking for existing username: " + username);
            User existingUser = userDao.getUserByUsername(username);
            if (existingUser != null) {
                Log.w("UserRepository", "registerUser - Username already exists: " + username);
                throw new Exception("Username already exists");
            }
            
            Log.d("UserRepository", "registerUser - Checking for existing email: " + email);
            User existingEmail = userDao.getUserByEmail(email);
            if (existingEmail != null) {
                Log.w("UserRepository", "registerUser - Email already exists: " + email);
                throw new Exception("Email already exists");
            }

            Log.d("UserRepository", "registerUser - Creating new user");
            User user = new User(username, email, User.hashPassword(password));
            Log.d("UserRepository", "registerUser - Inserting user into database");
            long userId = userDao.insertUser(user);
            Log.d("UserRepository", "registerUser - User inserted with ID: " + userId);
            user.setId((int) userId);
            Log.d("UserRepository", "✅ registerUser - Registration successful");
            return user;
        } catch (Exception e) {
            Log.e("UserRepository", "❌ registerUser - Exception occurred", e);
            e.printStackTrace();
            if (e.getMessage() != null && (e.getMessage().contains("already exists"))) {
                throw e;
            }
            throw new Exception("Registration failed: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()), e);
        }
    }

    public User loginUser(String username, String password) throws Exception {
        try {
            // Trim whitespace from username
            String trimmedUsername = username.trim();
            Log.d("UserRepository", "🔐 loginUser - Searching for username: '" + trimmedUsername + "' (original: '" + username + "')");
            User user = userDao.getUserByUsername(trimmedUsername);
            Log.d("UserRepository", "🔐 loginUser - User found: " + (user != null ? user.getUsername() : "null"));
            
            if (user == null) {
                Log.e("UserRepository", "❌ loginUser - User not found for username: '" + trimmedUsername + "'");
                // Log all usernames in database for debugging
                try {
                    List<User> allUsers = userDao.getAllUsersForDebug();
                    StringBuilder usernames = new StringBuilder();
                    for (User u : allUsers) {
                        if (usernames.length() > 0) usernames.append(", ");
                        usernames.append(u.getUsername());
                    }
                    Log.d("UserRepository", "Available usernames in database: " + usernames.toString());
                } catch (Exception e) {
                    Log.d("UserRepository", "Could not list users: " + e.getMessage());
                }
                throw new Exception("User not found. Please check your username or create an account.");
            }

            Log.d("UserRepository", "🔐 loginUser - Verifying password...");
            if (!user.verifyPassword(password)) {
                Log.e("UserRepository", "❌ loginUser - Invalid password for user: '" + username + "'");
                throw new Exception("Invalid password");
            }

            Log.d("UserRepository", "✅ loginUser - Login successful for user: '" + username + "'");
            return user;
        } catch (Exception e) {
            if (e.getMessage() != null && (e.getMessage().contains("not found") || e.getMessage().contains("Invalid password"))) {
                throw e;
            }
            Log.e("UserRepository", "❌ loginUser - Exception: " + e.getMessage(), e);
            e.printStackTrace();
            throw new Exception("Login failed: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()), e);
        }
    }

    public void updateWeeklyBudget(int userId, double budget) throws Exception {
        try {
            User user = userDao.getUserByIdSync(userId);
            if (user != null) {
                user.setWeeklyBudgetLimit(budget);
                userDao.updateUser(user);
            } else {
                throw new Exception("User not found");
            }
        } catch (Exception e) {
            throw new Exception("Failed to update budget", e);
        }
    }

    public LiveData<User> getUserById(int userId) {
        return userDao.getUserById(userId);
    }
}

