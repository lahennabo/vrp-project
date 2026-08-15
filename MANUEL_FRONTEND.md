# Manuel Utilisateur - Frontend VRP

## Table des matières

1. [Introduction](#introduction)
2. [Prérequis](#prérequis)
3. [Installation](#installation)
4. [Configuration](#configuration)
5. [Démarrage](#démarrage)
6. [Utilisation](#utilisation)
7. [Fonctionnalités](#fonctionnalités)
8. [Dépannage](#dépannage)

---

## Introduction

Le frontend de l'application VRP (Vehicle Routing Problem) est développé avec **Angular 22** et **Angular Material**. Il fournit une interface utilisateur moderne et intuitive pour la gestion des véhicules, clients, dépôts et tournées, ainsi que pour le lancement des calculs d'optimisation.

### Technologies utilisées

- **Angular 22**
- **Angular Material**
- **Leaflet.js** (Carte interactive)
- **RxJS** (Programmation réactive)
- **TypeScript**

---

## Prérequis

Avant d'installer et de démarrer le frontend, assurez-vous d'avoir les éléments suivants installés sur votre machine :

- **Node.js 18+** ou supérieur
- **npm 9+** ou supérieur
- Un navigateur moderne (Chrome, Firefox, Edge)
- Le backend VRP en cours d'exécution sur `http://localhost:8080`

---

## Installation

### 1. Naviguer vers le répertoire frontend

```bash
cd D:\vrp-project\frontend
```

### 2. Installer les dépendances

```bash
npm install
```

Cette commande installera toutes les dépendances nécessaires définies dans `package.json`.

---

## Configuration

Le fichier de configuration principal est `src/environments/environment.ts`.

### Configuration de l'API

```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api'
};
```

**Note :** Modifiez l'URL de l'API pour correspondre à votre environnement de production.

### Configuration du WebSocket

Le WebSocket est configuré dans les services d'optimisation pour communiquer avec le backend.

---

## Démarrage

### Démarrage du serveur de développement

```bash
npm start
```

Ou :

```bash
ng serve
```

L'application sera accessible à l'URL : `http://localhost:4200`

### Démarrage avec SSL (optionnel)

```bash
ng serve --ssl
```

### Vérification du démarrage

Ouvrez votre navigateur et accédez à :
```
http://localhost:4200
```

Vous devriez voir la page de connexion de l'application.

---

## Utilisation

### Connexion

1. Accédez à `http://localhost:4200`
2. Vous serez redirigé vers la page de connexion
3. Entrez vos identifiants :
   - **Nom d'utilisateur** : `admin` ou `client1`
   - **Mot de passe** : `password`
4. Cliquez sur "Se connecter"

### Inscription

Si vous n'avez pas de compte :

1. Cliquez sur "Créer un compte" sur la page de connexion
2. Remplissez le formulaire d'inscription :
   - Nom d'utilisateur
   - Email
   - Mot de passe (minimum 6 caractères)
   - Rôle (CLIENT ou ADMIN)
3. Cliquez sur "S'inscrire"

### Déconnexion

Cliquez sur le bouton "Déconnexion" dans la barre de navigation en haut à droite.

---

## Fonctionnalités

### Tableau de bord

Le tableau de bord affiche un résumé des statistiques de l'application :

- **Total Clients** : Nombre de clients enregistrés
- **Total Véhicules** : Nombre de véhicules disponibles
- **Véhicules Actifs** : Nombre de véhicules actuellement actifs
- **Total Tournées** : Nombre de tournées générées

### Gestion des Clients

#### Accès

Cliquez sur "Clients" dans le menu de navigation.

#### Fonctionnalités disponibles (Admin uniquement)

- **Créer un client** : Cliquez sur le bouton "Nouveau Client"
- **Modifier un client** : Cliquez sur l'icône d'édition dans la ligne du client
- **Supprimer un client** : Cliquez sur l'icône de suppression dans la ligne du client

#### Champs du formulaire

- **Nom** : Nom du client (requis)
- **Adresse** : Adresse du client (requis)
- **Latitude/Longitude** : Coordonnées GPS (optionnel)
- **Ville** : Ville du client (requis)
- **Code Postal** : Code postal (optionnel)
- **Pays** : Pays (défaut : France)
- **Quantité demandée** : Quantité en kg (requis)
- **Fenêtre de temps** : Heure de début et fin de livraison (optionnel)
- **Temps de service** : Temps de service en minutes (défaut : 30)
- **Priorité** : Basse, Moyenne ou Haute (défaut : Basse)
- **Téléphone** : Numéro de téléphone (optionnel)
- **Email** : Adresse email (optionnel)

### Gestion des Véhicules

#### Accès

Cliquez sur "Véhicules" dans le menu de navigation.

#### Fonctionnalités disponibles (Admin uniquement)

- **Modifier un véhicule** : Cliquez sur l'icône d'édition dans la ligne du véhicule

#### Informations affichées

- **Immatriculation** : Plaque d'immatriculation
- **Modèle** : Modèle du véhicule
- **Capacité (kg)** : Capacité de charge en kilogrammes
- **Dépôt** : Dépôt d'affectation

### Gestion des Dépôts

#### Accès

Cliquez sur "Dépôts" dans le menu de navigation.

#### Fonctionnalités disponibles (Admin uniquement)

- **Créer un dépôt** : Cliquez sur le bouton "Nouveau Dépôt"
- **Modifier un dépôt** : Cliquez sur l'icône d'édition dans la ligne du dépôt

#### Champs du formulaire

- **Nom** : Nom du dépôt (requis)
- **Adresse** : Adresse du dépôt (requis)
- **Latitude/Longitude** : Coordonnées GPS (optionnel)
- **Ville** : Ville du dépôt (requis)
- **Code Postal** : Code postal (optionnel)
- **Pays** : Pays (défaut : France)

### Optimisation des Tournées

#### Accès

Cliquez sur "Optimisation" dans le menu de navigation.

#### Lancer l'optimisation

1. Cliquez sur le bouton "Lancer l'optimisation"
2. Le calcul s'effectue de manière asynchrone
3. Les résultats s'affichent une fois le calcul terminé

#### Résultats affichés

- **Statut** : SUCCES ou ÉCHEC
- **Véhicules utilisés** : Nombre de véhicules utilisés dans la solution
- **Distance totale** : Distance totale parcourue en kilomètres
- **Temps total** : Temps total estimé en minutes
- **Coût estimé** : Coût total estimé en euros

**Note :** Cette fonctionnalité nécessite le rôle ADMIN.

### Gestion des Tournées

#### Accès

Cliquez sur "Tournées" dans le menu de navigation.

#### Informations affichées

- **Véhicule** : Immatriculation du véhicule
- **Date** : Date de la tournée
- **Distance (km)** : Distance totale de la tournée
- **Clients** : Nombre de clients desservis
- **Statut** : PLANIFIÉ, EN_COURS ou TERMINÉ

#### Actions disponibles

- **Voir les détails** : Cliquez sur l'icône d'œil
- **Exporter** : Cliquez sur l'icône de téléchargement pour exporter en PDF ou Excel

### Carte Interactive

#### Accès

Cliquez sur "Carte" dans le menu de navigation.

#### Fonctionnalités

- **Affichage des clients** : Marqueurs bleus représentant les clients
- **Affichage des dépôts** : Marqueurs violets représentant les dépôts
- **Informations au survol** : Cliquez sur un marqueur pour voir les détails
- **Navigation** : Utilisez la souris pour zoomer et déplacer la carte

#### Légende

- **Clients** : Marqueurs bleus
- **Dépôts** : Marqueurs violets

---

## Rôles et Permissions

### Admin

- Accès complet à toutes les fonctionnalités
- Création, modification et suppression de clients, véhicules et dépôts
- Lancement des calculs d'optimisation
- Export des tournées

### Client

- Accès en lecture seule aux données
- Consultation du tableau de bord
- Visualisation des clients, véhicules, dépôts et tournées
- Accès à la carte interactive

---

## Dépannage

### Erreur de connexion au backend

Vérifiez que :
- Le backend est en cours d'exécution sur `http://localhost:8080`
- L'URL de l'API dans `environment.ts` est correcte
- Aucun pare-feu ne bloque la connexion

### Erreur de compilation

Exécutez :
```bash
npm install
ng serve
```

### Erreur de port déjà utilisé

Modifiez le port dans `angular.json` ou utilisez :
```bash
ng serve --port 4201
```

### La carte ne s'affiche pas

Vérifiez que :
- Leaflet est correctement installé (`npm install leaflet`)
- Les styles Leaflet sont importés dans `styles.scss`
- Le conteneur de la carte a une hauteur définie

### Les données ne se chargent pas

Vérifiez que :
- Vous êtes connecté avec un compte valide
- Le token JWT n'a pas expiré (24 heures)
- Le backend renvoie les données correctement

---

## Développement

### Structure du projet

```
frontend/
├── src/
│   ├── app/
│   │   ├── auth/           # Composants d'authentification
│   │   ├── clients/        # Gestion des clients
│   │   ├── vehicules/      # Gestion des véhicules
│   │   ├── depots/         # Gestion des dépôts
│   │   ├── optimisation/   # Optimisation des tournées
│   │   ├── tournees/       # Gestion des tournées
│   │   ├── carte/          # Carte interactive
│   │   ├── dashboard/      # Tableau de bord
│   │   ├── services/       # Services HTTP
│   │   ├── guards/         # Guards de route
│   │   └── ...             # Autres composants
│   ├── environments/       # Configuration
│   └── ...
├── package.json
├── angular.json
└── ...
```

### Build de production

```bash
ng build --prod
```

Les fichiers de production seront générés dans le répertoire `dist/`.

### Tests

```bash
ng test
```

### Linting

```bash
ng lint
```

---

## Support

Pour toute question ou problème, contactez l'équipe de développement.
