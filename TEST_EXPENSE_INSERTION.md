# Test d'Insertion d'Expense - Documentation

## Objectif

Créer un test automatique pour vérifier que l'insertion d'une dépense dans la base de données fonctionne correctement.

## Cas testés

Le test `ExpenseInsertionTest.kt` valide les points suivants:

### 1. **testExpenseInsertion_SuccessfullyInserted**
   - Vérifie que l'insertion d'une dépense retourne un ID valide
   - Confirme que l'opération ne génère pas d'erreur
   - Assure que l'ID retourné est positif

### 2. **testExpenseInsertion_DataRetrievalCorrect**
   - Insère une dépense dans la base de données
   - Récupère la dépense via son ID
   - Valide que tous les champs correspondent:
     - `userId`
     - `title`
     - `amount`
     - `category`
     - `date`

### 3. **testMultipleExpensesInsertion**
   - Teste l'insertion de plusieurs dépenses pour un même utilisateur
   - Vérifie que toutes les insertions réussissent
   - Confirme que le nombre de dépenses est correct en lecture

### 4. **testExpenseInsertion_NoErrorOnValidData**
   - S'assure qu'aucune exception n'est levée lors d'une insertion valide
   - Teste avec des données valides complètes

### 5. **testExpenseInsertion_WithDifferentCategories**
   - Teste l'insertion de dépenses avec différentes catégories
   - Valide que chaque catégorie est correctement stockée et restituée
   - Catégories testées: Nourriture, Transport, Loisir, Autre

## Configuration du test

### Base de données
- Utilise une base de données **en mémoire** pour les tests (plus rapide, isolation)
- Crée les tables nécessaires automatiquement via Room

### Dépendances ajoutées
```
androidTestImplementation(libs.room.testing)
androidTestImplementation(libs.kotlin.test)
androidTestImplementation(libs.ext.junit)
```

### Exécution
Pour exécuter les tests, utilisez:
```bash
./gradlew connectedAndroidTest
```

## Points clés validés

✓ L'objet `Expense` est bien enregistré  
✓ Les données insérées sont correctement restituées lors de la lecture  
✓ Aucune erreur n'intervient lors de l'opération  
✓ Les opérations CRUD sur les dépenses fonctionnent correctement  
✓ Les clés étrangères (relation User-Expense) sont respectées  

## Structure du test

```kotlin
@RunWith(AndroidJUnit4::class)
class ExpenseInsertionTest {
    // Setup/Teardown
    @Before fun setupDatabase()
    @After fun closeDatabase()
    
    // Tests
    @Test fun testExpenseInsertion_SuccessfullyInserted()
    @Test fun testExpenseInsertion_DataRetrievalCorrect()
    @Test fun testMultipleExpensesInsertion()
    @Test fun testExpenseInsertion_NoErrorOnValidData()
    @Test fun testExpenseInsertion_WithDifferentCategories()
}
```

## Résultats attendus

Tous les tests doivent passer avec succès:
- ✅ 5/5 tests réussis
- ⏱️ Durée estimée: ~2-3 secondes par test
- 🔒 Isolation totale entre les tests (base de données en mémoire)
