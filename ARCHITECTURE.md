# EasyBudget - Architecture Techniques

## Vue d'ensemble de l'architecture

EasyBudget utilise une architecture **MVVM (Model-View-ViewModel)** combinée avec un pattern **Repository** pour l'accès aux données. Cette approche garantit une séparation claire des responsabilités et facilite les tests.

```
┌─────────────────────────────────────────────────────────────────┐
│                         UI Layer (Activities/Fragments)          │
│                    ┌──────────────┐  ┌──────────────┐            │
│                    │ AuthActivity │  │ MainActivity │            │
│                    └──────────────┘  └──────────────┘            │
└────────────────────────────┬─────────────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────────────┐
│                      ViewModel Layer                              │
│              ┌──────────────┐  ┌──────────────┐                  │
│              │AuthViewModel │  │ExpenseViewModel│                │
│              └──────────────┘  └──────────────┘                  │
└────────────────────────────┬─────────────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────────────┐
│                     Repository Layer                              │
│            ┌──────────────┐  ┌──────────────┐                   │
│            │UserRepository│  │ExpenseRepository│                │
│            └──────────────┘  └──────────────┘                   │
└────────────────────────────┬─────────────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────────────┐
│                      Data Access Layer (DAOs)                     │
│              ┌──────────────┐  ┌──────────────┐                  │
│              │   UserDAO    │  │  ExpenseDAO  │                  │
│              └──────────────┘  └──────────────┘                  │
└────────────────────────────┬─────────────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────────────┐
│                    Database Layer (Room)                          │
│                      AppDatabase                                  │
│              ┌──────────────┐  ┌──────────────┐                  │
│              │Users Table   │  │ Expenses Table│                 │
│              └──────────────┘  └──────────────┘                  │
└─────────────────────────────────────────────────────────────────┘
```

## Composants principaux

### 1. UI Layer (Couche Présentation)

#### Activities
- **SplashActivity** : Écran de démarrage avec délai
- **AuthActivity** : Authentification (Login/Register)
- **MainActivity** : Écran principal avec liste des dépenses

#### Adapters
- **ExpenseAdapter** : Affiche la liste des dépenses dans RecyclerView

#### ViewModels
- **AuthViewModel** : Gère la logique d'authentification
- **ExpenseViewModel** : Gère la logique des dépenses

### 2. Data Layer (Couche Données)

#### Entities (Models)
```kotlin
// User entity
@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Int,
    val username: String,
    val email: String,
    val passwordHash: String,
    val weeklyBudgetLimit: Double,
    val createdAt: Long
)

// Expense entity
@Entity(tableName = "expenses", foreignKeys = [...])
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int,
    val userId: Int,
    val title: String,
    val amount: Double,
    val category: String,
    val date: Long,
    val createdAt: Long
)
```

#### DAOs (Data Access Objects)
- **UserDao** : Opérations CRUD sur les utilisateurs
- **ExpenseDao** : Opérations CRUD sur les dépenses

#### Repositories
- **UserRepository** : Couche métier pour la gestion des utilisateurs
- **ExpenseRepository** : Couche métier pour la gestion des dépenses

#### Database
- **AppDatabase** : Classe Room principale

### 3. Utilities et Helpers

- **SharedPreferencesHelper** : Gestion de la session utilisateur
- **CategoryManager** : Gestion des catégories
- **DateFormatter** : Formatage des dates
- **ValidationUtils** : Validation des données
- **AppConfig** : Configuration centralisée

## Flux de données

### Flux d'authentification

```
User Input (AuthActivity)
    ↓
AuthViewModel.login() ou register()
    ↓
UserRepository
    ↓
UserDAO
    ↓
Database (Room/SQLite)
    ↓
Result (Success/Failure)
    ↓
LiveData (AuthState)
    ↓
UI Update (Navigation ou Error)
```

### Flux de gestion des dépenses

```
User Action (MainActivity)
    ↓
ExpenseViewModel.addExpense() / updateExpense() / deleteExpense()
    ↓
ExpenseRepository
    ↓
ExpenseDAO
    ↓
Database (Room/SQLite)
    ↓
LiveData Update
    ↓
RecyclerView Update
    ↓
UI Refresh
```

## Pattern et principes utilisés

### 1. MVVM (Model-View-ViewModel)
- **Model** : Entities (User, Expense)
- **View** : Activities et Fragments
- **ViewModel** : AuthViewModel, ExpenseViewModel

Avantages :
- Logique UI séparée de la logique métier
- Résiste aux changements de configuration
- Testable indépendamment

### 2. Repository Pattern
- Interface entre ViewModel et Data Layer
- Abstrait les sources de données
- Facilite les tests et le changement de source de données

```kotlin
class UserRepository(private val userDao: UserDao) {
    suspend fun registerUser(...): Result<User> { ... }
    suspend fun loginUser(...): Result<User> { ... }
}
```

### 3. LiveData et Observers
- Réactivité automatique de l'UI
- Gestion du cycle de vie
- Pas de fuites mémoire

```kotlin
val expenses: LiveData<List<Expense>> = MutableLiveData()
expenses.observe(this) { expenses ->
    adapter.submitList(expenses)
}
```

### 4. Coroutines
- Opérations asynchrones simples
- Pas de callbacks
- Gestion de contexte

```kotlin
viewModelScope.launch {
    val result = userRepository.loginUser(username, password)
    // Update UI
}
```

## Sécurité

### Authentification
- **Hachage des mots de passe** : SHA-256
- **Validation des entrées** : Email, longueur du mot de passe
- **SharedPreferences** : Stockage sécurisé de la session

### Base de données
- **Foreign Keys** : Intégrité référentielle
- **Cascade Delete** : Suppression en cascade des dépenses utilisateur
- **Encryption** : Recommandée via SQLCipher (non implémentée actuellement)

## Tests

### Tests unitaires recommandés
```kotlin
// ViewModel tests
@Test
fun testLoginSuccess() { ... }

@Test
fun testLoginFailure() { ... }

// Repository tests
@Test
fun testAddExpense() { ... }

// DAO tests
@Test
fun testInsertUser() { ... }
```

## Performances

### Optimisations appliquées
- **Lazy loading** avec Room
- **Queries optimisées** avec @Query annotations
- **RecyclerView** avec notifyDataSetChanged()
- **Coroutines** pour les opérations asynchrones

### Recommandations futures
- DiffUtil pour RecyclerView
- Paging pour grandes listes
- WorkManager pour tâches programmées
- Caching stratégique

## Maintenance et évolution

### Ajouter une nouvelle feature

1. **Créer l'Entity**
```kotlin
@Entity(tableName = "budgets")
data class BudgetHistory(...)
```

2. **Créer le DAO**
```kotlin
@Dao
interface BudgetHistoryDao { ... }
```

3. **Ajouter au Database**
```kotlin
@Database(entities = [..., BudgetHistory::class])
abstract class AppDatabase : RoomDatabase()
```

4. **Créer le Repository**
```kotlin
class BudgetRepository(private val dao: BudgetHistoryDao)
```

5. **Ajouter au ViewModel**
6. **Créer l'UI**

## Troubleshooting

### Erreurs courantes

#### "Entity is missing a primary key"
- Ajouter `@PrimaryKey` à l'Entity

#### "Cannot find table in database"
- Vérifier que l'Entity est dans `@Database(entities = [...])`
- Incrémenter la version de la DB

#### "LiveData never emits value"
- Vérifier que l'Observer est actif (on resume)
- Vérifier que la requête retourne des données

## Ressources

- [Room Database](https://developer.android.com/training/data-storage/room)
- [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [LiveData](https://developer.android.com/topic/libraries/architecture/livedata)
- [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Material Design 3](https://m3.material.io/)
