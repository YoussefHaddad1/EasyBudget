# Code Quick Reference Guide

## 🎯 What Each File Does (One-Liner)

### Application
- **EasyBudgetApp.java** - App entry point, handles crashes

### Configuration
- **AppConfig.java** - Stores all constants (budget limits, categories, etc.)

### Data Entities (Database Tables)
- **User.java** - User account information
- **Expense.java** - Expense records
- **ExpenseCategory.java** - Category enum (Food, Transport, etc.)

### Database Access
- **UserDao.java** - SQL queries for users (find, insert, update)
- **ExpenseDao.java** - SQL queries for expenses (find, insert, update, delete)
- **AppDatabase.java** - Database setup, migrations, singleton instance

### Business Logic
- **UserRepository.java** - User operations (register, login, update budget)
- **ExpenseRepository.java** - Expense operations (add, update, delete, calculate totals)

### UI Screens
- **SplashActivity.java** - Shows splash screen, then goes to login
- **AuthActivity.java** - Login/Registration screen
- **MainActivity.java** - Main screen with expenses list and budget

### ViewModels (Business Logic for UI)
- **AuthViewModel.java** - Handles login/registration logic
- **ExpenseViewModel.java** - Handles expense operations and statistics

### UI Components
- **ExpenseAdapter.java** - Displays expense list in RecyclerView

### Utilities
- **SharedPreferencesHelper.java** - Saves/loads user settings
- **ValidationUtils.java** - Validates user input (email, password, etc.)
- **DateFormatter.java** - Formats dates for display
- **CategoryManager.java** - Manages expense categories
- **BudgetAdvisor.java** - Provides budget advice
- **DatabaseDebugger.java** - Debugging tool for database

---

## 🔄 How Things Connect

```
User Opens App
    ↓
SplashActivity (2 seconds)
    ↓
AuthActivity
    ├─→ Login → AuthViewModel → UserRepository → UserDao → Database
    └─→ Register → AuthViewModel → UserRepository → UserDao → Database
    ↓
MainActivity
    ├─→ View Expenses → ExpenseViewModel → ExpenseRepository → ExpenseDao → Database
    ├─→ Add Expense → ExpenseViewModel → ExpenseRepository → ExpenseDao → Database
    └─→ Update Budget → AuthViewModel → UserRepository → UserDao → Database
```

---

## 📝 Key Methods Quick Reference

### UserRepository
```java
registerUser(username, email, password) → User
loginUser(username, password) → User
updateWeeklyBudget(userId, budget) → void
```

### ExpenseRepository
```java
addExpense(userId, title, amount, category, date) → Expense
updateExpense(expenseId, userId, title, amount, category, date) → Expense
deleteExpense(expense) → void
getUserExpenses(userId) → LiveData<List<Expense>>
getWeeklyTotal(userId) → LiveData<Double>
```

### AuthViewModel
```java
login(username, password) → void (updates authState LiveData)
register(username, email, password, confirmPassword) → void
logout() → void
```

### ExpenseViewModel
```java
addExpense(userId, title, amount, category, dateMillis) → void
updateExpense(expenseId, userId, title, amount, category, dateMillis) → void
deleteExpense(expense, userId) → void
loadUserExpenses(userId) → void (updates expenses LiveData)
loadWeeklyData(userId) → void (updates weeklyTotal LiveData)
```

---

## 🗄️ Database Queries Explained

### Find User by Username
```sql
SELECT * FROM users WHERE username = ? LIMIT 1
```
**Used for**: Login, checking if username exists

### Get All Expenses for User
```sql
SELECT * FROM expenses WHERE userId = ? ORDER BY date DESC
```
**Used for**: Displaying expense list

### Calculate Weekly Total
```sql
SELECT SUM(amount) FROM expenses 
WHERE userId = ? AND date >= ? AND date < ?
```
**Used for**: Budget tracking

### Insert Expense
```sql
INSERT INTO expenses (userId, title, amount, category, date, createdAt) 
VALUES (?, ?, ?, ?, ?, ?)
```
**Used for**: Adding new expense

---

## 🎨 UI Flow

### Login Flow
1. User enters username/password
2. Clicks "Sign In"
3. `AuthActivity.performLogin()` called
4. `AuthViewModel.login()` called
5. `UserRepository.loginUser()` called
6. `UserDao.getUserByUsername()` queries database
7. Password verified
8. Success → Navigate to `MainActivity`
9. Error → Show error message

### Add Expense Flow
1. User clicks "Add Expense" button
2. Dialog opens with form
3. User fills in details
4. Clicks "Save"
5. `MainActivity.saveExpense()` called
6. `ExpenseViewModel.addExpense()` called
7. `ExpenseRepository.addExpense()` called
8. `ExpenseDao.insertExpense()` inserts into database
9. `ExpenseViewModel.loadUserExpenses()` refreshes list
10. UI automatically updates (LiveData)

---

## 🔑 Important Concepts

### LiveData
- **What**: Observable data that updates UI automatically
- **When**: Database changes → Repository → ViewModel → Activity
- **Why**: No manual UI updates needed

### ViewModel
- **What**: Stores UI data, survives screen rotation
- **When**: Created when Activity created, cleared when Activity finished
- **Why**: Data persists during configuration changes

### Repository
- **What**: Single source of truth for data
- **When**: ViewModel needs data → calls Repository
- **Why**: Abstracts data source, easy to test

### ExecutorService
- **What**: Background thread manager
- **When**: Database operations
- **Why**: Database can't run on main thread

---

## 📊 Data Structures

### User Object
```java
{
    id: 1,
    username: "test",
    email: "test@example.com",
    passwordHash: "sha256hash...",
    weeklyBudgetLimit: 150.0,
    createdAt: 1234567890
}
```

### Expense Object
```java
{
    id: 1,
    userId: 1,
    title: "Lunch",
    amount: 25.50,
    category: "Nourriture",
    date: 1234567890,
    createdAt: 1234567890
}
```

---

## 🛠️ Common Tasks

### How to Add a New Category
1. Edit `CategoryManager.CATEGORIES` list
2. Add to `ExpenseCategory` enum
3. Update category info in `MainActivity.updateCategoryBreakdown()`

### How to Change Budget Default
1. Edit `AppConfig.DEFAULT_WEEKLY_BUDGET`
2. Edit `User.java` default value: `weeklyBudgetLimit = 150.0`

### How to Add New Validation Rule
1. Add method to `ValidationUtils.java`
2. Call it in `AuthActivity` or `MainActivity`

### How to Add New Database Field
1. Add field to Entity class (User or Expense)
2. Increase database version in `AppDatabase.java`
3. Add migration or use `fallbackToDestructiveMigration()`

---

## 🐛 Debugging Tips

### Check Database
```java
DatabaseDebugger.logAllUsers(context);
DatabaseDebugger.logAllExpenses(context, userId);
```

### Check Logcat
Filter by:
- `UserRepository` - Database operations
- `AuthViewModel` - Authentication
- `ExpenseViewModel` - Expense operations
- `AppDatabase` - Database setup

### Common Issues
1. **"Login failed"** → Check database version, uninstall app
2. **"Cannot access database on main thread"** → Already handled with ExecutorService
3. **"User not found"** → Check if demo user created, check username spelling

---

## 📱 Screen Navigation

```
SplashActivity (2s delay)
    ↓
AuthActivity
    ├─→ Login Success → MainActivity
    └─→ Register Success → MainActivity
        ↓
MainActivity
    ├─→ Logout → AuthActivity
    └─→ Add/Edit Expense → Dialog → MainActivity (updated)
```

---

This is your quick reference! For detailed explanations, see `COMPLETE_CODE_EXPLANATION.md`.
