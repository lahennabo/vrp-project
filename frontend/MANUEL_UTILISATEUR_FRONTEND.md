# Manuel d'Utilisation - Frontend VRP (Vehicle Routing Problem)

## Table des Matières

1. [Introduction](#introduction)
2. [Prérequis](#prérequis)
3. [Installation](#installation)
4. [Structure du Projet](#structure-du-projet)
5. [Navigation](#navigation)
6. [Pages et Fonctionnalités](#pages-et-fonctionnalités)
7. [Composants](#composants)
8. [Services](#services)
9. [Déploiement](#déploiement)
10. [Dépannage](#dépannage)

---

## Introduction

Le frontend VRP est une application Angular 22 qui permet aux utilisateurs de gérer les tournées de livraison, 
les véhicules, les clients et les dépôts. L'interface est entièrement en français et utilise Angular Material 
pour les composants UI. L'application permet de lancer des optimisations de tournées et de visualiser les résultats 
sur une carte interactive.

### Technologies Utilisées

- **Angular 22** - Framework frontend
- **TypeScript** - Langage de programmation
- **Angular Material** - Bibliothèque de composants UI
- **RxJS** - Programmation réactive
- **Angular Router** - Routage
- **Angular Forms** - Gestion des formulaires
- **Leaflet** - Cartographie interactive
- **SockJS/Stomp** - Communication WebSocket temps réel

---

## Prérequis

Avant d'installer et d'exécuter le frontend, assurez-vous d'avoir les éléments suivants installés sur votre machine :

- **Node.js 18+** ou supérieur
- **npm 9+** ou supérieur
- **Angular CLI 22+**
- **IDE** (VS Code, IntelliJ IDEA, ou WebStorm)
- **Git** (optionnel, pour le contrôle de version)

### Vérification des Prérequis

```bash
# Vérifier Node.js
node --version

# Vérifier npm
npm --version

# Vérifier Angular CLI
ng version
```

---

## Installation

### 1. Cloner le Projet

```bash
git clone https://github.com/votre-repo/vrp-project.git
cd vrp-project/frontend
```

### 2. Installer les Dépendances

```bash
npm install
```

### 3. Démarrer l'Application

```bash
ng serve
```

L'application sera accessible à l'adresse `http://localhost:4200`

### 4. Compiler pour la Production

```bash
ng build --configuration production
```

Les fichiers compilés seront dans le dossier `dist/vrp-frontend`

---

## Structure du Projet

```
frontend/
├── src/
│   ├── app/
│   │   ├── models/              # Modèles TypeScript
│   │   ├── services/            # Services Angular
│   │   ├── pages/               # Pages de l'application
│   │   ├── app.component.ts
│   │   ├── app.component.html
│   │   ├── app.component.css
│   │   ├── app.routes.ts
│   │   └── main.ts
│   ├── assets/
│   ├── index.html
│   └── styles.css
├── angular.json
├── package.json
├── tsconfig.json
└── README.md
```

### Modèles

- **Utilisateur** : Modèle pour les utilisateurs (ADMIN, CLIENT)
- **Depot** : Modèle pour les dépôts/entrepôts
- **Vehicule** : Modèle pour les véhicules de livraison
- **Client** : Modèle pour les points de livraison
- **Tournee** : Modèle pour les tournées calculées
- **EtapeTournee** : Modèle pour les étapes d'une tournée

### Services

- **VrpAuthService** : Service pour l'authentification JWT
- **DepotService** : Service pour les API de dépôts
- **VehiculeService** : Service pour les API de véhicules
- **ClientService** : Service pour les API de clients
- **TourneeService** : Service pour les API de tournées
- **OptimisationService** : Service pour l'optimisation VRP

---

## Navigation

### Menu Principal

La barre de navigation principale contient les liens suivants :

- **Accueil** : Page d'accueil avec le tableau de bord
- **Dépôts** : Gestion des dépôts (Admin uniquement)
- **Véhicules** : Gestion des véhicules (Admin uniquement)
- **Clients** : Gestion des clients (Admin uniquement)
- **Tournées** : Visualisation des tournées
- **Optimisation** : Lancement de l'optimisation (Admin uniquement)
- **Connexion** : Page de connexion
- **Déconnexion** : Déconnexion de l'utilisateur

### Routes

| Route | Composant | Description |
|-------|-----------|-------------|
| `/accueil` | AccueilComponent | Tableau de bord |
| `/depots` | DepotsComponent | Gestion des dépôts |
| `/vehicules` | VehiculesComponent | Gestion des véhicules |
| `/clients` | ClientsComponent | Gestion des clients |
| `/tournees` | TourneesComponent | Visualisation des tournées |
| `/optimisation` | OptimisationComponent | Lancement optimisation |
| `/connexion` | ConnexionComponent | Page de connexion |
| `/inscription` | InscriptionComponent | Page d'inscription |

---

## Pages et Fonctionnalités

### Page d'Accueil (Tableau de Bord)

**Route :** `/accueil`

**Fonctionnalités :**
- Affichage des statistiques globales
- Nombre total de véhicules
- Nombre total de clients
- Nombre total de dépôts
- Nombre de tournées du jour
- Distance totale parcourue
- Coût total estimé

**Éléments :**
- Cartes statistiques avec icônes
- Graphiques de performance
- Boutons d'action rapide
- Dernières tournées calculées

### Gestion des Dépôts

**Route :** `/depots`

**Fonctionnalités :**
- Liste de tous les dépôts
- Création d'un nouveau dépôt
- Modification d'un dépôt existant
- Suppression d'un dépôt
- Visualisation sur carte

**Éléments :**
- Tableau des dépôts
- Bouton d'ajout
- Actions par dépôt (modifier, supprimer)
- Formulaire de création/modification
- Carte avec positions GPS

### Gestion des Véhicules

**Route :** `/vehicules`

**Fonctionnalités :**
- Liste de tous les véhicules
- Création d'un nouveau véhicule
- Modification d'un véhicule existant
- Suppression d'un véhicule
- Filtrage par dépôt

**Éléments :**
- Tableau des véhicules
- Bouton d'ajout
- Actions par véhicule (modifier, supprimer)
- Formulaire de création/modification
- Sélecteur de dépôt

### Gestion des Clients

**Route :** `/clients`

**Fonctionnalités :**
- Liste de tous les clients
- Création d'un nouveau client
- Modification d'un client existant
- Suppression d'un client
- Filtrage par ville
- Import Excel/CSV

**Éléments :**
- Tableau des clients
- Bouton d'ajout
- Bouton d'import
- Actions par client (modifier, supprimer)
- Formulaire de création/modification
- Sélecteur de ville

### Visualisation des Tournées

**Route :** `/tournees`

**Fonctionnalités :**
- Liste de toutes les tournées
- Filtrage par période
- Filtrage par véhicule
- Visualisation sur carte interactive
- Export PDF/Excel
- Détails des étapes

**Éléments :**
- Tableau des tournées
- Carte Leaflet avec tracés
- Filtres de période
- Boutons d'export
- Liste des étapes par tournée

### Optimisation VRP

**Route :** `/optimisation`

**Fonctionnalités :**
- Lancement du calcul d'optimisation
- Suivi de l'avancement en temps réel (WebSocket)
- Affichage des résultats
- Comparaison avant/après
- Sauvegarde des tournées calculées

**Éléments :**
- Bouton de lancement
- Barre de progression
- Statistiques de l'optimisation
- Carte avec les tournées optimisées
- Tableau récapitulatif

### Page de Connexion

**Route :** `/connexion`

**Fonctionnalités :**
- Connexion des utilisateurs
- Validation du formulaire
- Gestion des erreurs
- Redirection selon le rôle

**Éléments :**
- Champ nom d'utilisateur
- Champ mot de passe
- Bouton de connexion
- Message d'erreur
- Lien vers l'inscription

### Page d'Inscription

**Route :** `/inscription`

**Fonctionnalités :**
- Inscription des utilisateurs
- Validation du formulaire
- Confirmation de mot de passe
- Gestion des erreurs
- Redirection vers la connexion

**Éléments :**
- Champ nom d'utilisateur
- Champ email
- Champ mot de passe
- Champ confirmation mot de passe
- Sélecteur de rôle (ADMIN/CLIENT)
- Bouton d'inscription
- Message d'erreur/succès

---

## Composants

### AppComponent

Composant racine de l'application. Contient la barre de navigation et le router-outlet.

**Propriétés :**
- `title` : Titre de l'application
- `estConnecte` : État de connexion
- `roleUtilisateur` : Rôle de l'utilisateur connecté

**Méthodes :**
- `deconnexion()` : Déconnecte l'utilisateur
- `estAdministrateur()` : Vérifie si l'utilisateur est admin
- `estClient()` : Vérifie si l'utilisateur est client

### AccueilComponent

Tableau de bord principal.

**Propriétés :**
- `statistiques` : Statistiques globales
- `dernieresTournees` : Dernières tournées
- `chargement` : État de chargement

**Méthodes :**
- `chargerStatistiques()` : Charge les statistiques
- `chargerDernieresTournees()` : Charge les dernières tournées

### DepotsComponent

Gestion des dépôts.

**Propriétés :**
- `depots` : Liste des dépôts
- `dialogOuvert` : État du dialogue
- `depotSelectionne` : Dépôt sélectionné
- `chargement` : État de chargement

**Méthodes :**
- `chargerDepots()` : Charge les dépôts
- `ouvrirDialogueCreation()` : Ouvre le dialogue de création
- `ouvrirDialogueModification(depot)` : Ouvre le dialogue de modification
- `supprimerDepot(id)` : Supprime un dépôt
- `sauvegarderDepot()` : Sauvegarde un dépôt

### VehiculesComponent

Gestion des véhicules.

**Propriétés :**
- `vehicules` : Liste des véhicules
- `depots` : Liste des dépôts
- `dialogOuvert` : État du dialogue
- `vehiculeSelectionne` : Véhicule sélectionné
- `chargement` : État de chargement

**Méthodes :**
- `chargerVehicules()` : Charge les véhicules
- `chargerDepots()` : Charge les dépôts
- `ouvrirDialogueCreation()` : Ouvre le dialogue de création
- `ouvrirDialogueModification(vehicule)` : Ouvre le dialogue de modification
- `supprimerVehicule(id)` : Supprime un véhicule
- `sauvegarderVehicule()` : Sauvegarde un véhicule

### ClientsComponent

Gestion des clients.

**Propriétés :**
- `clients` : Liste des clients
- `dialogOuvert` : État du dialogue
- `clientSelectionne` : Client sélectionné
- `chargement` : État de chargement

**Méthodes :**
- `chargerClients()` : Charge les clients
- `ouvrirDialogueCreation()` : Ouvre le dialogue de création
- `ouvrirDialogueModification(client)` : Ouvre le dialogue de modification
- `supprimerClient(id)` : Supprime un client
- `sauvegarderClient()` : Sauvegarde un client
- `importerClients()` : Importe des clients depuis Excel/CSV

### TourneesComponent

Visualisation des tournées.

**Propriétés :**
- `tournees` : Liste des tournées
- `carteInitiale` : État de la carte
- `filtrePeriode` : Filtre de période
- `chargement` : État de chargement

**Méthodes :**
- `chargerTournees()` : Charge les tournées
- `initialiserCarte()` : Initialise la carte Leaflet
- `afficherTourneesSurCarte()` : Affiche les tournées sur la carte
- `exporterPDF()` : Exporte en PDF
- `exporterExcel()` : Exporte en Excel

### OptimisationComponent

Lancement et suivi de l'optimisation.

**Propriétés :**
- `enCours` : État du calcul
- `progression` : Progression du calcul
- `resultat` : Résultat de l'optimisation
- `taskId` : ID de la tâche

**Méthodes :**
- `lancerOptimisation()` : Lance l'optimisation
- `connecterWebSocket()` : Connecte le WebSocket
- `suivreProgression()` : Suit la progression
- `afficherResultats()` : Affiche les résultats

---

## Services

### VrpAuthService

Service pour l'authentification JWT.

**Méthodes :**
- `inscrire(utilisateur)` : Inscrit un utilisateur
- `connecter(nomUtilisateur, motDePasse)` : Connecte un utilisateur
- `sauvegarderToken(token)` : Sauvegarde le token
- `obtenirToken()` : Récupère le token
- `supprimerToken()` : Supprime le token
- `estConnecte()` : Vérifie si connecté

### DepotService

Service pour les API de dépôts.

**Méthodes :**
- `obtenirTousLesDepots()` : Récupère tous les dépôts
- `obtenirDepotParId(id)` : Récupère un dépôt par ID
- `creerDepot(depot)` : Crée un dépôt
- `mettreAJourDepot(id, depot)` : Met à jour un dépôt
- `supprimerDepot(id)` : Supprime un dépôt

### VehiculeService

Service pour les API de véhicules.

**Méthodes :**
- `obtenirTousLesVehicules()` : Récupère tous les véhicules
- `obtenirVehiculeParId(id)` : Récupère un véhicule par ID
- `obtenirVehiculesParDepot(depotId)` : Récupère les véhicules par dépôt
- `creerVehicule(vehicule)` : Crée un véhicule
- `mettreAJourVehicule(id, vehicule)` : Met à jour un véhicule
- `supprimerVehicule(id)` : Supprime un véhicule

### ClientService

Service pour les API de clients.

**Méthodes :**
- `obtenirTousLesClients()` : Récupère tous les clients
- `obtenirClientParId(id)` : Récupère un client par ID
- `obtenirClientsParVille(ville)` : Récupère les clients par ville
- `creerClient(client)` : Crée un client
- `mettreAJourClient(id, client)` : Met à jour un client
- `supprimerClient(id)` : Supprime un client

### TourneeService

Service pour les API de tournées.

**Méthodes :**
- `obtenirToutesLesTournees()` : Récupère toutes les tournées
- `obtenirTourneeParId(id)` : Récupère une tournée par ID
- `obtenirTourneesParPeriode(debut, fin)` : Récupère les tournées par période
- `obtenirTourneesParVehicule(vehiculeId)` : Récupère les tournées par véhicule
- `creerTournee(tournee)` : Crée une tournée
- `mettreAJourTournee(id, tournee)` : Met à jour une tournée
- `supprimerTournee(id)` : Supprime une tournée

### OptimisationService

Service pour l'optimisation VRP.

**Méthodes :**
- `lancerOptimisation()` : Lance l'optimisation
- `obtenirStatut(taskId)` : Récupère le statut d'une tâche
- `connecterWebSocket(taskId, callback)` : Connecte le WebSocket pour le suivi temps réel
- `deconnecterWebSocket()` : Déconnecte le WebSocket

---

## Déploiement

### Déploiement Local

1. Installez les dépendances : `npm install`
2. Démarrez le serveur de développement : `ng serve`
3. Accédez à `http://localhost:4200`

### Déploiement en Production

1. **Compiler pour la production :**
   ```bash
   ng build --configuration production
   ```

2. **Déployer les fichiers :**
   - Les fichiers compilés sont dans `dist/vrp-frontend`
   - Uploadez-les sur votre serveur web (Apache, Nginx, etc.)

3. **Configuration du serveur :**
   - Configurez le serveur pour rediriger toutes les requêtes vers `index.html`
   - Activez la compression gzip
   - Configurez le cache HTTP

### Déploiement sur Firebase (Optionnel)

1. **Installer Firebase CLI :**
   ```bash
   npm install -g firebase-tools
   ```

2. **Initialiser Firebase :**
   ```bash
   firebase init
   ```

3. **Déployer :**
   ```bash
   firebase deploy
   ```

### Déploiement sur Vercel (Optionnel)

1. **Installer Vercel CLI :**
   ```bash
   npm install -g vercel
   ```

2. **Déployer :**
   ```bash
   vercel
   ```

---

## Dépannage

### Erreur de Compilation

**Problème :** Erreur lors de `ng serve`

**Solution :**
1. Vérifiez que Node.js et npm sont installés
2. Supprimez `node_modules` et `package-lock.json`
3. Réinstallez les dépendances : `npm install`
4. Nettoyez le cache Angular : `ng cache clean`

### Erreur de Connexion à l'API

**Problème :** Erreur lors des appels API

**Solution :**
1. Vérifiez que le backend est en cours d'exécution
2. Vérifiez l'URL de l'API dans les services
3. Vérifiez la configuration CORS du backend
4. Vérifiez votre connexion internet

### Erreur de Routage

**Problème :** Erreur 404 lors de la navigation

**Solution :**
1. Vérifiez que les routes sont définies dans `app.routes.ts`
2. Vérifiez que les composants existent
3. Vérifiez que le router-outlet est présent dans `app.component.html`

### Erreur d'Authentification

**Problème :** Token invalide ou expiré

**Solution :**
1. Déconnectez-vous et reconnectez-vous
2. Vérifiez que le token est stocké dans localStorage
3. Vérifiez que le backend génère correctement les tokens

### Erreur de Carte

**Problème :** La carte Leaflet ne s'affiche pas

**Solution :**
1. Vérifiez que Leaflet est correctement installé
2. Vérifiez que le conteneur de carte a une hauteur définie
3. Vérifiez que les coordonnées GPS sont valides

### Erreur WebSocket

**Problème :** La connexion WebSocket échoue

**Solution :**
1. Vérifiez que le backend WebSocket est actif
2. Vérifiez l'URL du WebSocket
3. Vérifiez que le taskId est correct

---

## Support

Pour toute question ou problème, contactez l'équipe de développement à l'adresse : support@vrp.com
