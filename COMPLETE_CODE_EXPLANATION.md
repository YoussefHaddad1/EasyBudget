# Complete Code Explanation - EasyBudget App

## 📁 Project Structure

```
app/src/main/java/com/example/easybudget/
├── EasyBudgetApp.java              # Application class (entry point)
├── config/
│   └── AppConfig.java              # App-wide constants
├── data/
│   ├── entities/                   # Database tables (Room entities)
│   │   ├── Expense.java
│   │   ├── ExpenseCategory.java
│   │   └── User.java
│   ├── dao/                        # Database access objects (Room DAOs)
│   │   ├── ExpenseDao.java
│   │   └── UserDao.java
│   ├── database/                   # Room database setup
│   │   └── AppDatabase.java
│   └── repository/                 # Business logic layer
│       ├── ExpenseRepository.java
│       └── UserRepository.java
└── ui/
    ├── activity/                   # Android Activities (screens)
    │   ├── SplashActivity.java
    │   ├── AuthActivity.java
    │   └── MainActivity.java
    ├── adapter/                     # RecyclerView adapters
    │   └── ExpenseAdapter.java
    └── viewmodel/                   # ViewModels (MVVM pattern)
        ├── AuthViewModel.java
        └── ExpenseViewModel.java
└── utils/                           # Utility classes
    ├── BudgetAdvisor.java
    ├── CategoryManager.java
    ├── DatabaseDebugger.java
    ├── DateFormatter.java
    ├── SharedPreferencesHelper.java
    └── ValidationUtils.java
```

---

## 🏗️ Architecture Overview

The app follows **MVVM (Model-View-ViewModel)** architecture:

```
┌─────────────┐
│   Activity  │  (View - UI)
└──────┬──────┘
       │ observes
       ▼
┌─────────────┐
│ ViewModel   │  (Business Logic)
└──────┬──────┘
       │ uses
       ▼
┌─────────────┐
│ Repository  │  (Data Access)
└──────┬──────┘
       │ uses
       ▼
┌─────────────┐
│     DAO     │  (Database Queries)
└──────┬──────┘
       │ queries
       ▼
┌─────────────┐
│   Database  │  (Room Database)
└─────────────┘
```

**Data Flow:**
1. **User interacts** with Activity (View)
2. **Activity calls** ViewModel method
3. **ViewModel uses** Repository to get/update data
4. **Repository uses** DAO to query database
5. **DAO returns** data to Repository
6. **Repository returns** to ViewModel
7. **ViewModel updates** LiveData
8. **Activity observes** LiveData and updates UI

---

## 📦 Package-by-Package Explanation

### 1. Application Entry Point

#### `EasyBudgetApp.java`
**Purpose**: Application class that runs when app starts

```java
public class EasyBudgetApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Sets up global exception handler
        Thread.setDefaultUncaughtExceptionHandler(...);
    }
}
```

**What it does:**
- Runs once when app launches
- Sets up crash reporting
- Initializes global app state

---

### 2. Configuration

#### `AppConfig.java`
**Purpose**: Stores all app-wide constants

**Key Constants:**
- `DATABASE_NAME = "easybudget.db"` - Database file name
- `DEFAULT_WEEKLY_BUDGET = 150.0` - Default budget limit
- `EXPENSE_CATEGORIES` - List of valid categories
- `MIN_PASSWORD_LENGTH = 6` - Validation rules

**Why it exists**: Centralizes all magic numbers and strings for easy maintenance

---

### 3. Data Layer

#### 3.1 Entities (Database Tables)

##### `User.java`
**Purpose**: Represents a user in the database

**Fields:**
- `id` - Primary key (auto-generated)
- `username` - User's login name
- `email` - User's email address
- `passwordHash` - Hashed password (SHA-256)
- `weeklyBudgetLimit` - Budget limit per week
- `createdAt` - Account creation timestamp

**Key Methods:**
```java
public static String hashPassword(String password)
// Hashes password using SHA-256 algorithm

public boolean verifyPassword(String password)
// Checks if provided password matches stored hash
```

**Room Annotations:**
- `@Entity(tableName = "users")` - Marks as database table
- `@PrimaryKey(autoGenerate = true)` - Auto-incrementing ID

##### `Expense.java`
**Purpose**: Represents an expense record

**Fields:**
- `id` - Primary key
- `userId` - Foreign key to User table
- `title` - Expense description
- `amount` - Expense amount
- `category` - Category (Nourriture, Transport, etc.)
- `date` - Expense date (milliseconds)
- `createdAt` - Record creation time

**Room Annotations:**
- `@ForeignKey` - Links to User table
- `@Index` - Speeds up queries by userId

##### `ExpenseCategory.java`
**Purpose**: Enum for expense categories

**Values:**
- `NOURRITURE` (Food)
- `TRANSPORT`
- `LOISIR` (Entertainment)
- `AUTRE` (Other)

---

#### 3.2 DAOs (Data Access Objects)

##### `UserDao.java`
**Purpose**: Defines database queries for User table

**Key Methods:**
```java
@Insert
long insertUser(User user)
// Inserts new user, returns generated ID

@Query("SELECT * FROM users WHERE username = :username LIMIT 1")
User getUserByUsername(String username)
// Finds user by username

@Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
LiveData<User> getUserById(int userId)
// Gets user by ID (returns LiveData for reactive updates)

@Update
void updateUser(User user)
// Updates existing user
```

**How it works:**
- Room generates implementation automatically
- `@Query` methods execute SQL
- `LiveData` methods automatically update UI when data changes

##### `ExpenseDao.java`
**Purpose**: Defines database queries for Expense table

**Key Methods:**
```java
@Insert
long insertExpense(Expense expense)

@Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY date DESC")
LiveData<List<Expense>> getUserExpenses(int userId)
// Gets all expenses for a user

@Query("SELECT SUM(amount) FROM expenses WHERE userId = :userId AND date >= :weekStart AND date < :weekEnd")
LiveData<Double> getWeeklyTotal(int userId, long weekStart, long weekEnd)
// Calculates weekly spending total
```

---

#### 3.3 Database

##### `AppDatabase.java`
**Purpose**: Room database configuration and setup

**Key Components:**

1. **Database Definition:**
```java
@Database(entities = {User.class, Expense.class}, version = 5)
public abstract class AppDatabase extends RoomDatabase {
    public abstract UserDao userDao();
    public abstract ExpenseDao expenseDao();
}
```

2. **Singleton Pattern:**
```java
public static AppDatabase getInstance(Context context) {
    if (instance == null) {
        synchronized (LOCK) {
            // Creates database instance
        }
    }
    return instance;
}
```
**Why Singleton?** Only one database instance should exist

3. **Migrations:**
```java
private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
    @Override
    public void migrate(SupportSQLiteDatabase db) {
        // SQL to migrate from version 1 to 2
    }
};
```
**Purpose**: Updates database schema when structure changes

4. **Demo User Creation:**
```java
private void createDemoUser(SupportSQLiteDatabase db) {
    // Creates test user (username: "test", password: "123456")
}
```
**Purpose**: Creates default user for testing

---

#### 3.4 Repositories

##### `UserRepository.java`
**Purpose**: Business logic for user operations

**Key Methods:**

```java
public User registerUser(String username, String email, String password) throws Exception
```
**What it does:**
1. Checks if username already exists
2. Checks if email already exists
3. Hashes the password
4. Creates User object
5. Inserts into database
6. Returns created user

**Error Handling:**
- Throws exception if username/email exists
- Wraps database errors in readable messages

```java
public User loginUser(String username, String password) throws Exception
```
**What it does:**
1. Trims whitespace from username
2. Searches for user in database
3. Verifies password hash matches
4. Returns user if successful
5. Throws exception if user not found or password wrong

##### `ExpenseRepository.java`
**Purpose**: Business logic for expense operations

**Key Methods:**

```java
public Expense addExpense(int userId, String title, double amount, String category, long date)
```
**What it does:**
1. Creates Expense object
2. Inserts into database
3. Returns expense with generated ID

```java
public LiveData<List<Expense>> getUserExpenses(int userId)
```
**Returns**: LiveData that automatically updates when expenses change

```java
private long[] getWeekRange()
```
**What it does:**
- Calculates start and end of current week (Monday to Sunday)
- Returns array: `[weekStartMillis, weekEndMillis]`

---

### 4. UI Layer

#### 4.1 Activities (Screens)

##### `SplashActivity.java`
**Purpose**: Shows splash screen on app launch

**Flow:**
1. Displays splash screen
2. Waits 2 seconds
3. Navigates to `AuthActivity`

**Key Code:**
```java
Handler(Looper.getMainLooper()).postDelayed(() -> {
    startActivity(new Intent(this, AuthActivity.class));
    finish();
}, 2000);
```

##### `AuthActivity.java`
**Purpose**: Handles login and registration

**Key Features:**

1. **Mode Toggle:**
```java
private boolean isLoginMode = true;
// Switches between login and registration forms
```

2. **Login Flow:**
```java
private void performLogin() {
    String username = binding.usernameInput.getText().toString();
    String password = binding.passwordInput.getText().toString();
    authViewModel.login(username, password);
}
```

3. **Registration Flow:**
```java
private void performRegister() {
    // Gets all input fields
    // Validates email format
    authViewModel.register(username, email, password, confirmPassword);
}
```

4. **Observer Pattern:**
```java
authViewModel.authState.observe(this, state -> {
    if (state instanceof AuthState.Success) {
        // Navigate to MainActivity
    } else if (state instanceof AuthState.Error) {
        // Show error message
    }
});
```
**What it does**: Reacts to authentication state changes

##### `MainActivity.java`
**Purpose**: Main screen showing expenses and budget

**Key Features:**

1. **Expense List:**
```java
private void setupRecyclerView() {
    expenseAdapter = new ExpenseAdapter(
        expense -> showExpenseDialog(expense),  // Edit callback
        expense -> confirmDeleteExpense(expense) // Delete callback
    );
    binding.expensesList.setAdapter(expenseAdapter);
}
```

2. **Statistics Updates:**
```java
private void updateStatistics(List<Expense> expenses) {
    // Calculates:
    // - Total count
    // - Average amount
    // - Remaining budget
    // - Percentage used
    // - Category breakdown
}
```

3. **Budget Status:**
```java
private void updateBudgetStatus(double weeklySpent) {
    if (weeklySpent <= budget * 0.7) {
        // Green: On track
    } else if (weeklySpent <= budget * 0.95) {
        // Orange: Getting close
    } else {
        // Red: Over budget
    }
}
```

4. **Add/Edit Expense Dialog:**
```java
private void showExpenseDialog(Expense expense) {
    // Shows dialog with form fields
    // Validates input
    // Saves to database via ViewModel
}
```

---

#### 4.2 ViewModels

##### `AuthViewModel.java`
**Purpose**: Manages authentication state and logic

**Key Components:**

1. **LiveData for State:**
```java
private final MutableLiveData<AuthState> _authState = new MutableLiveData<>();
public LiveData<AuthState> authState = _authState;
```
**Why MutableLiveData?** ViewModel can update it, but UI only reads

2. **Login Method:**
```java
public void login(String username, String password) {
    _authState.setValue(new AuthState.Loading());
    executor.execute(() -> {
        try {
            User user = userRepository.loginUser(username, password);
            _authState.postValue(new AuthState.Success(user));
        } catch (Exception e) {
            _authState.postValue(new AuthState.Error(e.getMessage()));
        }
    });
}
```
**Why ExecutorService?** Database operations must run on background thread

3. **State Classes:**
```java
public static abstract class AuthState {
    public static class Success extends AuthState {
        public final User user;
    }
    public static class Error extends AuthState {
        public final String message;
    }
    public static class Loading extends AuthState {}
}
```
**Purpose**: Represents different authentication states

##### `ExpenseViewModel.java`
**Purpose**: Manages expense data and operations

**Key Features:**

1. **Expense List:**
```java
private final MutableLiveData<List<Expense>> _expenses = new MutableLiveData<>();
public LiveData<List<Expense>> expenses = _expenses;
```

2. **Add Expense:**
```java
public void addExpense(int userId, String title, double amount, String category, long dateMillis) {
    executor.execute(() -> {
        expenseRepository.addExpense(userId, title, amount, category, dateMillis);
        loadUserExpenses(userId); // Refresh list
    });
}
```

3. **Weekly Total:**
```java
public void loadWeeklyData(int userId) {
    expenseRepository.getWeeklyTotal(userId).observeForever(total -> {
        _weeklyTotal.setValue(total != null ? total : 0.0);
        updateBudgetStatus(total);
    });
}
```

---

#### 4.3 Adapters

##### `ExpenseAdapter.java`
**Purpose**: Displays expense list in RecyclerView

**Key Components:**

1. **ViewHolder:**
```java
class ExpenseViewHolder extends RecyclerView.ViewHolder {
    void bind(Expense expense) {
        binding.expenseTitle.setText(expense.getTitle());
        binding.expenseAmount.setText(expense.getAmount() + " TND");
        // Sets up edit/delete button listeners
    }
}
```

2. **Adapter Methods:**
```java
@Override
public void onBindViewHolder(ExpenseViewHolder holder, int position) {
    holder.bind(expenses.get(position));
}

public void submitList(List<Expense> newExpenses) {
    expenses = newExpenses;
    notifyDataSetChanged(); // Refreshes RecyclerView
}
```

---

### 5. Utilities

#### `SharedPreferencesHelper.java`
**Purpose**: Stores app settings and current user info

**Key Methods:**
```java
public static void saveCurrentUser(Context context, User user)
// Saves user ID, username, and budget to SharedPreferences

public static int getCurrentUserId(Context context)
// Retrieves saved user ID

public static double getWeeklyBudget(Context context)
// Gets saved budget limit
```

**Why SharedPreferences?** Simple key-value storage for small data

#### `ValidationUtils.java`
**Purpose**: Input validation helpers

**Methods:**
```java
public static boolean isValidEmail(String email)
public static boolean isValidPassword(String password)
public static boolean isValidAmount(String amount)
```

#### `DateFormatter.java`
**Purpose**: Date formatting utilities

**Methods:**
```java
public static String formatToDisplay(long timeInMillis)
// Formats: "MMM dd, yyyy" (e.g., "Dec 14, 2024")

public static String formatToInput(long timeInMillis)
// Formats: "dd/MM/yyyy" (e.g., "14/12/2024")
```

#### `CategoryManager.java`
**Purpose**: Manages expense categories

```java
public static final List<String> CATEGORIES = Arrays.asList(
    "Nourriture", "Transport", "Loisir", "Autre"
);
```

#### `BudgetAdvisor.java`
**Purpose**: Provides budget advice based on spending

**Key Method:**
```java
public static BudgetAdvice getAdvice(double weeklySpent, double weeklyBudget, List<Expense> expenses, int percentageUsed)
```
**Returns**: Advice message, severity level, and suggestions

**Logic:**
- If > 100%: ALERT - Over budget
- If > 85%: WARNING - Getting close
- If > 70%: INFO - Watch spending
- Otherwise: INFO - On track

---

## 🔄 Complete Data Flow Example

### Scenario: User Adds an Expense

1. **User Action:**
   - User clicks "Add Expense" button in `MainActivity`

2. **Activity:**
   ```java
   binding.addButton.setOnClickListener(v -> showExpenseDialog(null));
   ```

3. **Dialog Opens:**
   ```java
   private void showExpenseDialog(Expense expense) {
       // Shows dialog with input fields
       dialogBinding.saveButton.setOnClickListener(v -> {
           saveExpense(dialogBinding, false, null);
       });
   }
   ```

4. **Save Expense:**
   ```java
   private boolean saveExpense(...) {
       expenseViewModel.addExpense(currentUserId, title, amount, category, date);
   }
   ```

5. **ViewModel:**
   ```java
   public void addExpense(...) {
       executor.execute(() -> {
           expenseRepository.addExpense(userId, title, amount, category, dateMillis);
           loadUserExpenses(userId);
       });
   }
   ```

6. **Repository:**
   ```java
   public Expense addExpense(...) throws Exception {
       Expense expense = new Expense(userId, title, amount, category, date);
       long expenseId = expenseDao.insertExpense(expense);
       expense.setId((int) expenseId);
       return expense;
   }
   ```

7. **DAO:**
   ```java
   @Insert
   long insertExpense(Expense expense);
   // Room automatically generates SQL: INSERT INTO expenses ...
   ```

8. **Database:**
   - Room executes INSERT query
   - Returns generated ID

9. **Back to Repository:**
   - Returns Expense with ID

10. **Back to ViewModel:**
    - Calls `loadUserExpenses()` to refresh list

11. **Repository:**
    ```java
    public LiveData<List<Expense>> getUserExpenses(int userId) {
        return expenseDao.getUserExpenses(userId);
    }
    ```

12. **DAO:**
    ```java
    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY date DESC")
    LiveData<List<Expense>> getUserExpenses(int userId);
    ```

13. **LiveData Updates:**
    - Room automatically queries database
    - LiveData value changes

14. **ViewModel Observer:**
    ```java
    expenseRepository.getUserExpenses(userId).observeForever(expensesObserver);
    // expensesObserver updates _expenses LiveData
    ```

15. **Activity Observer:**
    ```java
    expenseViewModel.expenses.observe(this, expenses -> {
        expenseAdapter.submitList(expenses);
        updateStatistics(expenses);
    });
    ```

16. **UI Updates:**
    - RecyclerView shows new expense
    - Statistics update
    - Budget status updates

---

## 🔑 Key Concepts Explained

### 1. LiveData
**What it is**: Observable data holder that's lifecycle-aware

**Benefits:**
- Automatically updates UI when data changes
- Only updates active observers (saves resources)
- Handles configuration changes (screen rotation)

**Example:**
```java
LiveData<List<Expense>> expenses = expenseDao.getUserExpenses(userId);
expenses.observe(this, expenseList -> {
    // This runs automatically when expenses change
    adapter.submitList(expenseList);
});
```

### 2. ViewModel
**What it is**: Stores UI-related data that survives configuration changes

**Benefits:**
- Data persists during screen rotation
- Separates UI logic from Activity
- Can be shared between Activities

**Lifecycle:**
```
Activity Created → ViewModel Created
Activity Destroyed → ViewModel Survives (if rotating)
Activity Finished → ViewModel Cleared
```

### 3. Repository Pattern
**What it is**: Single source of truth for data

**Benefits:**
- Abstracts data source (could be database, API, etc.)
- Easy to test (can mock repository)
- Centralizes data logic

### 4. Room Database
**What it is**: SQLite wrapper with compile-time SQL verification

**Benefits:**
- Type-safe queries
- Automatic code generation
- Built-in LiveData support
- Migration support

### 5. ExecutorService
**What it is**: Manages background threads

**Why needed**: Room database operations must run off main thread

**Usage:**
```java
executor.execute(() -> {
    // This runs on background thread
    User user = userRepository.loginUser(username, password);
    // Update UI on main thread
    _authState.postValue(new AuthState.Success(user));
});
```

### 6. View Binding
**What it is**: Type-safe way to access views

**Benefits:**
- No findViewById() needed
- Compile-time safety
- Null safety

**Usage:**
```java
ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
binding.addButton.setOnClickListener(...);
```

---

## 🎯 Design Patterns Used

1. **MVVM (Model-View-ViewModel)**: Architecture pattern
2. **Repository Pattern**: Data access abstraction
3. **Singleton Pattern**: Database instance
4. **Observer Pattern**: LiveData observers
5. **Factory Pattern**: ViewModelProvider
6. **Builder Pattern**: Room database builder

---

## 📊 Database Schema

### Users Table
```
id (INTEGER PRIMARY KEY)
username (TEXT)
email (TEXT)
passwordHash (TEXT)
weeklyBudgetLimit (REAL)
createdAt (INTEGER)
```

### Expenses Table
```
id (INTEGER PRIMARY KEY)
userId (INTEGER) → Foreign Key to users.id
title (TEXT)
amount (REAL)
category (TEXT)
date (INTEGER)
createdAt (INTEGER)
```

**Relationships:**
- One User can have many Expenses
- Expense must belong to a User (CASCADE delete)

---

## 🔐 Security

1. **Password Hashing:**
   - Uses SHA-256 algorithm
   - Passwords never stored in plain text
   - Hash comparison for login

2. **SQL Injection Prevention:**
   - Room uses parameterized queries
   - All user input is safely escaped

---

## 🚀 Performance Optimizations

1. **Database Indexing:**
   - `userId` indexed in expenses table
   - Speeds up queries

2. **LiveData:**
   - Only updates active observers
   - Reduces unnecessary UI updates

3. **Background Threading:**
   - All database operations on background threads
   - Keeps UI responsive

4. **RecyclerView:**
   - Efficient list rendering
   - ViewHolder pattern reuses views

---

This covers the entire codebase structure and functionality!

