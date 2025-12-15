package com.example.easybudget.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.easybudget.R;
import com.example.easybudget.databinding.ActivityAuthBinding;
import com.example.easybudget.ui.viewmodel.AuthViewModel;
import com.example.easybudget.utils.DatabaseDebugger;
import com.example.easybudget.utils.SharedPreferencesHelper;
import com.google.android.material.snackbar.Snackbar;

public class AuthActivity extends AppCompatActivity {
    private ActivityAuthBinding binding;
    private AuthViewModel authViewModel;
    private boolean isLoginMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            Log.d("AuthActivity", "onCreate - starting");
            binding = ActivityAuthBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());
            Log.d("AuthActivity", "onCreate - binding created");

            authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
            Log.d("AuthActivity", "onCreate - viewModel created");

            setupUI();
            setupObservers();
            // Ensure listeners are set up after layout is fully loaded
            binding.getRoot().post(() -> {
                setupListeners();
                Log.d("AuthActivity", "setupListeners called via post()");
            });
            Log.d("AuthActivity", "onCreate - complete");
        } catch (Exception e) {
            Log.e("AuthActivity", "❌ onCreate error", e);
            throw e;
        }
    }

    private void setupUI() {
        updateFormVisibility(isLoginMode);
    }

    private void setupObservers() {
        authViewModel.authState.observe(this, state -> {
            if (state instanceof AuthViewModel.AuthState.Success) {
                try {
                    AuthViewModel.AuthState.Success successState = (AuthViewModel.AuthState.Success) state;
                    Log.d("AuthActivity", "✅ Registration/Login SUCCESS - User ID: " + successState.user.getId() + ", Username: " + successState.user.getUsername());
                    binding.progressBar.setVisibility(View.GONE);
                    binding.actionButton.setEnabled(true);
                    // Save user to SharedPreferences
                    try {
                        Log.d("AuthActivity", "Saving user to SharedPreferences...");
                        SharedPreferencesHelper.saveCurrentUser(this, successState.user);
                        Log.d("AuthActivity", "✅ User saved to SharedPreferences");
                    } catch (Exception e) {
                        Log.e("AuthActivity", "❌ Error saving to SharedPreferences", e);
                    }
                    // Debug: Log all data
                    try {
                        Log.d("AuthActivity", "Logging database users...");
                        DatabaseDebugger.logAllUsers(this);
                        Log.d("AuthActivity", "Logging database expenses...");
                        DatabaseDebugger.logAllExpenses(this, successState.user.getId());
                        Log.d("AuthActivity", "✅ Database logging complete");
                    } catch (Exception e) {
                        Log.e("AuthActivity", "❌ Error in DatabaseDebugger", e);
                    }
                    // Navigate to main activity
                    try {
                        Log.d("AuthActivity", "Creating Intent to MainActivity with userId: " + successState.user.getId());
                        Intent intent = new Intent(this, MainActivity.class);
                        intent.putExtra("userId", successState.user.getId());
                        Log.d("AuthActivity", "Starting MainActivity...");
                        startActivity(intent);
                        Log.d("AuthActivity", "Finishing AuthActivity...");
                        finish();
                        Log.d("AuthActivity", "✅ Navigation complete");
                    } catch (Exception e) {
                        Log.e("AuthActivity", "❌ Error navigating to MainActivity", e);
                        showError("Navigation error: " + e.getMessage());
                    }
                } catch (Exception e) {
                    Log.e("AuthActivity", "❌ Unexpected error in Success observer", e);
                    showError("Unexpected error: " + e.getMessage());
                }
            } else if (state instanceof AuthViewModel.AuthState.Error) {
                AuthViewModel.AuthState.Error errorState = (AuthViewModel.AuthState.Error) state;
                Log.e("AuthActivity", "❌ Auth Error: " + errorState.message);
                binding.progressBar.setVisibility(View.GONE);
                binding.actionButton.setEnabled(true);
                binding.errorMessage.setVisibility(View.VISIBLE);
                binding.errorMessage.setText(errorState.message);
                // Also show as Snackbar for better visibility
                Snackbar.make(binding.getRoot(), errorState.message, Snackbar.LENGTH_LONG).show();
            } else if (state instanceof AuthViewModel.AuthState.Loading) {
                Log.d("AuthActivity", "⏳ Loading...");
                binding.progressBar.setVisibility(View.VISIBLE);
                binding.actionButton.setEnabled(false);
                binding.errorMessage.setVisibility(View.GONE);
            }
            // LoggedOut state doesn't need handling
        });
    }

    private void setupListeners() {
        binding.actionButton.setOnClickListener(v -> {
            Log.d("AuthActivity", "🔘 Action button clicked - isLoginMode: " + isLoginMode);
            if (isLoginMode) {
                performLogin();
            } else {
                performRegister();
            }
        });

        binding.switchButton.setOnClickListener(v -> {
            Log.d("AuthActivity", "🔘 Switch button clicked");
            toggleMode();
        });
    }

    private void performLogin() {
        try {
            Log.d("AuthActivity", "performLogin - starting");
            Log.d("AuthActivity", "Button state - enabled: " + binding.actionButton.isEnabled() + ", visible: " + (binding.actionButton.getVisibility() == View.VISIBLE));
            String username = binding.usernameInput.getText().toString().trim();
            String password = binding.passwordInput.getText().toString();
            Log.d("AuthActivity", "performLogin - username: " + username + ", password length: " + password.length());

            if (username.isEmpty() || password.isEmpty()) {
                Log.w("AuthActivity", "performLogin - empty fields");
                showError("Please fill all fields");
                return;
            }

            Log.d("AuthActivity", "performLogin - calling authViewModel.login");
            authViewModel.login(username, password);
            Log.d("AuthActivity", "performLogin - complete");
        } catch (Exception e) {
            Log.e("AuthActivity", "❌ performLogin error", e);
            showError("Login error: " + e.getMessage());
        }
    }

    private void performRegister() {
        try {
            Log.d("AuthActivity", "performRegister - starting");
            String username = binding.usernameInput.getText().toString().trim();
            String email = binding.emailInput.getText().toString().trim();
            String password = binding.passwordInput.getText().toString();
            String confirmPassword = binding.confirmPasswordInput.getText().toString();
            Log.d("AuthActivity", "performRegister - username: " + username + ", email: " + email);

            if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Log.w("AuthActivity", "performRegister - empty fields");
                showError("Please fill all fields");
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Log.w("AuthActivity", "performRegister - invalid email");
                showError("Invalid email address");
                return;
            }

            Log.d("AuthActivity", "performRegister - calling authViewModel.register");
            authViewModel.register(username, email, password, confirmPassword);
            Log.d("AuthActivity", "performRegister - complete");
        } catch (Exception e) {
            Log.e("AuthActivity", "❌ performRegister error", e);
            showError("Registration error: " + e.getMessage());
        }
    }

    private void toggleMode() {
        isLoginMode = !isLoginMode;
        updateFormVisibility(isLoginMode);
        clearForm();
        binding.errorMessage.setVisibility(View.GONE);
    }

    private void updateFormVisibility(boolean isLogin) {
        if (isLogin) {
            binding.title.setText(getString(R.string.login));
            binding.emailLayout.setVisibility(View.GONE);
            binding.confirmPasswordLayout.setVisibility(View.GONE);
            binding.actionButton.setText(getString(R.string.sign_in));
            binding.switchMessage.setText(getString(R.string.no_account));
            binding.switchButton.setText(getString(R.string.sign_up));
        } else {
            binding.title.setText(getString(R.string.register));
            binding.emailLayout.setVisibility(View.VISIBLE);
            binding.confirmPasswordLayout.setVisibility(View.VISIBLE);
            binding.actionButton.setText(getString(R.string.sign_up));
            binding.switchMessage.setText(getString(R.string.have_account));
            binding.switchButton.setText(getString(R.string.sign_in));
        }
    }

    private void clearForm() {
        binding.usernameInput.setText(null);
        binding.emailInput.setText(null);
        binding.passwordInput.setText(null);
        binding.confirmPasswordInput.setText(null);
    }

    private void showError(String message) {
        binding.errorMessage.setVisibility(View.VISIBLE);
        binding.errorMessage.setText(message);
        binding.errorMessage.setTextColor(getResources().getColor(android.R.color.holo_red_light, getTheme()));
    }
}

