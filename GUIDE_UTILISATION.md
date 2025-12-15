# EasyBudget - Guide d'Utilisation

## Table des matières
1. [Démarrage](#démarrage)
2. [Authentification](#authentification)
3. [Interface principale](#interface-principale)
4. [Gestion des dépenses](#gestion-des-dépenses)
5. [Budget hebdomadaire](#budget-hebdomadaire)
6. [FAQ](#faq)

---

## Démarrage

### Premier lancement
1. Ouvrir l'application EasyBudget
2. Vous verrez le **logo de démarrage** pendant 2 secondes
3. L'écran d'authentification s'affiche automatiquement

### Prérequis
- Android 7.0 (SDK 25) ou supérieur
- Connexion internet (optionnelle - l'app fonctionne hors ligne)
- ~20 MB d'espace libre

---

## Authentification

### S'inscrire (Créer un compte)

#### Étapes :
1. Cliquer sur **"Sign Up"** sur l'écran de connexion
2. Remplir le formulaire :
   - **Username** : Votre nom d'utilisateur (3-20 caractères)
   - **Email** : Votre adresse email valide
   - **Password** : Mot de passe (minimum 6 caractères)
   - **Confirm Password** : Confirmer le mot de passe

3. Cliquer sur **"Sign Up"**

#### Validations :
- ✓ Username : Entre 3 et 20 caractères
- ✓ Email : Format valide (ex: user@example.com)
- ✓ Password : Minimum 6 caractères
- ✓ Confirmation : Doit correspondre au mot de passe

#### Messages d'erreur courants :
```
"Username already exists" → Choisir un autre username
"Email already exists" → Email déjà associé à un compte
"Passwords do not match" → Les mots de passe ne correspondent pas
"Password must be at least 6 characters" → Mot de passe trop court
```

### Se connecter (Login)

#### Étapes :
1. Écran de connexion par défaut
2. Entrer vos identifiants :
   - **Username** : Votre username
   - **Password** : Votre mot de passe
3. Cliquer sur **"Sign In"**

#### Points de sécurité :
- Le mot de passe est masqué (icône oeil pour afficher/masquer)
- Les mots de passe sont hachés avec SHA-256
- Aucun mot de passe n'est stocké en clair

#### En cas d'erreur :
```
"User not found" → Vérifier le username
"Invalid password" → Vérifier le mot de passe
```

### Basculer entre Login et Registration
- Cliquer sur **"Sign Up"** ou **"Sign In"** dans les messages
- Le formulaire se réorganise automatiquement

---

## Interface principale

### Écran principal (Après connexion)

#### En haut - Barre de titre
```
┌─────────────────────────────────┐
│ EasyBudget    [⚙️ Settings] [❌] │
└─────────────────────────────────┘
```
- **EasyBudget** : Logo et nom
- **⚙️ Settings** : Accéder aux paramètres (budgets)
- **❌ Logout** : Se déconnecter

#### Section Budget (Carte colorée)
```
┌───────────────────────────────────┐
│ Budget Status                      │
├───────────────────────────────────┤
│ Spent        │        Limit        │
│ 45.50 TND    │      150 TND        │
├───────────────────────────────────┤
│ ████████░░░░░░░░░░░░░░░░░░░░░░░░ │
│ On track                           │
└───────────────────────────────────┘
```

**Couleurs indicatrices :**
- 🟢 **Vert** : Dépenses ≤ 70% du budget (On track)
- 🟠 **Orange** : Dépenses entre 70% et 95% (Getting close)
- 🔴 **Rouge** : Dépenses > 95% du budget (Over budget)

#### Section Dépenses
- Liste de toutes les dépenses triées par date (plus récentes en premier)
- Chaque dépense affiche :
  - Titre
  - Catégorie
  - Montant
  - Date

#### Bouton d'action flottant (FAB)
- Bouton rond **+** en bas à droite
- Cliquer pour ajouter une nouvelle dépense

---

## Gestion des dépenses

### Ajouter une dépense

#### Étapes :
1. Cliquer sur le bouton **+** en bas à droite
2. La boîte de dialogue "Add Expense" s'affiche
3. Remplir les champs :
   - **Title** : Nom court de la dépense
     - Exemples : "Café", "Taxi", "Restaurant", "Livre"
   - **Amount** : Montant en TND
     - Entrer un nombre décimal (ex: 15.50)
   - **Category** : Sélectionner dans la liste
     - Nourriture
     - Transport
     - Loisir
     - Autre
   - **Date** : Cliquer pour ouvrir le calendrier
     - Sélectionner la date de la dépense

4. Cliquer **"Save"** pour confirmer

#### Validations :
```
✓ Tous les champs sont obligatoires
✓ Amount doit être un nombre positif
✓ Titre peut contenir jusqu'à 100 caractères
```

#### Exemple de saisie :
```
Title    : Café à la fac
Amount   : 5.50 TND
Category : Nourriture
Date     : 05/12/2024
```

### Modifier une dépense

#### Étapes :
1. Localiser la dépense dans la liste
2. Cliquer sur l'icône **✏️ (Éditer)**
3. La boîte de dialogue s'ouvre avec les données actuelles
4. Modifier les champs souhaités
5. Cliquer **"Save"**

#### Point important :
- Vous pouvez modifier n'importe quel champ
- La date peut être changée (affecte les calculs du budget)

### Supprimer une dépense

#### Étapes :
1. Localiser la dépense dans la liste
2. Cliquer sur l'icône **🗑️ (Supprimer)**
3. Une boîte de confirmation s'affiche
4. Cliquer **"Yes"** pour confirmer

#### Attention :
- ⚠️ La suppression est **définitive**
- ⚠️ Il n'y a pas d'option "Annuler" après confirmation

---

## Budget hebdomadaire

### Voir le statut actuel

La **carte de budget** affiche :
- **Spent** : Total des dépenses de la semaine courante
- **Limit** : Votre budget hebdomadaire
- **Barre de progression** : Représentation visuelle
- **Statut** : Texte descriptif

### Modifier le budget

#### Étapes :
1. Cliquer sur l'icône **⚙️ (Paramètres)** en haut
2. La boîte "Set Weekly Budget" s'ouvre
3. Entrer le nouveau montant en TND
   - Exemple : 200 TND
4. Cliquer **"Save"**

#### Budget recommandé :
```
Étudiants :     100-150 TND par semaine
Moyens :        150-250 TND par semaine
Élevé :         250+ TND par semaine
```

### Comprendre les indicateurs

#### 🟢 Vert - On track
- Vous avez dépensé 70% ou moins du budget
- Continuez au rythme actuel
- Budget bien géré

#### 🟠 Orange - Getting close
- Vous avez dépensé entre 70% et 95% du budget
- Attention à vos dépenses
- Vous approchez de la limite

#### 🔴 Rouge - Over budget
- Vous avez dépensé plus de 95% du budget
- Vous avez dépassé votre budget
- Attention aux dépenses futures

### Semaine calculée

La semaine s'étend de **lundi à dimanche**
- Les dépenses de cette semaine seulement sont comptabilisées
- Une nouvelle semaine commence le **lundi**
- Les anciennes dépenses ne sont pas oubliées, juste non comptabilisées

---

## Catégories

### Catégories disponibles

1. **Nourriture** 🍔
   - Restaurants, cafés, courses alimentaires
   - Exemples : Pizza, Café, Bread, Epicerie

2. **Transport** 🚗
   - Taxi, bus, essence, stationnement
   - Exemples : Taxi, Bus, Essence, Uber

3. **Loisir** 🎮
   - Cinéma, jeux, concerts, sorties
   - Exemples : Film, Concert, Jeu vidéo, Musée

4. **Autre** 📦
   - Tout ce qui ne rentre dans les autres catégories
   - Exemples : Vêtements, Médicaments, Livres

### Filtrer par catégorie

Actuellement, la liste affiche toutes les dépenses.

**Futures améliorations :**
- Filtrer par catégorie
- Vue statistique par catégorie

---

## Déconnexion

### Se déconnecter

#### Étapes :
1. Cliquer sur l'icône **❌ (Logout)** en haut à droite
2. Une boîte de confirmation s'affiche
3. Cliquer **"Yes"** pour confirmer
4. Vous êtes redirigé vers l'écran de connexion

#### Données après déconnexion :
- ✓ Toutes vos dépenses sont sauvegardées
- ✓ Votre compte reste actif
- ✓ Vous pouvez vous reconnecter anytime

---

## FAQ

### Q : Mes données sont-elles sauvegardées ?
**A :** Oui ! Toutes les données sont stockées localement dans la base de données de l'appareil. Elles persistent même après fermeture de l'application.

### Q : Puis-je voir mes dépenses des semaines passées ?
**A :** Oui, elles restent dans la liste mais ne comptent pas dans le budget hebdomadaire actuel.

### Q : Puis-je changer ma catégorie après avoir créé une dépense ?
**A :** Oui, éditez la dépense et changez la catégorie.

### Q : Que se passe-t-il si j'oublie mon mot de passe ?
**A :** Actuellement, il n'y a pas de fonction "Oublié le mot de passe". Vous devez créer un nouveau compte. (À implémenter dans une version future)

### Q : Puis-je exporter mes données ?
**A :** Pas actuellement. Les données sont stockées localement en SQLite. (À implémenter)

### Q : L'application fonctionne-t-elle hors ligne ?
**A :** Oui ! Entièrement. Pas besoin de connexion internet. Toutes les données sont locales.

### Q : Puis-je utiliser l'app sur plusieurs appareils ?
**A :** Non actuellement. Chaque installation a sa propre base de données. (À implémenter avec synchronisation cloud)

### Q : Combien de dépenses puis-je ajouter ?
**A :** Il n'y a pas de limite théorique, mais les performances peuvent diminuer avec très peu dépenses.

### Q : Les dépenses sont-elles synchronisées en temps réel ?
**A :** L'application affiche les données de l'appareil. Aucune synchronisation cloud actuellement.

### Q : Que faire si l'app plante ?
**A :** 
1. Fermer complètement l'application
2. La rouvrir
3. Vos données sont toujours là (sauvegardées localement)

### Q : Comment signaler un bug ?
**A :** Créer une issue sur le repository GitHub du projet.

---

## Conseils d'utilisation

### 💡 Bonnes pratiques

1. **Saisir rapidement**
   - Notez vos dépenses au moment où elles se produisent
   - Plus facile de se souvenir du montant exact

2. **Être honnête**
   - N'oubliez aucune dépense
   - Même les petits achats comptent

3. **Revoir régulièrement**
   - Vérifiez votre budget 2-3 fois par semaine
   - Anticiper les dépassements

4. **Ajuster le budget**
   - Si vous dépassez régulièrement, augmentez-le
   - Si c'est toujours au vert, diminuez-le

5. **Utiliser les bonnes catégories**
   - Cela aide à analyser vos dépenses
   - Voir où va l'argent

---

## Support

Si vous rencontrez des problèmes :
1. Vérifier la section FAQ
2. Consulter la documentation technique
3. Créer une issue sur GitHub
4. Contacter le développeur

Bon budgeting ! 💰
