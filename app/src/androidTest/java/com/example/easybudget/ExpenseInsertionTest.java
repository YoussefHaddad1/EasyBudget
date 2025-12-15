package com.example.easybudget;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.easybudget.data.database.AppDatabase;
import com.example.easybudget.data.entities.Expense;
import com.example.easybudget.data.entities.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Test d'intégration pour vérifier l'insertion d'une dépense dans la base de données.
 * 
 * L'objectif est de s'assurer que:
 * - L'objet Expense est bien enregistré
 * - Les données insérées sont correctement restituées lors de la lecture
 * - Aucune erreur n'intervient lors de l'opération
 */
@RunWith(AndroidJUnit4.class)
public class ExpenseInsertionTest {
    private AppDatabase database;
    private android.content.Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

    @Before
    public void setupDatabase() {
        // Créer une base de données en mémoire pour les tests
        database = AppDatabase.getTestDatabase(context);
    }

    @After
    public void closeDatabase() {
        database.close();
    }

    @Test
    public void testExpenseInsertion_SuccessfullyInserted() {
        // GIVEN: Créer un utilisateur d'abord (en raison de la clé étrangère)
        User user = new User(
            1,
            "testuser",
            "test@example.com",
            User.hashPassword("password123"),
            150.0,
            System.currentTimeMillis()
        );
        database.userDao().insertUser(user);

        // WHEN: Insérer une dépense
        Expense expense = new Expense(
            0,
            user.getId(),
            "Lunch at restaurant",
            25.50,
            "Nourriture",
            System.currentTimeMillis(),
            System.currentTimeMillis()
        );
        long insertedId = database.expenseDao().insertExpense(expense);

        // THEN: Vérifier que l'insertion a réussi
        assertNotNull("L'insertion devrait retourner un ID non null", insertedId);
        assertTrue("L'ID inséré devrait être positif", insertedId > 0);
    }

    @Test
    public void testExpenseInsertion_DataRetrievalCorrect() {
        // GIVEN: Créer un utilisateur et insérer une dépense
        User user = new User(
            2,
            "testuser2",
            "test2@example.com",
            User.hashPassword("password123"),
            150.0,
            System.currentTimeMillis()
        );
        database.userDao().insertUser(user);

        Expense originalExpense = new Expense(
            0,
            user.getId(),
            "Transport bus ticket",
            5.00,
            "Transport",
            System.currentTimeMillis(),
            System.currentTimeMillis()
        );
        database.expenseDao().insertExpense(originalExpense);

        // WHEN: Récupérer la dépense par ID (via LiveData)
        List<Expense> retrievedExpenses = database.expenseDao().getUserExpensesSync(user.getId());
        Expense retrievedExpense = retrievedExpenses.isEmpty() ? null : retrievedExpenses.get(0);

        // THEN: Vérifier que les données sont correctes
        assertNotNull("La dépense récupérée ne devrait pas être null", retrievedExpense);
        assertEquals(
            "L'ID utilisateur devrait correspondre",
            user.getId(),
            retrievedExpense.getUserId()
        );
        assertEquals(
            "Le titre de la dépense devrait correspondre",
            "Transport bus ticket",
            retrievedExpense.getTitle()
        );
        assertEquals(
            "Le montant de la dépense devrait correspondre",
            5.00,
            retrievedExpense.getAmount(),
            0.01
        );
        assertEquals(
            "La catégorie devrait correspondre",
            "Transport",
            retrievedExpense.getCategory()
        );
    }

    @Test
    public void testMultipleExpensesInsertion() {
        // GIVEN: Créer un utilisateur
        User user = new User(
            3,
            "testuser3",
            "test3@example.com",
            User.hashPassword("password123"),
            150.0,
            System.currentTimeMillis()
        );
        database.userDao().insertUser(user);

        // WHEN: Insérer plusieurs dépenses
        List<Expense> expenses = new ArrayList<>();
        expenses.add(new Expense(user.getId(), "Grocery", 30.0, "Nourriture", System.currentTimeMillis()));
        expenses.add(new Expense(user.getId(), "Movie", 15.0, "Loisir", System.currentTimeMillis()));
        expenses.add(new Expense(user.getId(), "Gas", 50.0, "Transport", System.currentTimeMillis()));
        
        List<Long> insertedIds = new ArrayList<>();
        for (Expense expense : expenses) {
            insertedIds.add(database.expenseDao().insertExpense(expense));
        }

        // THEN: Vérifier que toutes les insertions ont réussi
        assertEquals("Trois dépenses devraient être insérées", 3, insertedIds.size());
        for (long id : insertedIds) {
            assertTrue("Chaque ID inséré devrait être positif", id > 0);
        }

        // ET: Récupérer toutes les dépenses de l'utilisateur et vérifier le nombre
        List<Expense> userExpenses = database.expenseDao().getUserExpensesSync(user.getId());
        assertEquals("L'utilisateur devrait avoir 3 dépenses", 3, userExpenses.size());
    }

    @Test
    public void testExpenseInsertion_NoErrorOnValidData() {
        // GIVEN: Créer un utilisateur
        User user = new User(
            4,
            "testuser4",
            "test4@example.com",
            User.hashPassword("password123"),
            150.0,
            System.currentTimeMillis()
        );
        database.userDao().insertUser(user);

        // WHEN & THEN: L'insertion ne devrait lever aucune exception
        try {
            Expense expense = new Expense(
                user.getId(),
                "Valid expense",
                100.0,
                "Autre",
                System.currentTimeMillis()
            );
            database.expenseDao().insertExpense(expense);
        } catch (Exception e) {
            throw new AssertionError("L'insertion ne devrait pas lever d'exception", e);
        }
    }

    @Test
    public void testExpenseInsertion_WithDifferentCategories() {
        // GIVEN: Créer un utilisateur
        User user = new User(
            5,
            "testuser5",
            "test5@example.com",
            User.hashPassword("password123"),
            150.0,
            System.currentTimeMillis()
        );
        database.userDao().insertUser(user);

        // WHEN: Insérer des dépenses avec différentes catégories
        String[] categories = {"Nourriture", "Transport", "Loisir", "Autre"};
        List<Expense> expenses = new ArrayList<>();
        for (int index = 0; index < categories.length; index++) {
            expenses.add(new Expense(
                user.getId(),
                "Expense " + index,
                (10 * (index + 1)) * 1.0,
                categories[index],
                System.currentTimeMillis() + index * 1000L // Décalage pour ordre prévisible
            ));
        }

        List<Long> insertedIds = new ArrayList<>();
        for (Expense expense : expenses) {
            insertedIds.add(database.expenseDao().insertExpense(expense));
        }

        // THEN: Vérifier que toutes les insertions ont réussi
        assertEquals("Quatre dépenses de catégories différentes devraient être insérées", 4, insertedIds.size());
        
        // ET: Vérifier que les catégories sont correctes (elles sont retournées en ordre DESC)
        List<Expense> userExpenses = database.expenseDao().getUserExpensesSync(user.getId());
        assertEquals("L'utilisateur devrait avoir 4 dépenses", 4, userExpenses.size());
        
        // Vérifier que chaque catégorie existe
        Set<String> categoriesInDb = new HashSet<>();
        for (Expense expense : userExpenses) {
            categoriesInDb.add(expense.getCategory());
        }
        for (String category : categories) {
            assertTrue("La catégorie " + category + " devrait être dans la base de données", categoriesInDb.contains(category));
        }
    }
}

