# EasyBudget - Changelog

Tous les changements notables de ce projet seront documentés dans ce fichier.

## [1.0.0] - 2024-12-05

### Ajouté
- ✨ Authentification utilisateur complète
  - Inscription avec validation d'email
  - Connexion sécurisée avec hachage SHA-256 des mots de passe
  - Gestion de session avec SharedPreferences

- 💰 Gestion complète des dépenses (CRUD)
  - Ajouter une dépense
  - Consulter la liste triée par date
  - Modifier une dépense existante
  - Supprimer une dépense

- 📊 Indicateur de budget hebdomadaire
  - Barre colorée (Vert/Orange/Rouge)
  - Affichage du montant dépensé vs budget
  - Calcul automatique du budget hebdomadaire
  - Modification du budget en paramètres

- 🗂️ Gestion des catégories
  - 4 catégories disponibles : Nourriture, Transport, Loisir, Autre
  - Classification automatique des dépenses
  - SelectionListerner pour les catégories

- 📱 UI/UX
  - Design Material 3
  - Écran de démarrage (Splash)
  - Interfaces intuitive et responsive
  - Couleurs cohérentes et accessibles

- 💾 Stockage local
  - Base de données Room/SQLite
  - Persistence des données hors ligne
  - Gestion des relations (Users - Expenses)
  - Cascade delete automatique

- 🛠️ Architecture technique
  - Pattern MVVM avec ViewModels
  - Pattern Repository pour l'accès aux données
  - LiveData pour la réactivité UI
  - Coroutines pour les opérations asynchrones

- 📚 Documentation
  - README.md complet
  - Guide d'utilisation détaillé
  - Documentation technique/architecture
  - Commentaires dans le code

### Structure du code
- Package structure claire et organisée
- Séparation des responsabilités
- Utilitaires centralisés (Formatters, Validators, Helpers)
- Configuration centralisée (AppConfig)

### Dépendances principales
- Room 2.6.1
- Lifecycle 2.7.0
- Coroutines 1.7.3
- Material Design 3 (1.13.0)
- RecyclerView 1.3.2

## Versions futures

### [1.1.0] - À venir
- [ ] Graphiques de dépenses (statistiques)
- [ ] Export de données (CSV, PDF)
- [ ] Notifications de dépassement de budget
- [ ] Catégories personnalisées
- [ ] Recherche et filtrage avancés

### [1.2.0] - À venir
- [ ] Synchronisation cloud
- [ ] Mode sombre amélioré
- [ ] Statistiques mensuelles/annuelles
- [ ] Budgets par catégorie
- [ ] Limites d'alertes personnalisées

### [1.3.0] - À venir
- [ ] Intégration avec portefeuille numérique
- [ ] Partage de dépenses (roommates)
- [ ] Historique de modifications
- [ ] Archivage des dépenses
- [ ] Support multi-devise

## Notes de version

### Version 1.0.0 - Release Initiale
- ✅ Tous les objectifs du cahier des charges atteints
- ✅ Application fonctionnelle et testée
- ✅ Documentation complète

## Comment contribuer

1. Fork le repository
2. Créer une branche pour votre feature (`git checkout -b feature/AmazingFeature`)
3. Commit vos changements (`git commit -m 'Add some AmazingFeature'`)
4. Push vers la branche (`git push origin feature/AmazingFeature`)
5. Ouvrir une Pull Request

## Standards de commit

- `feat:` pour une nouvelle feature
- `fix:` pour une correction de bug
- `docs:` pour la documentation
- `style:` pour les changements de style
- `refactor:` pour la refactorisation de code
- `test:` pour les tests
- `chore:` pour les tâches de maintenance

Exemple :
```
feat: add expense filtering by category
fix: correct budget calculation for week boundaries
docs: update API documentation
```

## Versionning

Le projet suit [Semantic Versioning](https://semver.org/):
- MAJOR.MINOR.PATCH
- Exemple : 1.0.0

## Support des versions

| Version | Support | Notes |
|---------|---------|-------|
| 1.0.0 | ✅ Actif | Version actuelle |
| 0.x.x | ⛔ Fin | Pré-release |

## Checklist de release

- [ ] Tous les tests passent
- [ ] Documentation mise à jour
- [ ] CHANGELOG.md mis à jour
- [ ] Version en build.gradle.kts incrémentée
- [ ] Tag Git créé
- [ ] APK généré et testé
- [ ] Release notes publiées
