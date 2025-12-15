# EasyBudget - Student Expense Tracker

## Description
EasyBudget est une application Android simple et légère dédiée à la gestion des dépenses étudiantes. Elle permet aux utilisateurs de suivre leurs dépenses quotidiennes avec un indicateur de budget visuel (vert/orange/rouge).

## Caractéristiques principales

### 1. Authentification
- **Inscription** : Créer un nouveau compte avec username, email et mot de passe
- **Connexion** : Accéder à son espace personnel avec ses identifiants
- Validation des données (email, longueur du mot de passe, etc.)
- Stockage sécurisé des mots de passe avec hachage SHA-256

### 2. Gestion des Dépenses (CRUD)
- **Ajouter** : Créer une nouvelle dépense avec :
  - Titre (ex: "Café", "Taxi", "Sandwich")
  - Montant
  - Catégorie (Nourriture, Transport, Loisir, Autre)
  - Date
- **Consulter** : Voir la liste de toutes ses dépenses triées par date (plus récentes en premier)
- **Modifier** : Éditer une dépense existante
- **Supprimer** : Supprimer une dépense

### 3. Indicateur de Budget Hebdomadaire
- **Définir un plafond** : Fixer un budget hebdomadaire (par défaut 150 TND)
- **Visualiser le statut** :
  - 🟢 **Vert** : Dépenses ≤ 70% du budget (On track)
  - 🟠 **Orange** : Dépenses entre 70% et 95% du budget (Getting close)
  - 🔴 **Rouge** : Dépenses > 95% du budget (Over budget)
- Affichage du total hebdomadaire et du plafond

### 4. Stockage Local
- Base de données **Room/SQLite** pour persistence hors ligne
- Sécurité des données utilisateur
- Pas de connexion internet nécessaire

## Architecture

### Structure du Projet
```
app/
├── src/main/java/com/example/easybudget/
│   ├── data/
│   │   ├── dao/
│   │   │   ├── UserDao.kt
│   │   │   └── ExpenseDao.kt
│   │   ├── database/
│   │   │   └── AppDatabase.kt
│   │   ├── entities/
│   │   │   ├── User.kt
│   │   │   └── Expense.kt
│   │   └── repository/
│   │       ├── UserRepository.kt
│   │       └── ExpenseRepository.kt
│   ├── ui/
│   │   ├── activity/
│   │   │   ├── SplashActivity.kt
│   │   │   ├── AuthActivity.kt
│   │   │   └── MainActivity.kt
│   │   ├── adapter/
│   │   │   └── ExpenseAdapter.kt
│   │   └── viewmodel/
│   │       ├── AuthViewModel.kt
│   │       └── ExpenseViewModel.kt
│   └── utils/
│       ├── CategoryManager.kt
│       └── SharedPreferencesHelper.kt
├── res/
│   ├── layout/
│   │   ├── activity_splash.xml
│   │   ├── activity_auth.xml
│   │   ├── activity_main.xml
│   │   ├── dialog_expense.xml
│   │   ├── dialog_budget.xml
│   │   └── item_expense.xml
│   └── values/
│       ├── colors.xml
│       └── strings.xml
```

### Technologie utilisées
- **Kotlin** pour le langage principal
- **AndroidX** pour les composants modernes
- **Room** pour la base de données locale
- **LiveData** pour la réactivité de l'UI
- **MVVM** pour l'architecture
- **Material Design 3** pour l'interface utilisateur
- **Coroutines** pour les opérations asynchrones

## Installation et Configuration

### Prérequis
- Android Studio Giraffe ou supérieur
- SDK Android 25 ou supérieur
- JDK 11 ou supérieur

### Étapes d'installation

1. **Cloner le projet**
```bash
git clone <repository-url>
cd EasyBudget
```

2. **Ouvrir le projet dans Android Studio**
- File → Open → Sélectionner le dossier du projet

3. **Builder le projet**
- Build → Make Project
- Ou Ctrl+F9

4. **Exécuter l'application**
- Run → Run 'app'
- Ou Shift+F10
- Sélectionner un émulateur ou appareil connecté

## Utilisation

### Première utilisation
1. **Écran de démarrage** : Logo EasyBudget (2 secondes)
2. **Inscription** : 
   - Entrer username, email, mot de passe
   - Confirmer le mot de passe
   - Cliquer sur "Sign Up"
3. **Connexion** : Entrer les identifiants et cliquer "Sign In"

### Gestion des dépenses
1. **Ajouter une dépense** : Cliquer sur le bouton FAB (+)
2. **Remplir les détails** : 
   - Titre, Montant, Catégorie, Date
   - Cliquer "Save"
3. **Modifier** : Cliquer l'icône Éditer (crayon) sur une dépense
4. **Supprimer** : Cliquer l'icône Supprimer (corbeille) et confirmer
5. **Définir le budget** : Cliquer l'icône Paramètres (engrenage)

### Indicateurs visuels
- **Barre colorée** au-dessus des dépenses indique le statut du budget
- **Texte** affiche le statut exact (On track, Getting close, Over budget)

## Base de données

### Entités principales

#### User
```kotlin
data class User(
    val id: Int,
    val username: String,
    val email: String,
    val passwordHash: String, // SHA-256
    val weeklyBudgetLimit: Double = 150.0,
    val createdAt: Long = System.currentTimeMillis()
)
```

#### Expense
```kotlin
data class Expense(
    val id: Int,
    val userId: Int,
    val title: String,
    val amount: Double,
    val category: String, // Nourriture, Transport, Loisir, Autre
    val date: Long, // Milliseconds
    val createdAt: Long = System.currentTimeMillis()
)
```

## Configuration Gradle

### Dépendances principales
- **Room** : 2.6.1
- **Lifecycle** : 2.7.0
- **Coroutines** : 1.7.3
- **Material Design** : 1.13.0
- **RecyclerView** : 1.3.2

## Fonctionnalités futures possibles
- Graphiques de dépenses
- Export de données (CSV, PDF)
- Notifications de dépassement de budget
- Catégories personnalisées
- Synchronisation cloud
- Mode sombre amélioré
- Statistiques mensuelles/annuelles

## Troubleshooting

### Erreur de compilation
- Nettoyer le projet : Build → Clean Project
- Invalider les caches : File → Invalidate Caches / Restart

### Problèmes de base de données
- La base de données est créée automatiquement à la première exécution
- Les données sont stockées dans `/data/data/com.example.easybudget/databases/`

### Pas de dépenses affichées
- Vérifier que vous êtes connecté
- Vérifier la date sélectionnée est dans la semaine courante

## Licence
Ce projet est fourni à titre d'exemple éducatif.

## Support
Pour toute question ou bug report, créer une issue dans le repository.
