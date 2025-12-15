# EasyBudget - Installation & Setup Guide

## Table des matières
1. [Prérequis](#prérequis)
2. [Installation depuis le code source](#installation-depuis-le-code-source)
3. [Configuration de l'environnement](#configuration-de-lenvironnement)
4. [Build de l'application](#build-de-lapplication)
5. [Exécution](#exécution)
6. [Troubleshooting](#troubleshooting)

---

## Prérequis

### Systèmes supportés
- **Windows** 10/11
- **macOS** 10.14+
- **Linux** (Ubuntu 18.04+)

### Logiciels requis

1. **Android Studio**
   - Version : Giraffe (2022.3.1) ou supérieur
   - Télécharger depuis : https://developer.android.com/studio
   - Taille : ~1 GB

2. **Java Development Kit (JDK)**
   - Version : 11 ou supérieur
   - Inclus avec Android Studio
   - Ou : https://www.oracle.com/java/technologies/javase-jdk11-downloads.html

3. **Android SDK**
   - API Level : 25 (Android 7.0) minimum
   - Target : API Level 36 (Android 15)
   - Installé automatiquement avec Android Studio

4. **Git** (optionnel)
   - Télécharger depuis : https://git-scm.com/downloads

### Système requis minimum
- **RAM** : 4 GB (8 GB recommandé)
- **Espace disque** : 10 GB libre
- **Processeur** : Intel i5 ou équivalent

---

## Installation depuis le code source

### Méthode 1 : Via Git (Recommandé)

```bash
# Cloner le repository
git clone https://github.com/yourusername/EasyBudget.git
cd EasyBudget

# Vérifier la branche
git branch -a
```

### Méthode 2 : Téléchargement ZIP

1. Aller sur https://github.com/yourusername/EasyBudget
2. Cliquer sur "Code" → "Download ZIP"
3. Extraire le fichier ZIP
4. Ouvrir le dossier

---

## Configuration de l'environnement

### Étape 1 : Ouvrir le projet dans Android Studio

```
File → Open → Sélectionner le dossier EasyBudget
```

### Étape 2 : Configuration du SDK

1. **Vérifier les SDK installés**
   ```
   File → Settings → Appearance & Behavior → System Settings → Android SDK
   ```

2. **Installer les SDK manquants**
   - Onglet "SDK Platforms"
   - Cocher "Android 7.0 (API 25)"
   - Cocher "Android 15 (API 36)"
   - Cliquer "Apply" → "OK"

3. **Installer les SDK Tools**
   - Onglet "SDK Tools"
   - Vérifier que "Android SDK Build-Tools" est coché
   - "Android SDK Platform-Tools" doit être présent

### Étape 3 : Configuration du JDK

1. **Vérifier la configuration JDK**
   ```
   File → Project Structure → SDK Location
   ```

2. **Si JDK est manquant**
   - Cliquer sur le bouton browse
   - Naviguer vers le JDK installé
   - OU laisser Android Studio l'installer automatiquement

### Étape 4 : Synchroniser Gradle

```
File → Sync Now
```

Ou attendre que Android Studio propose de synchroniser automatiquement.

Gradle synchronisera :
- Toutes les dépendances
- Générrera les fichiers nécessaires
- Construira les indices

---

## Build de l'application

### Étape 1 : Build du projet

**Option 1 : Via le menu**
```
Build → Make Project
```

**Option 2 : Via le clavier**
```
Ctrl + F9 (Windows/Linux)
Cmd + F9 (macOS)
```

**Option 3 : Via Gradle**
```bash
./gradlew build
```

### Étape 2 : Résoudre les erreurs

Si vous rencontrez des erreurs :

1. **Erreur de Gradle**
   ```bash
   ./gradlew clean build
   ```

2. **Invalider les caches**
   ```
   File → Invalidate Caches / Restart → Invalidate and Restart
   ```

3. **Mettre à jour Gradle**
   ```
   File → Project Structure → Project → Gradle Version
   ```

### Étape 3 : Vérifier le build

```
Build → Analyze APK
```

Ou vérifier dans le dossier :
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## Exécution

### Option 1 : Exécuter sur un émulateur

#### Créer un émulateur

1. **Ouvrir Android Virtual Device Manager**
   ```
   Tools → Device Manager
   ```

2. **Créer un nouvel appareil**
   ```
   Device Manager → Create device
   ```

3. **Configuration recommandée**
   - Modèle : Pixel 5
   - Système : Android 10 (API 30) ou supérieur
   - RAM : 2 GB
   - Stockage : 100 MB

4. **Lancer l'émulateur**
   ```
   Click Play button next to device
   ```

#### Lancer l'application sur l'émulateur

**Via Android Studio**
```
Run → Run 'app'
Ou Shift + F10
```

**Via ligne de commande**
```bash
./gradlew installDebug
./gradlew run
```

### Option 2 : Exécuter sur un appareil physique

#### Activer le mode développeur

**Android 7.0 - 10**
1. Aller à Paramètres → À propos du téléphone
2. Appuyer 7 fois sur "Numéro de build"
3. Options pour développeurs apparaît dans Paramètres

**Android 11+**
1. Aller à Paramètres → À propos du téléphone → Informations avancées
2. Appuyer 7 fois sur "Numéro de version"

#### Activer le débogage USB

1. Aller à Paramètres → Options pour développeurs
2. Activer "Débogage USB"
3. Connecter le téléphone via USB
4. Accepter le dialogue de débogage USB

#### Lancer l'application

**Via Android Studio**
1. Sélectionner votre appareil dans la liste
2. Cliquer sur Run

**Via ligne de commande**
```bash
adb devices  # Vérifier que l'appareil est connecté
./gradlew installDebug
```

### Vérifier l'installation

1. L'application "EasyBudget" doit apparaître sur l'appareil
2. Cliquer pour lancer
3. Vous devriez voir l'écran de démarrage

---

## Troubleshooting

### Erreurs courantes et solutions

#### 1. "Gradle sync failed"

**Cause** : Problème de configuration Gradle

**Solutions** :
```bash
# Nettoyer les caches
./gradlew clean
./gradlew sync

# Ou dans Android Studio
Build → Clean Project
File → Invalidate Caches / Restart
```

#### 2. "SDK not found"

**Cause** : SDK Android non configuré

**Solutions** :
1. File → Project Structure
2. SDK Location → télécharger les SDK manquants
3. Accepter les licences :
```bash
android/tools/bin/sdkmanager --licenses
```

#### 3. "Cannot find symbol: class R"

**Cause** : Ressources non générées

**Solutions** :
```bash
./gradlew clean build
File → Invalidate Caches / Restart
```

#### 4. "Emulator not starting"

**Cause** : Problème de virtualisation

**Solutions** :
- Vérifier que la virtualisation est activée dans le BIOS
- Augmenter la RAM de l'émulateur
- Essayer un autre modèle d'appareil

#### 5. "Device not recognized"

**Cause** : Problème de connexion USB

**Solutions** :
```bash
adb kill-server
adb start-server
adb devices  # Doit afficher votre appareil
```

#### 6. "Build failed with error"

**Solutions étape par étape** :
1. Vérifier les erreurs dans la console
2. Nettoyer le projet
```bash
./gradlew clean
```
3. Reconstruire
```bash
./gradlew build
```
4. Si toujours erreur : File → Invalidate Caches / Restart

---

## Tests après installation

### Vérifier que tout fonctionne

1. **Lancer l'application**
   - Écran de démarrage (2 sec) ✓
   - Écran d'authentification ✓

2. **Tester l'inscription**
   - Créer un nouveau compte ✓
   - Vérifications d'erreur ✓
   - Connexion automatique ✓

3. **Tester la fonctionnalité principale**
   - Ajouter une dépense ✓
   - Liste mise à jour ✓
   - Budget visible ✓

4. **Tester la déconnexion**
   - Bouton logout fonctionne ✓
   - Retour à l'auth screen ✓

---

## Configuration recommandée pour développement

### Paramètres Android Studio

1. **Memory**
   ```
   File → Settings → Appearance & Behavior → System Settings → Memory Settings
   IDE Max Heap Size: 2048 MB
   ```

2. **Gradle**
   ```
   File → Settings → Build, Execution, Deployment → Gradle
   ☑ Offline mode (optionnel pour développement rapide)
   ☑ Build cache
   ```

3. **Compiler**
   ```
   File → Settings → Build, Execution, Deployment → Compiler
   ☑ Parallel compilation
   ☑ Compile independent modules in parallel
   ```

---

## Commandes utiles Gradle

```bash
# Build
./gradlew build                    # Build complet
./gradlew assembleDebug            # Build APK debug
./gradlew assembleRelease          # Build APK release

# Test
./gradlew test                     # Run unit tests
./gradlew connectedAndroidTest     # Run instrumented tests

# Nettoyage
./gradlew clean                    # Supprimer les builds précédents
./gradlew cleanBuild               # Nettoyer le build folder

# Installation
./gradlew installDebug             # Installer sur l'appareil
./gradlew installRelease           # Installer la version release

# Autres
./gradlew tasks                    # Lister toutes les tâches
./gradlew dependencies             # Afficher les dépendances
```

---

## Support supplémentaire

### Documentation Android
- [Android Developer Documentation](https://developer.android.com/docs)
- [Kotlin Language Docs](https://kotlinlang.org/docs/home.html)
- [Room Database](https://developer.android.com/training/data-storage/room)

### Community
- [Stack Overflow - Android Tag](https://stackoverflow.com/questions/tagged/android)
- [Reddit - r/androiddev](https://www.reddit.com/r/androiddev/)
- [Android Developers Community](https://developer.android.com/community)

### Outils utiles
- [Android Device Monitor](https://developer.android.com/tools/devices)
- [Android Profiler](https://developer.android.com/tools/profiler)
- [Layout Inspector](https://developer.android.com/tools/layout-inspector)

---

## Prochaines étapes

Après l'installation réussie :

1. ✅ Consulter [GUIDE_UTILISATION.md](GUIDE_UTILISATION.md) pour l'utilisation
2. ✅ Consulter [ARCHITECTURE.md](ARCHITECTURE.md) pour la structure du code
3. ✅ Consulter [README.md](README.md) pour les caractéristiques
4. ✅ Explorer le code source et commencer à développer

---

Bonne installation ! 🚀
