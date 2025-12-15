# EasyBudget - Quick Start Guide

## ⚡ Démarrage rapide (5 minutes)

### Étape 1 : Cloner et ouvrir (1 min)
```bash
git clone https://github.com/yourusername/EasyBudget.git
```

Puis dans Android Studio : **File → Open → Sélectionner EasyBudget**

### Étape 2 : Attendre la synchronisation Gradle (2 min)
- Android Studio téléchargera les dépendances
- Patientez jusqu'à voir "Gradle build finished"

### Étape 3 : Lancer l'application (1 min)

**Option A - Émulateur** :
1. Tools → Device Manager → Créer ou Lancer un appareil
2. Run → Run 'app' (ou Shift+F10)

**Option B - Téléphone** :
1. Connecter le téléphone via USB
2. Activer le débogage USB dans Paramètres
3. Run → Run 'app'

### Étape 4 : Tester (1 min)
1. ✅ Vous voyez l'écran de démarrage
2. ✅ Créez un compte
3. ✅ Ajoutez une dépense
4. ✅ Voir le budget mis à jour

**Bravo ! L'app fonctionne ! 🎉**

---

## 📱 Tester rapidement les fonctionnalités

### Créer un compte test
```
Username : testuser
Email    : test@example.com
Password : password123
```

### Ajouter une dépense test
```
Title    : Café
Amount   : 5.50
Category : Nourriture
Date     : Aujourd'hui
```

### Vérifier le budget
- La barre devrait être **verte** (On track)
- Ajouter plus de dépenses pour voir orange/rouge

---

## 🐛 Problèmes courants

### Gradle sync failed ?
```bash
./gradlew clean
./gradlew build
```

### Émulateur n'apparaît pas ?
```bash
adb kill-server
adb start-server
adb devices
```

### Erreurs de compilation ?
```
File → Invalidate Caches / Restart
```

---

## 📚 Documents à consulter

| Document | Temps | Contenu |
|----------|-------|---------|
| [INSTALLATION.md](INSTALLATION.md) | 10 min | Setup complet |
| [GUIDE_UTILISATION.md](GUIDE_UTILISATION.md) | 20 min | Comment utiliser |
| [ARCHITECTURE.md](ARCHITECTURE.md) | 15 min | Structure du code |
| [README.md](README.md) | 10 min | Vue d'ensemble |

---

## 🔧 Structure de base

```
app/src/main/
├── java/
│   └── com/example/easybudget/
│       ├── data/          (Base de données)
│       ├── ui/            (Écrans)
│       └── utils/         (Utilitaires)
└── res/
    ├── layout/           (Designs XML)
    └── values/           (Couleurs, textes)
```

---

## 💡 Tips de développement

### Vue Binding
```kotlin
// ✅ Utiliser toujours ça
val binding = ActivityMainBinding.inflate(layoutInflater)
binding.button.setOnClickListener { }

// ❌ Pas ça
val button = findViewById(R.id.button)
```

### LiveData Observer
```kotlin
viewModel.data.observe(this) { value ->
    // L'UI se met à jour automatiquement
}
```

### Coroutines
```kotlin
viewModelScope.launch {
    // Exécution asynchrone
    val result = repository.getData()
}
```

---

## ✅ Checklist après installation

- [ ] Gradle synchronisé sans erreurs
- [ ] Émulateur ou téléphone connecté
- [ ] Application lance sans crash
- [ ] Écran de connexion visible
- [ ] Inscription fonctionne
- [ ] Ajout de dépense fonctionne
- [ ] Budget s'affiche correctement

---

## 🎯 Prochaines étapes après le setup

### Pour utiliser l'app
→ Consulter [GUIDE_UTILISATION.md](GUIDE_UTILISATION.md)

### Pour modifier le code
→ Consulter [ARCHITECTURE.md](ARCHITECTURE.md)

### Pour ajouter des features
→ Consulter [DEPENDENCIES.md](DEPENDENCIES.md)

### Pour vérifier l'installation
→ Voir section Installation dans [INSTALLATION.md](INSTALLATION.md)

---

## 🆘 Besoin d'aide ?

1. **Vérifier la FAQ** dans [GUIDE_UTILISATION.md](GUIDE_UTILISATION.md)
2. **Consulter INSTALLATION.md** pour les problèmes de setup
3. **Créer une issue** sur GitHub
4. **Contacter le développeur**

---

## 🚀 Commandes utiles

```bash
# Build
./gradlew build

# Tests
./gradlew test

# Installer sur device
./gradlew installDebug

# Nettoyer
./gradlew clean

# Vérifier les dépendances
./gradlew dependencies
```

---

**Bon développement ! 💻**

Revoyez [README.md](README.md) pour la documentation complète.
