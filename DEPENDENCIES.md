# EasyBudget - Dependencies Documentation

## Vue d'ensemble

Ce document décrit toutes les dépendances utilisées dans le projet EasyBudget et leurs justifications.

---

## Dépendances principales

### 1. AndroidX (Android Extensions Library)

#### androidx.appcompat:appcompat - 1.7.1
**Rôle** : Fournit les composants Android modernes compatibles avec les anciennes versions

**Utilisation** :
```kotlin
import androidx.appcompat.app.AppCompatActivity
```

**Justification** :
- Compatibilité rétroactive avec API niveau 14+
- Thèmes Material Design
- Widgets cohérents

---

### 2. Material Design 3

#### com.google.android.material:material - 1.13.0
**Rôle** : Composants Material Design 3 pour l'interface utilisateur

**Composants utilisés** :
- `MaterialButton` pour les boutons
- `TextInputLayout` et `TextInputEditText` pour les champs texte
- `MaterialCardView` pour les cartes
- `MaterialAlertDialogBuilder` pour les dialogues
- `FloatingActionButton` pour le bouton d'action flottant
- `Snackbar` pour les notifications

**Code exemple** :
```kotlin
// Button
com.google.android.material.button.MaterialButton

// Text Input
com.google.android.material.textfield.TextInputLayout
com.google.android.material.textfield.TextInputEditText

// Dialog
com.google.android.material.dialog.MaterialAlertDialogBuilder
```

---

### 3. Layout & UI

#### androidx.constraintlayout:constraintlayout - 2.2.1
**Rôle** : Layout flexible et performant

**Justification** :
- Permet des layouts complexes avec peu d'imbrication
- Meilleures performances
- Outils visuels dans Android Studio

---

#### androidx.activity:activity - 1.12.0
**Rôle** : API moderne pour Activity

**Utilisation** :
```kotlin
import androidx.activity.result.contract.ActivityResultContracts
```

---

#### androidx.fragment:fragment - 1.6.2
**Rôle** : Gestion des Fragments

**Note** : Bien que non utilisé actuellement, peut être utile pour des navigations futures

---

### 4. Récupération de listes

#### androidx.recyclerview:recyclerview - 1.3.2
**Rôle** : Affichage efficace des listes

**Utilisation** :
```kotlin
// Dans activity_main.xml
<androidx.recyclerview.widget.RecyclerView
    android:id="@+id/expensesList"
    ... />

// Adapter
class ExpenseAdapter : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>()
```

**Avantages** :
- Recyclage des vues
- Meilleures performances que ListView
- Flexibilité avec les LayoutManagers

---

### 5. Base de données

#### androidx.room:room-runtime - 2.6.1
**Rôle** : ORM pour SQLite

**Utilisation** :
```kotlin
@Entity(tableName = "users")
data class User(...)

@Dao
interface UserDao { ... }

@Database(entities = [User::class, Expense::class])
abstract class AppDatabase : RoomDatabase()
```

**Avantages** :
- SQL type-safe
- Gestion des migrations
- LiveData support natif
- Coroutines support

#### androidx.room:room-ktx - 2.6.1
**Rôle** : Extensions Kotlin pour Room

**Utilisation** :
```kotlin
// Permet l'utilisation avec Coroutines
suspend fun insertUser(user: User)
```

#### androidx.room:room-compiler - 2.6.1 (Annotation Processor)
**Rôle** : Génère le code Room à la compilation

**Configuration** :
```kotlin
kapt(libs.room.compiler)
```

---

### 6. Architecture & Réactivité

#### androidx.lifecycle:lifecycle-viewmodel - 2.7.0
**Rôle** : Gestion du cycle de vie des ViewModels

**Utilisation** :
```kotlin
class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository: UserRepository
}
```

**Avantages** :
- Résiste aux changements de configuration
- Mémorise l'état de l'UI
- Dépendances injectées proprement

#### androidx.lifecycle:lifecycle-livedata - 2.7.0
**Rôle** : Données observables

**Utilisation** :
```kotlin
val currentUser: LiveData<User?> = MutableLiveData()
currentUser.observe(this) { user ->
    // Update UI
}
```

#### androidx.lifecycle:lifecycle-runtime - 2.7.0
**Rôle** : Cycle de vie des composants

**Note** : Dépendance transitive d'autres libraries

#### androidx.lifecycle:lifecycle-runtime-ktx - 2.7.0
**Rôle** : Extensions Kotlin pour Lifecycle

**Utilisation** :
```kotlin
lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
    // Collect flows
}
```

---

### 7. Programmation Asynchrone

#### org.jetbrains.kotlinx:kotlinx-coroutines-android - 1.7.3
**Rôle** : Coroutines pour opérations asynchrones

**Utilisation** :
```kotlin
viewModelScope.launch {
    val result = userRepository.loginUser(username, password)
    // Update UI
}
```

**Avantages** :
- Syntaxe plus lisible que callbacks
- Gestion du contexte automatique
- Cancellation automatique avec viewModelScope

---

## Dépendances de test

### junit:junit - 4.13.2
**Rôle** : Framework de tests unitaires

**Utilisation** :
```kotlin
@Test
fun testAddExpense() { ... }
```

### androidx.test.ext:junit - 1.3.0
**Rôle** : Extensions JUnit pour Android

### androidx.test.espresso:espresso-core - 3.7.0
**Rôle** : Framework de tests UI/Instrumented

**Utilisation** :
```kotlin
onView(withId(R.id.addButton)).perform(click())
```

---

## Dépendances optionnelles (Non incluses actuellement)

### Recommandées pour le futur

#### Retrofit - HTTP Client
```kotlin
// Pour synchronisation cloud
dependencies {
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
}
```

#### Hilt - Dependency Injection
```kotlin
// Pour meilleure injection de dépendances
dependencies {
    implementation 'com.google.dagger:hilt-android:2.44'
    kapt 'com.google.dagger:hilt-compiler:2.44'
}
```

#### Datastore - Préférences modernes
```kotlin
// Remplaçant de SharedPreferences
dependencies {
    implementation 'androidx.datastore:datastore-preferences:1.0.0'
}
```

#### Timber - Logging
```kotlin
// Meilleur logging
dependencies {
    implementation 'com.jakewharton.timber:timber:5.0.1'
}
```

#### Coil - Image Loading
```kotlin
// Chargement d'images efficace
dependencies {
    implementation 'io.coil-kt:coil:2.4.0'
}
```

---

## Configuration Gradle

### build.gradle.kts - Plugins

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    kotlin("kapt") version "1.9.22"
}
```

**Justification** :
- `android.application` : Plugin Android
- `kotlin.android` : Support Kotlin
- `kapt` : Kotlin Annotation Processing Tool (pour Room)

### buildFeatures

```kotlin
buildFeatures {
    viewBinding = true
}
```

**Justification** :
- View Binding facilite l'accès aux vues
- Type-safe
- Pas besoin de findViewById()

### Version Catalog (libs.versions.toml)

Centralise toutes les versions pour faciliter les mises à jour

---

## Stratégie de mise à jour des dépendances

### Cycle de mise à jour

1. **Vérifier les nouvelles versions**
   ```bash
   ./gradlew dependencyUpdates
   ```

2. **Tester avec une version mineure d'abord**
   ```kotlin
   // Avant : 2.6.1
   // Après : 2.6.2 (patch)
   ```

3. **Tester complètement**
   ```bash
   ./gradlew test
   ./gradlew connectedAndroidTest
   ```

4. **Mettre à jour gradle/libs.versions.toml**

### Breaking Changes

Vérifier les changelogs pour les breaking changes potentiels

---

## Problèmes de dépendances courants

### 1. Conflit de versions

**Problème** : Deux dépendances demandent des versions différentes

**Solution** :
```kotlin
dependencies {
    implementation('com.example:lib') {
        exclude(group = 'com.conflicting', module = 'module')
    }
}
```

### 2. Multidex

**Problème** : "method ID not in range"

**Solution** :
```kotlin
android {
    defaultConfig {
        multiDexEnabled = true
    }
}

dependencies {
    implementation 'androidx.multidex:multidex:2.0.1'
}
```

### 3. Dépendance transitive non nécessaire

**Problème** : Taille d'APK augmente inutilement

**Solution** :
```kotlin
implementation('com.example:lib') {
    exclude(group = 'com.unnecessary')
}
```

---

## Comparaison avec alternatives

### Room vs Realm vs Schemaless SQLite

| Aspect | Room | Realm | SQLite |
|--------|------|-------|--------|
| Type-safe | ✅ | ✅ | ❌ |
| Coroutines | ✅ | ✅ | ❌ |
| LiveData | ✅ | ✅ | ❌ |
| Complexité | Moyenne | Basse | Haute |
| **Choix** | ✅ | Possible | Non |

**Raison du choix Room** :
- Standard Android
- Meilleure intégration avec AndroidX
- LiveData natif
- Communauté large

### LiveData vs Flow vs StateFlow

| Aspect | LiveData | Flow | StateFlow |
|--------|----------|------|-----------|
| Lifecycle-aware | ✅ | ❌ | Partial |
| Coroutines-first | ❌ | ✅ | ✅ |
| Backpressure | ❌ | ✅ | ✅ |
| **Choix** | ✅ | Possible | Possible |

**Raison du choix LiveData** :
- Plus simple pour MVP
- Lifecycle-aware (évite les fuites)
- Recommandé pour MVVM basique

---

## Conclusions et recommandations

### Forces actuelles ✅
- Stack modernes et maintenus
- Bien documentés
- Bonne performance

### Améliorations futures 🔄
- Ajouter Hilt pour l'injection de dépendances
- Migrer SharedPreferences vers DataStore
- Ajouter logging avec Timber
- Considérer Flow pour les données complexes

### Maintenance 🛠️
- Vérifier les mises à jour tous les 3 mois
- Tester les breaking changes
- Keeper les dépendances à jour mais stables

---

Pour plus d'information sur chaque dépendance, consulter :
- [Google Developers - Libraries](https://developer.android.com/jetpack)
- [Maven Central Repository](https://mvnrepository.com/)
- [Documentation officielle de chaque library](https://github.com/)
