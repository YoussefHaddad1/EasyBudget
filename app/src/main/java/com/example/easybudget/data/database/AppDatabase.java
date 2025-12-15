package com.example.easybudget.data.database;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.example.easybudget.data.dao.ExpenseDao;
import com.example.easybudget.data.dao.UserDao;
import com.example.easybudget.data.entities.Expense;
import com.example.easybudget.data.entities.User;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
    entities = {User.class, Expense.class},
    version = 5,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    public abstract UserDao userDao();
    public abstract ExpenseDao expenseDao();

    private static volatile AppDatabase instance;
    private static final Object LOCK = new Object();

    // Migration from version 1 to 2
    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {
            db.execSQL("" +
                "CREATE TABLE IF NOT EXISTS users_new (" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
                "    username TEXT NOT NULL," +
                "    email TEXT NOT NULL," +
                "    passwordHash TEXT NOT NULL," +
                "    weeklyBudgetLimit REAL NOT NULL," +
                "    createdAt INTEGER NOT NULL" +
                ")");
            db.execSQL("INSERT INTO users_new SELECT * FROM users");
            db.execSQL("DROP TABLE users");
            db.execSQL("ALTER TABLE users_new RENAME TO users");
            
            db.execSQL("" +
                "CREATE TABLE IF NOT EXISTS expenses_new (" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
                "    userId INTEGER NOT NULL," +
                "    title TEXT NOT NULL," +
                "    amount REAL NOT NULL," +
                "    category TEXT NOT NULL," +
                "    date INTEGER NOT NULL," +
                "    createdAt INTEGER NOT NULL," +
                "    FOREIGN KEY(userId) REFERENCES users(id) ON DELETE CASCADE" +
                ")");
            db.execSQL("INSERT INTO expenses_new SELECT * FROM expenses");
            db.execSQL("DROP TABLE expenses");
            db.execSQL("ALTER TABLE expenses_new RENAME TO expenses");
        }
    };

    // Migration from version 2 to 3 - Fix ID starting from 0
    private static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {
            // Recreate users table with shifted IDs (0 -> 1)
            db.execSQL("" +
                "CREATE TABLE IF NOT EXISTS users_new (" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
                "    username TEXT NOT NULL," +
                "    email TEXT NOT NULL," +
                "    passwordHash TEXT NOT NULL," +
                "    weeklyBudgetLimit REAL NOT NULL," +
                "    createdAt INTEGER NOT NULL" +
                ")");
            // Copy existing data and shift IDs to start from 1
            db.execSQL("" +
                "INSERT INTO users_new (id, username, email, passwordHash, weeklyBudgetLimit, createdAt) " +
                "SELECT id + 1, username, email, passwordHash, weeklyBudgetLimit, createdAt FROM users");
            db.execSQL("DROP TABLE users");
            db.execSQL("ALTER TABLE users_new RENAME TO users");
            
            // Recreate expenses table with shifted IDs and userIds
            db.execSQL("" +
                "CREATE TABLE IF NOT EXISTS expenses_new (" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
                "    userId INTEGER NOT NULL," +
                "    title TEXT NOT NULL," +
                "    amount REAL NOT NULL," +
                "    category TEXT NOT NULL," +
                "    date INTEGER NOT NULL," +
                "    createdAt INTEGER NOT NULL," +
                "    FOREIGN KEY(userId) REFERENCES users(id) ON DELETE CASCADE" +
                ")");
            db.execSQL("" +
                "INSERT INTO expenses_new (id, userId, title, amount, category, date, createdAt) " +
                "SELECT id + 1, userId + 1, title, amount, category, date, createdAt FROM expenses");
            db.execSQL("DROP TABLE expenses");
            db.execSQL("ALTER TABLE expenses_new RENAME TO expenses");
        }
    };
    
    // Migration from version 3 to 4 - Add index on userId column in expenses table
    private static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {
            try {
                db.execSQL("CREATE INDEX IF NOT EXISTS index_expenses_userId ON expenses(userId)");
            } catch (Exception e) {
                Log.e("AppDatabase", "Error creating index", e);
            }
        }
    };

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (LOCK) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        "easybudget.db"
                    )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration() // For development - clears database on schema mismatch
                    .setQueryExecutor(Executors.newSingleThreadExecutor())
                    .addCallback(new Callback() {
                        @Override
                        public void onCreate(SupportSQLiteDatabase db) {
                            super.onCreate(db);
                            Log.d("AppDatabase", "onCreate - Creating demo user");
                            createDemoUser(db);
                        }
                        
                        @Override
                        public void onOpen(SupportSQLiteDatabase db) {
                            super.onOpen(db);
                            // Ensure demo user exists on app open
                            Log.d("AppDatabase", "onOpen - Checking for demo user");
                            try {
                                Cursor cursor = db.query("SELECT COUNT(*) as count FROM users WHERE username = 'test'");
                                int count = 0;
                                if (cursor.moveToFirst()) {
                                    int columnIndex = cursor.getColumnIndex("count");
                                    if (columnIndex >= 0) {
                                        count = cursor.getInt(columnIndex);
                                    } else {
                                        // Fallback: get first column
                                        count = cursor.getInt(0);
                                    }
                                }
                                cursor.close();
                                Log.d("AppDatabase", "onOpen - Demo user count: " + count);
                                if (count == 0) {
                                    Log.d("AppDatabase", "onOpen - Demo user not found, creating...");
                                    createDemoUser(db);
                                } else {
                                    Log.d("AppDatabase", "onOpen - Demo user already exists");
                                }
                            } catch (Exception e) {
                                Log.e("AppDatabase", "Error checking/creating demo user in onOpen", e);
                                // Try to create anyway
                                try {
                                    createDemoUser(db);
                                } catch (Exception e2) {
                                    Log.e("AppDatabase", "Failed to create demo user in onOpen", e2);
                                }
                            }
                        }
                        
                        private void createDemoUser(SupportSQLiteDatabase db) {
                            try {
                                String demoUsername = "test";
                                String demoPassword = "123456";
                                String hashedPassword = User.hashPassword(demoPassword);
                                Log.d("AppDatabase", "Creating demo user: username=" + demoUsername + ", password=" + demoPassword);
                                
                                // First, try to delete existing user with same username to avoid conflicts
                                try {
                                    db.execSQL("DELETE FROM users WHERE username = '" + demoUsername + "'");
                                } catch (Exception e) {
                                    // Ignore if deletion fails
                                    Log.d("AppDatabase", "Could not delete existing user (might not exist): " + e.getMessage());
                                }
                                
                                // Insert the demo user using parameterized query
                                db.execSQL("" +
                                    "INSERT INTO users (username, email, passwordHash, weeklyBudgetLimit, createdAt) " +
                                    "VALUES ('" + demoUsername + "', 'test@example.com', '" + hashedPassword + "', 150.0, " + System.currentTimeMillis() + ")");
                                
                                Log.d("AppDatabase", "✅ Demo user created successfully");
                            } catch (Exception e) {
                                Log.e("AppDatabase", "❌ Error creating demo user", e);
                                e.printStackTrace();
                            }
                        }
                    })
                    .build();
                }
            }
        }
        return instance;
    }

    public static AppDatabase getTestDatabase(Context context) {
        return Room.inMemoryDatabaseBuilder(
            context.getApplicationContext(),
            AppDatabase.class
        ).allowMainThreadQueries().build();
    }

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    /**
     * Ensures the demo user exists in the database.
     * This can be called to guarantee the demo user is available.
     */
    public static void ensureDemoUserExists(AppDatabase database) {
        executor.execute(() -> {
            try {
                User demoUser = database.userDao().getUserByUsername("test");
                if (demoUser == null) {
                    Log.d("AppDatabase", "Demo user not found, creating...");
                    String demoPassword = "123456";
                    String hashedPassword = User.hashPassword(demoPassword);
                    User user = new User(
                        "test",
                        "test@example.com",
                        hashedPassword
                    );
                    database.userDao().insertUser(user);
                    Log.d("AppDatabase", "✅ Demo user created via ensureDemoUserExists");
                } else {
                    Log.d("AppDatabase", "Demo user already exists");
                }
            } catch (Exception e) {
                Log.e("AppDatabase", "Error ensuring demo user exists", e);
            }
        });
    }
}

