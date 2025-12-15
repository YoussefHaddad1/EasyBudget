package com.example.easybudget.ui.viewmodel;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.easybudget.data.database.AppDatabase;
import com.example.easybudget.data.entities.User;
import com.example.easybudget.data.repository.UserRepository;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AuthViewModel extends AndroidViewModel {
    private UserRepository userRepository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    
    private final MutableLiveData<AuthState> _authState = new MutableLiveData<>();
    public LiveData<AuthState> authState = _authState;

    private final MutableLiveData<User> _currentUser = new MutableLiveData<>();
    public LiveData<User> currentUser = _currentUser;

    public AuthViewModel(Application application) {
        super(application);
        try {
            Log.d("AuthViewModel", "Initializing AuthViewModel...");
            AppDatabase database = AppDatabase.getInstance(application);
            Log.d("AuthViewModel", "Database initialized");
            userRepository = new UserRepository(database.userDao());
            Log.d("AuthViewModel", "UserRepository initialized");
            
            // Ensure demo user exists
            executor.execute(() -> {
                try {
                    AppDatabase.ensureDemoUserExists(database);
                } catch (Exception e) {
                    Log.e("AuthViewModel", "Error ensuring demo user exists", e);
                }
            });
        } catch (Exception e) {
            Log.e("AuthViewModel", "Error initializing AuthViewModel", e);
            _authState.setValue(new AuthState.Error("Database initialization failed: " + e.getMessage()));
        }
    }

    public void register(String username, String email, String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            _authState.setValue(new AuthState.Error("Passwords do not match"));
            return;
        }

        if (password.length() < 6) {
            _authState.setValue(new AuthState.Error("Password must be at least 6 characters"));
            return;
        }

        if (username == null || username.trim().isEmpty()) {
            _authState.setValue(new AuthState.Error("Username cannot be empty"));
            return;
        }

        _authState.setValue(new AuthState.Loading());
        Log.d("AuthViewModel", "Starting registration for user: " + username);
        executor.execute(() -> {
            try {
                Log.d("AuthViewModel", "Calling registerUser...");
                User user = userRepository.registerUser(username, email, password);
                Log.d("AuthViewModel", "registerUser result: " + user);
                Log.d("AuthViewModel", "✅ Registration successful - User ID: " + user.getId() + ", Username: " + user.getUsername());
                _currentUser.postValue(user);
                _authState.postValue(new AuthState.Success(user));
            } catch (Exception e) {
                Log.e("AuthViewModel", "❌ Registration exception", e);
                _authState.postValue(new AuthState.Error(e.getMessage() != null ? e.getMessage() : "Registration failed"));
            }
        });
    }

    public void login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            _authState.setValue(new AuthState.Error("Username and password cannot be empty"));
            return;
        }

        _authState.setValue(new AuthState.Loading());
        Log.d("AuthViewModel", "Starting login for user: " + username);
        executor.execute(() -> {
            try {
                Log.d("AuthViewModel", "Calling loginUser...");
                User user = userRepository.loginUser(username, password);
                Log.d("AuthViewModel", "loginUser result: " + user);
                Log.d("AuthViewModel", "✅ Login successful - User ID: " + user.getId() + ", Username: " + user.getUsername());
                _currentUser.postValue(user);
                _authState.postValue(new AuthState.Success(user));
            } catch (Exception e) {
                Log.e("AuthViewModel", "❌ Login exception", e);
                _authState.postValue(new AuthState.Error(e.getMessage() != null ? e.getMessage() : "Login failed"));
            }
        });
    }

    public void logout() {
        _currentUser.setValue(null);
        _authState.setValue(new AuthState.LoggedOut());
    }

    public void updateWeeklyBudget(int userId, double budget) {
        executor.execute(() -> {
            try {
                userRepository.updateWeeklyBudget(userId, budget);
                Log.d("AuthViewModel", "Weekly budget updated successfully to " + budget);
            } catch (Exception e) {
                Log.e("AuthViewModel", "Failed to update weekly budget: " + e.getMessage());
            }
        });
    }

    public void loadUserById(int userId) {
        Log.d("AuthViewModel", "Loading user by ID: " + userId);
        userRepository.getUserById(userId).observeForever(user -> {
            if (user != null) {
                Log.d("AuthViewModel", "✅ User loaded from database: " + user.getUsername() + ", budget: " + user.getWeeklyBudgetLimit());
                _currentUser.setValue(user);
            } else {
                Log.w("AuthViewModel", "⚠️ User not found in database for ID: " + userId);
            }
        });
    }

    public static abstract class AuthState {
        public static class Success extends AuthState {
            public final User user;
            public Success(User user) {
                this.user = user;
            }
        }

        public static class Error extends AuthState {
            public final String message;
            public Error(String message) {
                this.message = message;
            }
        }

        public static class Loading extends AuthState {
        }

        public static class LoggedOut extends AuthState {
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}

