# ☕ Coffee Vibe

**Documentation technique et fonctionnelle**

Projet universitaire – Développement d'une application mobile Android

| Information | Détail |
|---|---|
| Nom du projet | Coffee Vibe |
| Plateforme | Android (minSdk 24, targetSdk 37) |
| Langage | Kotlin |
| Interface | Jetpack Compose + Material 3 |
| Architecture | MVVM |
| API | Coffee API (sampleapis.com), sans clé |
| Stockage local | SharedPreferences (JSON) |
| Auteur | Wiem – École ISIS (Groupe INSA) |

---

## 📚 Sommaire

1. [Présentation du projet](#1-présentation-du-projet)
2. [Objectifs](#2-objectifs)
3. [Technologies utilisées](#3-technologies-utilisées)
4. [Architecture de l'application](#4-architecture-de-lapplication)
5. [Organisation du projet](#5-organisation-du-projet)
6. [Utilisation de l'API](#6-utilisation-de-lapi)
7. [Fonctionnalités](#7-fonctionnalités)
8. [Navigation](#8-navigation)
9. [Gestion des données](#9-gestion-des-données)
10. [Installation et lancement](#10-installation-et-lancement)
11. [Tests et vérifications](#11-tests-et-vérifications)
12. [Difficultés et solutions](#12-difficultés-rencontrées-et-solutions)
13. [Améliorations possibles](#13-améliorations-possibles)
14. [Conclusion](#14-conclusion)
15. [Ressources](#15-ressources)

---

## 1. Présentation du projet

**Coffee Vibe** est une application Android native, développée en Kotlin, pour découvrir des cafés chauds et froids et passer commande.

- Les cafés sont récupérés depuis une **API REST publique**.
- L'utilisateur peut **rechercher**, **filtrer**, consulter une **fiche détaillée**.
- Il peut enregistrer des cafés en **favoris** et les ajouter à un **panier**.
- Avant de valider, il renseigne ses **coordonnées** sur une page de commande.
- L'interface suit un **thème sombre** avec des accents **terracotta**.

### 1.1. Objectif général

Mettre en pratique les concepts du développement mobile moderne :

- Android avec Kotlin
- Interfaces déclaratives avec Jetpack Compose
- Consommation d'une API REST
- Architecture MVVM
- États avec StateFlow
- Programmation asynchrone avec les coroutines
- Sauvegarde locale des données

---

## 2. Objectifs

- Développer une application Android native
- Concevoir une interface moderne et intuitive
- Consommer une API REST externe
- Afficher des données dynamiques
- Implémenter recherche et filtres
- Mettre en place la navigation entre plusieurs écrans
- Structurer le code avec MVVM
- Enregistrer favoris et panier localement
- Valider des formulaires (page de commande)

---

## 3. Technologies utilisées

| Technologie | Version | Rôle |
|---|---|---|
| Kotlin | 2.2.10 | Langage principal |
| Android Studio / AGP | 9.3.3 | Environnement et build |
| Jetpack Compose (BOM) | 2026.02.01 | Création des interfaces |
| Material 3 | – | Composants graphiques |
| Ktor Client (Android) | 3.3.1 | Appels HTTP vers l'API |
| kotlinx.serialization | – | Conversion JSON ↔ Kotlin |
| Kotlin Coroutines | – | Opérations asynchrones |
| StateFlow | – | Gestion des états |
| Navigation Compose | 2.9.4 | Navigation entre écrans |
| Lifecycle ViewModel | 2.9.4 | Cycle de vie et états |
| Coil 3 | 3.3.0 | Chargement des images |
| SharedPreferences | – | Stockage local (favoris, panier, coordonnées) |
| Git / GitHub | – | Versionnement |

### Points clés

- **Compose** : les écrans sont des fonctions `@Composable`, mises à jour automatiquement quand les états changent.
- **Ktor** : un client HTTP unique (`KtorClient`) avec `ContentNegotiation` et `ignoreUnknownKeys` pour tolérer les champs inattendus.
- **kotlinx.serialization** : sert aussi à sauvegarder les favoris et le panier au format JSON.

---

## 4. Architecture de l'application

### 4.1. Architecture MVVM

| Couche | Rôle | Exemples |
|---|---|---|
| **Model** | Données de l'application | `Coffee`, `CoffeeDto`, `CartItem`, `ContactInfo` |
| **View** | Interface Compose | `CoffeesScreen`, `CartScreen`, `CheckoutScreen`… |
| **ViewModel** | États et logique exposés aux écrans | `CoffeeViewModel` |

### 4.2. Schéma général

```
                 UTILISATEUR
                      |
                      v
              INTERFACE UTILISATEUR
                 Jetpack Compose
                      |
                      v
                  VIEWMODEL
             (StateFlow, logique)
                      |
          +-----------+-----------+
          |                       |
          v                       v
     REPOSITORY               LOCALSTORE
          |                       |
          v                       v
        KTOR                SHAREDPREFERENCES
          |                       |
          v                       v
     Coffee API          Favoris, panier,
  (/hot et /iced)           coordonnées
```

---

## 5. Organisation du projet

```
com.example.myapplication
│
├── data
│   ├── local
│   │   └── LocalStore.kt              # favoris, panier, coordonnées
│   ├── model
│   │   └── Coffee.kt                  # CoffeeDto, Coffee, CartItem, ContactInfo
│   ├── remote
│   │   ├── KtorClient.kt
│   │   └── CoffeeApi.kt
│   └── repository
│       └── CoffeeRepository.kt
│
├── ui
│   ├── components
│   │   ├── CoffeeCard.kt
│   │   ├── CoffeeBottomBar.kt
│   │   ├── QuantityStepper.kt
│   │   └── SystemBars.kt
│   ├── screens
│   │   ├── CoffeesScreen.kt           # liste + recherche + filtres
│   │   ├── CoffeeDetailScreen.kt
│   │   ├── FavoritesScreen.kt
│   │   ├── CartScreen.kt
│   │   └── CheckoutScreen.kt
│   ├── theme
│   │   ├── CoffeeColors.kt            # palette du design
│   │   ├── Color.kt / Theme.kt / Type.kt
│   └── viewmodel
│       └── CoffeeViewModel.kt
│
└── MainActivity.kt                    # navigation + écran d'accueil
```

---

## 6. Utilisation de l'API

### 6.1. Présentation

L'application utilise **TheCocktailDB**, une API REST qui fournit des informations sur les boissons et leurs recettes. L'application recherche les boissons dont le nom contient « coffee ».

- Site : https://www.thecocktaildb.com/api.php
- Base URL : `https://www.thecocktaildb.com/api/json/v1/1`
- Clé de test : `1` (usage éducatif / développement)

### 6.2. Endpoints utilisés

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/search.php?s=coffee` | Recherche des boissons dont le nom correspond à « coffee » |
| GET | `/lookup.php?i={id}` | Récupération des détails d'une boisson |

### 6.3. Structure d'un café

| Champ | Description |
|---|---|
| `id` | Identifiant (unique **dans un même type** seulement) |
| `title` | Nom du café |
| `description` | Description |
| `image` | URL de l'image |
| `ingredients` | Liste d'ingrédients (`*` en fin de nom = optionnel) |

### 6.4. Récupération des données

- Les boissons sont récupérées depuis l'endpoint de recherche, puis converties en modèles Kotlin. Les détails d'une boisson sont chargés à partir de son identifiant.

### 6.5. Recherche et filtres

La recherche par nom dans l'écran d'accueil est effectuée localement sur la liste chargée. Le bouton de catégorie « Chauds » a été retiré de l'interface ; la catégorie « Froids » reste visible.

---

## 7. Fonctionnalités

### 7.1. Écran d'accueil

- Fond beige, titre « Coffee Vibe », visuel de café
- Bouton **Commencer** vers la liste des cafés

### 7.2. Liste des cafés

- Bannière **Café du moment**
- Barre de **recherche** par nom
- Grille de cartes avec image, nom, type
- Cœur (favori) et bouton **+** (ajout rapide au panier) sur chaque carte

### 7.3. Détail d'un café

- Image, nom, type (chaud / froid), description
- Ingrédients (lecture seule, « optionnel » indiqué)
- Choix de la **quantité**
- Bouton **Ajouter au panier**
- **Cœur** : ajoute ou retire le café des favoris

### 7.4. Favoris

- Écran dédié listant tous les cafés favoris
- Un clic sur le cœur retire le café de la liste
- Sauvegardés : conservés après fermeture de l'application

### 7.5. Panier

- Liste des cafés ajoutés avec image, type et quantité
- Modification de la quantité (+ / −), suppression d'une ligne
- Total d'articles et pastille de compteur dans la barre de navigation
- Bouton **Passer la commande**

### 7.6. Page de commande

- Formulaire de **coordonnées** : nom, téléphone, email, adresse
- **Validation** des champs avec messages d'erreur

| Champ | Règle |
|---|---|
| Nom | 2 caractères minimum |
| Téléphone | 8 à 16 chiffres (`+`, espaces, points, tirets acceptés) |
| Email | Format valide |
| Adresse | 5 caractères minimum |

- Récapitulatif des articles
- Bouton **Valider la commande** → fenêtre de confirmation, panier vidé
- Les coordonnées sont **mémorisées** et pré-remplies la fois suivante

---

## 8. Navigation

La navigation est gérée avec **Navigation Compose**. La barre du bas propose **Accueil / Favoris / Panier**.

| Route | Écran |
|---|---|
| `home` | Écran d'accueil |
| `coffees` | Liste des cafés |
| `coffee/{type}/{coffeeId}` | Détail d'un café (`type` = `hot` ou `iced`) |
| `favorites` | Favoris |
| `cart` | Panier |
| `checkout` | Page de commande |

Le **type** et l'**id** sont transmis ensemble au détail, car un même id peut exister dans `hot` et `iced`.

---

## 9. Gestion des données

### 9.1. Données distantes

- Cafés récupérés via Ktor, convertis par kotlinx.serialization
- Exposés aux écrans par le `CoffeeViewModel`

### 9.2. Données locales

`LocalStore` (SharedPreferences, format JSON) conserve :

- les **favoris**
- le **panier**
- les **dernières coordonnées** saisies

Ces données sont partagées entre tous les écrans et restent disponibles après redémarrage.

### 9.3. Gestion des états

Les états sont exposés en `StateFlow` et observés par Compose :

- chargement
- liste filtrée
- absence de résultats
- erreur réseau (bouton **Réessayer**)
- favoris et panier

---

## 10. Installation et lancement

### 10.1. Prérequis

- Android Studio (version compatible avec AGP 9.3)
- Android SDK compatible (minSdk 24)
- Un émulateur ou un appareil Android
- Une connexion Internet

### 10.2. Cloner le dépôt

```bash
git clone <URL_DU_DEPOT>
```

### 10.3. Ouvrir et lancer

1. Lancer Android Studio, puis **Open**
2. Choisir le dossier du projet
3. Attendre la synchronisation Gradle
4. Sélectionner un émulateur ou un appareil
5. Cliquer sur **Run**

### 10.4. Connexion Internet

Internet est nécessaire pour charger les cafés. Favoris, panier et coordonnées restent disponibles localement.

---

## 11. Tests et vérifications

| Fonctionnalité | Résultat attendu |
|---|---|
| Écran d'accueil | Affichage correct, bouton Commencer fonctionnel |
| Liste des boissons | Boissons récupérées depuis TheCocktailDB |
| Recherche | Résultats correspondant au texte saisi |
| Catégories Tous / Froids | Liste mise à jour |
| Détail d'un café | Informations affichées, type correct |
| Ajout aux favoris | Café ajouté dans l'écran Favoris |
| Retrait des favoris | Café retiré |
| Ajout au panier | Compteur de la barre du bas mis à jour |
| Quantités du panier | Modification et suppression fonctionnelles |
| Formulaire de commande | Erreurs affichées si champs invalides |
| Validation de la commande | Confirmation affichée, panier vidé |
| Persistance | Favoris, panier et coordonnées conservés après redémarrage |
| Erreur réseau | Message d'erreur et bouton Réessayer |

---

## 12. Difficultés rencontrées et solutions

### 12.1. Données imparfaites de l'API

Certaines entrées de l'API sont mal formées : `id` en texte, `ingredients` en simple chaîne, titres de test.

**Solution :** lecture en `JsonElement`, puis nettoyage dans une fonction `toCoffee()` qui ignore les entrées inutilisables.

### 12.2. Identifiants en double

Les boissons de l'API utilisent un identifiant de boisson.

**Solution :** l'identifiant est utilisé pour retrouver les détails et gérer les éléments dans l'application.

### 12.3. Pas de recherche côté API

**Solution :** filtrage local combiné (texte + type) dans le ViewModel.

### 12.4. Partage des données entre écrans

Chaque écran de la navigation a son propre ViewModel.

**Solution :** favoris, panier et coordonnées sont centralisés dans `LocalStore`, observé par tous les écrans.

### 12.5. Absence de prix dans l'API

**Solution :** le panier affiche des quantités et un total d'articles, sans montant.

---

## 13. Améliorations possibles

- Interface adaptative : **tablettes** et **mode paysage**
- Prix des produits et total de la commande
- Migration du stockage vers **Room** ou DataStore
- Historique des commandes
- Envoi réel de la commande vers un serveur
- Tests unitaires et tests d'interface
- Gestion plus fine des erreurs réseau
- Accessibilité

---

## 14. Conclusion

**Coffee Vibe** est une application Android native qui permet de découvrir des cafés, de les enregistrer en favoris, de composer un panier et de passer commande avec un formulaire validé.

Le projet met en pratique Kotlin, Jetpack Compose, Ktor, les coroutines, StateFlow, Navigation Compose et la sauvegarde locale, dans une architecture MVVM claire.

---

## 15. Ressources

- [TheCocktailDB API](https://www.thecocktaildb.com/api.php)
- [Android Developers](https://developer.android.com)
- [Documentation Kotlin](https://kotlinlang.org/docs/home.html)
- [Jetpack Compose](https://developer.android.com/compose)
- [Ktor Client](https://ktor.io/docs/client-create-new-application.html)
- [Navigation Compose](https://developer.android.com/jetpack/compose/navigation)
- [Coil](https://coil-kt.github.io/coil/)
