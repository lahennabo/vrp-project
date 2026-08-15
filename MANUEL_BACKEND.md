# Manuel Utilisateur - Backend VRP

## Table des matières

1. [Introduction](#introduction)
2. [Prérequis](#prérequis)
3. [Installation](#installation)
4. [Configuration](#configuration)
5. [Démarrage](#démarrage)
6. [API REST](#api-rest)
7. [Sécurité](#sécurité)
8. [WebSocket](#websocket)
9. [Données d'échantillon](#données-déchantillon)

---

## Introduction

Le backend de l'application VRP (Vehicle Routing Problem) est développé avec **Spring Boot 3.5.0** et **Java 25**. Il fournit une API REST pour la gestion des véhicules, clients, dépôts et tournées, ainsi qu'un moteur d'optimisation utilisant Google OR-Tools.

### Technologies utilisées

- **Spring Boot 3.5.0**
- **Java 25**
- **Maven**
- **MySQL**
- **Spring Security** (JWT)
- **Google OR-Tools**
- **Spring WebSocket**
- **Apache POI** (Export Excel)
- **iText** (Export PDF)

---

## Prérequis

Avant d'installer et de démarrer le backend, assurez-vous d'avoir les éléments suivants installés sur votre machine :

- **Java 25** ou supérieur
- **Maven 3.8+**
- **MySQL 8.0+**
- Un IDE (IntelliJ IDEA, Eclipse, VS Code)

---

## Installation

### 1. Cloner le projet

```bash
cd D:\vrp-project\backend
```

### 2. Compiler le projet avec Maven

```bash
mvn clean install
```

### 3. Configurer la base de données MySQL

Créez une base de données MySQL nommée `vrp_db` :

```sql
CREATE DATABASE vrp_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

---

## Configuration

Le fichier de configuration principal est `src/main/resources/application.properties`.

### Configuration de la base de données

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/vrp_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=Europe/Paris&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

**Note :** Modifiez le nom d'utilisateur et le mot de passe selon votre configuration MySQL.

### Configuration JWT

```properties
jwt.secret=maCleSecretePourJWTVRP2024SuperLongueEtSecretePourHS512Algorithm
jwt.expiration=86400000
```

- `jwt.secret` : Clé secrète pour la signature des tokens JWT (à modifier en production)
- `jwt.expiration` : Durée de validité du token en millisecondes (86400000 = 24 heures)

### Configuration CORS

```properties
cors.allowed-origins=http://localhost:4200
```

**Note :** Modifiez cette valeur pour correspondre à l'URL de votre frontend en production.

---

## Démarrage

### Démarrage via Maven

```bash
mvn spring-boot:run
```

### Démarrage via l'IDE

Exécutez la classe principale `VrpApplication.java` située dans `src/main/java/com/vrp/VrpApplication.java`.

Le serveur démarrera sur le port **8080** par défaut.

### Vérification du démarrage

Ouvrez votre navigateur et accédez à :
```
http://localhost:8080
```

Vous devriez voir un message de confirmation ou une erreur 404 (normal, car il n'y a pas de racine configurée).

---

## API REST

L'API REST est accessible à l'URL de base : `http://localhost:8080/api`

### Authentification

#### Inscription

**Endpoint :** `POST /api/auth/inscription`

**Body :**
```json
{
  "nomUtilisateur": "client1",
  "motDePasse": "password123",
  "email": "client1@example.com",
  "role": "CLIENT"
}
```

**Réponse :** 201 Created

#### Connexion

**Endpoint :** `POST /api/auth/connexion`

**Body :**
```json
{
  "nomUtilisateur": "admin",
  "motDePasse": "password123"
}
```

**Réponse :**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "role": "ADMIN",
  "nomUtilisateur": "admin"
}
```

**Note :** Le token JWT doit être inclus dans l'en-tête `Authorization` pour toutes les requêtes protégées :
```
Authorization: Bearer <token>
```

### Clients

#### Obtenir tous les clients

**Endpoint :** `GET /api/clients`

**Réponse :**
```json
[
  {
    "id": 1,
    "nom": "Client A",
    "adresse": "15 Rue du Commerce",
    "latitude": 48.8606,
    "longitude": 2.3376,
    "ville": "Paris",
    "quantiteDemandee": 500.0,
    "estActif": true
  }
]
```

#### Obtenir un client par ID

**Endpoint :** `GET /api/clients/{id}`

#### Créer un client

**Endpoint :** `POST /api/clients`

**Body :**
```json
{
  "nom": "Nouveau Client",
  "adresse": "123 Rue de la Paix",
  "latitude": 48.8660,
  "longitude": 2.3250,
  "ville": "Paris",
  "quantiteDemandee": 750.0,
  "tempsService": 30,
  "priorite": 1
}
```

#### Mettre à jour un client

**Endpoint :** `PUT /api/clients/{id}`

#### Supprimer un client

**Endpoint :** `DELETE /api/clients/{id}`

### Véhicules

#### Obtenir tous les véhicules

**Endpoint :** `GET /api/vehicules`

#### Obtenir un véhicule par ID

**Endpoint :** `GET /api/vehicules/{id}`

#### Créer un véhicule

**Endpoint :** `POST /api/vehicules`

**Body :**
```json
{
  "immatriculation": "AB-123-CD",
  "modele": "Renault Master",
  "capacitePoids": 3500.0,
  "capaciteVolume": 15.0,
  "depotId": 1,
  "heureDebutTravail": "08:00:00",
  "heureFinTravail": "18:00:00",
  "coutKilometre": 0.50
}
```

#### Mettre à jour un véhicule

**Endpoint :** `PUT /api/vehicules/{id}`

#### Supprimer un véhicule

**Endpoint :** `DELETE /api/vehicules/{id}`

### Dépôts

#### Obtenir tous les dépôts

**Endpoint :** `GET /api/depots`

#### Créer un dépôt

**Endpoint :** `POST /api/depots`

**Body :**
```json
{
  "nom": "Dépôt Paris",
  "adresse": "123 Rue de Paris",
  "latitude": 48.8566,
  "longitude": 2.3522,
  "ville": "Paris",
  "pays": "France"
}
```

### Optimisation

#### Lancer l'optimisation

**Endpoint :** `POST /api/optimisation/lancer`

**Rôles requis :** ADMIN

**Réponse :**
```json
{
  "message": "Calcul d'optimisation lancé",
  "taskId": "task-123456"
}
```

#### Obtenir le statut

**Endpoint :** `GET /api/optimisation/statut/{taskId}`

### Tournées

#### Obtenir toutes les tournées

**Endpoint :** `GET /api/tournees`

#### Obtenir une tournée par ID

**Endpoint :** `GET /api/tournees/{id}`

---

## Sécurité

### Rôles

L'application utilise deux rôles :

- **ADMIN** : Accès complet à toutes les fonctionnalités (CRUD, optimisation)
- **CLIENT** : Accès en lecture seule aux données

### Protection des endpoints

- Les endpoints d'authentification (`/api/auth/*`) sont publics
- Les endpoints CRUD nécessitent une authentification valide
- L'endpoint d'optimisation nécessite le rôle ADMIN
- Les endpoints de lecture sont accessibles aux rôles ADMIN et CLIENT

### JWT

Le token JWT est généré lors de la connexion et doit être inclus dans l'en-tête `Authorization` :

```
Authorization: Bearer <token>
```

Le token expire après 24 heures par défaut.

---

## WebSocket

L'application utilise WebSocket pour la communication asynchrone lors du calcul d'optimisation.

### Endpoint WebSocket

```
ws://localhost:8080/ws-optimisation
```

### Topic

```
/topic/optimisation/{taskId}
```

### Utilisation

Le frontend peut s'abonner au topic pour recevoir les mises à jour en temps réel du calcul d'optimisation.

---

## Données d'échantillon

Le fichier `src/main/resources/data.sql` contient des données d'échantillon qui sont automatiquement insérées au démarrage de l'application.

### Données incluses

- **3 utilisateurs** (admin, client1, client2)
- **3 dépôts** (Paris, Lyon, Marseille)
- **5 véhicules** (avec différentes capacités)
- **10 clients** (avec coordonnées GPS et demandes)

### Mot de passe par défaut

Pour tous les utilisateurs de démonstration :
```
password
```

**Note :** En production, changez ces mots de passe immédiatement.

---

## Dépannage

### Erreur de connexion à la base de données

Vérifiez que :
- MySQL est en cours d'exécution
- Les identifiants dans `application.properties` sont corrects
- La base de données `vrp_db` existe

### Erreur de compilation

Exécutez :
```bash
mvn clean install
```

### Erreur de port déjà utilisé

Modifiez le port dans `application.properties` :
```properties
server.port=8081
```

---

## Support

Pour toute question ou problème, contactez l'équipe de développement.
