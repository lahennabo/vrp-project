# Manuel d'Utilisation - Backend VRP (Vehicle Routing Problem)

## Table des Matières

1. [Introduction](#introduction)
2. [Prérequis](#prérequis)
3. [Installation](#installation)
4. [Configuration](#configuration)
5. [Structure du Projet](#structure-du-projet)
6. [API REST](#api-rest)
7. [Sécurité](#sécurité)
8. [Base de Données](#base-de-données)
9. [Déploiement](#déploiement)
10. [Dépannage](#dépannage)

---

## Introduction

Le backend VRP est une application Spring Boot 3.5.0 qui fournit une API REST pour optimiser les tournées de livraison 
(Vehicle Routing Problem). L'application utilise Spring Security avec JWT pour l'authentification des administrateurs 
et des clients, et intègre un moteur d'optimisation pour calculer les itinéraires les plus efficaces.

### Technologies Utilisées

- **Spring Boot 3.5.0** - Framework principal
- **Java 25** - Langage de programmation
- **Maven** - Gestion des dépendances
- **MySQL** - Base de données relationnelle
- **Spring Security** - Sécurité et authentification
- **JWT (JSON Web Token)** - Gestion des tokens d'authentification
- **Spring Data JPA** - Persistance des données
- **Lombok** - Réduction du code boilerplate
- **WebSocket** - Communication temps réel pour l'optimisation
- **Google OR-Tools** - Moteur d'optimisation VRP

---

## Prérequis

Avant d'installer et d'exécuter le backend, assurez-vous d'avoir les éléments suivants installés sur votre machine :

- **Java 25** ou supérieur
- **Maven 3.8+**
- **MySQL 8.0+**
- **IDE** (IntelliJ IDEA, Eclipse, ou VS Code)
- **Git** (optionnel, pour le contrôle de version)

### Vérification des Prérequis

```bash
# Vérifier Java
java -version

# Vérifier Maven
mvn -version

# Vérifier MySQL
mysql --version
```

---

## Installation

### 1. Cloner le Projet

```bash
git clone https://github.com/votre-repo/vrp-project.git
cd vrp-project/backend
```

### 2. Compiler le Projet

```bash
mvn clean install
```

### 3. Exécuter l'Application

```bash
mvn spring-boot:run
```

L'application démarrera sur le port 8080 par défaut.

---

## Configuration

### Configuration de la Base de Données

Le fichier `application.properties` contient la configuration de la connexion à la base de données MySQL :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/vrp_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=Europe/Paris&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

**Pour modifier la configuration :**

1. Ouvrez `src/main/resources/application.properties`
2. Modifiez les valeurs selon votre environnement
3. Redémarrez l'application

### Configuration JWT

```properties
jwt.secret=maCleSecretePourJWTVRP2024SuperLongueEtSecretePourHS512Algorithm
jwt.expiration=86400000
```

- `jwt.secret` : Clé secrète pour la signature des tokens (24h par défaut)
- `jwt.expiration` : Durée de validité du token en millisecondes

### Configuration CORS

```properties
cors.allowed-origins=http://localhost:4200
```

Modifiez cette valeur pour autoriser d'autres origines (ex: votre domaine de production).

---

## Structure du Projet

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/vrp/
│   │   │   ├── controleur/          # Contrôleurs REST
│   │   │   ├── entite/              # Entités JPA
│   │   │   ├── repository/          # Repositories Spring Data
│   │   │   ├── service/             # Services métier
│   │   │   ├── securite/            # Configuration sécurité
│   │   │   ├── config/              # Configuration WebSocket
│   │   │   ├── optimisation/        # Moteur d'optimisation VRP
│   │   │   └── VrpApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── data.sql             # Données d'échantillon
│   └── test/
└── pom.xml
```

### Entités

- **Utilisateur** : Utilisateurs du système (ADMIN, CLIENT)
- **Depot** : Dépôts/Entrepôts de départ des véhicules
- **Vehicule** : Véhicules de livraison
- **Client** : Points de livraison
- **Tournee** : Tournées calculées
- **EtapeTournee** : Étapes d'une tournée

---

## API REST

### Authentification

#### Inscription

```http
POST /api/auth/inscription
Content-Type: application/json

{
  "nomUtilisateur": "admin",
  "motDePasse": "password123",
  "email": "admin@vrp.com",
  "role": "ADMIN"
}
```

#### Connexion

```http
POST /api/auth/connexion
Content-Type: application/json

{
  "nomUtilisateur": "admin",
  "motDePasse": "password123"
}
```

**Réponse :**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "role": "ADMIN",
  "nomUtilisateur": "admin"
}
```

### Dépôts

#### Obtenir Tous les Dépôts

```http
GET /api/depots
Authorization: Bearer {token}
```

#### Obtenir un Dépôt par ID

```http
GET /api/depots/{id}
Authorization: Bearer {token}
```

#### Créer un Dépôt (Admin uniquement)

```http
POST /api/depots
Authorization: Bearer {token}
Content-Type: application/json

{
  "nom": "Dépôt Paris",
  "adresse": "123 Rue de Paris",
  "latitude": 48.8566,
  "longitude": 2.3522,
  "codePostal": "75001",
  "ville": "Paris",
  "pays": "France"
}
```

#### Modifier un Dépôt (Admin uniquement)

```http
PUT /api/depots/{id}
Authorization: Bearer {token}
Content-Type: application/json
```

#### Supprimer un Dépôt (Admin uniquement)

```http
DELETE /api/depots/{id}
Authorization: Bearer {token}
```

### Véhicules

#### Obtenir Tous les Véhicules

```http
GET /api/vehicules
Authorization: Bearer {token}
```

#### Obtenir un Véhicule par ID

```http
GET /api/vehicules/{id}
Authorization: Bearer {token}
```

#### Obtenir les Véhicules par Dépôt

```http
GET /api/vehicules/depot/{depotId}
Authorization: Bearer {token}
```

#### Créer un Véhicule (Admin uniquement)

```http
POST /api/vehicules
Authorization: Bearer {token}
Content-Type: application/json

{
  "immatriculation": "AB-123-CD",
  "modele": "Renault Master",
  "capacitePoids": 3500.0,
  "capaciteVolume": 15.0,
  "depotId": 1,
  "heureDebutTravail": "08:00:00",
  "heureFinTravail": "18:00:00",
  "tempsServiceMax": 480,
  "coutKilometre": 0.50
}
```

#### Modifier un Véhicule (Admin uniquement)

```http
PUT /api/vehicules/{id}
Authorization: Bearer {token}
Content-Type: application/json
```

#### Supprimer un Véhicule (Admin uniquement)

```http
DELETE /api/vehicules/{id}
Authorization: Bearer {token}
```

### Clients

#### Obtenir Tous les Clients

```http
GET /api/clients
Authorization: Bearer {token}
```

#### Obtenir un Client par ID

```http
GET /api/clients/{id}
Authorization: Bearer {token}
```

#### Obtenir les Clients par Ville

```http
GET /api/clients/ville/{ville}
Authorization: Bearer {token}
```

#### Créer un Client (Admin uniquement)

```http
POST /api/clients
Authorization: Bearer {token}
Content-Type: application/json

{
  "nom": "Client A",
  "adresse": "15 Rue du Commerce",
  "latitude": 48.8606,
  "longitude": 2.3376,
  "codePostal": "75002",
  "ville": "Paris",
  "pays": "France",
  "quantiteDemandee": 500.0,
  "fenetreDebut": "09:00:00",
  "fenetreFin": "11:00:00",
  "tempsService": 30,
  "priorite": 1,
  "telephone": "01 23 45 67 89",
  "email": "clientA@email.com"
}
```

#### Modifier un Client (Admin uniquement)

```http
PUT /api/clients/{id}
Authorization: Bearer {token}
Content-Type: application/json
```

#### Supprimer un Client (Admin uniquement)

```http
DELETE /api/clients/{id}
Authorization: Bearer {token}
```

### Tournées

#### Obtenir Toutes les Tournées

```http
GET /api/tournees
Authorization: Bearer {token}
```

#### Obtenir une Tournée par ID

```http
GET /api/tournees/{id}
Authorization: Bearer {token}
```

#### Obtenir les Tournées par Période

```http
GET /api/tournees/periode?debut=2024-01-01T00:00:00&fin=2024-12-31T23:59:59
Authorization: Bearer {token}
```

#### Obtenir les Tournées par Véhicule

```http
GET /api/tournees/vehicule/{vehiculeId}
Authorization: Bearer {token}
```

#### Créer une Tournée (Admin uniquement)

```http
POST /api/tournees
Authorization: Bearer {token}
Content-Type: application/json

{
  "vehiculeId": 1,
  "dateTournee": "2024-01-15T08:00:00",
  "statut": "PLANIFIE"
}
```

#### Modifier une Tournée (Admin uniquement)

```http
PUT /api/tournees/{id}
Authorization: Bearer {token}
Content-Type: application/json
```

#### Supprimer une Tournée (Admin uniquement)

```http
DELETE /api/tournees/{id}
Authorization: Bearer {token}
```

### Optimisation

#### Lancer l'Optimisation (Admin uniquement)

```http
POST /api/optimisation/lancer
Authorization: Bearer {token}
```

**Réponse :**
```json
{
  "message": "Calcul d'optimisation lancé",
  "taskId": "550e8400-e29b-41d4-a716-446655440000"
}
```

#### Obtenir le Statut d'une Tâche

```http
GET /api/optimisation/statut/{taskId}
Authorization: Bearer {token}
```

---

## Sécurité

### JWT Token

L'application utilise des tokens JWT pour l'authentification. Le token doit être inclus dans l'en-tête Authorization :

```http
Authorization: Bearer {token}
```

### Rôles

- **ADMIN** : Accès complet à l'administration et à l'optimisation
- **CLIENT** : Accès en lecture seule aux données

### Endpoints Sécurisés

Les endpoints suivants nécessitent une authentification :

- `/api/admin/**` : Nécessite le rôle ADMIN
- `/api/client/**` : Nécessite le rôle CLIENT

### Endpoints Publics

Les endpoints suivants sont accessibles sans authentification :

- `/api/auth/inscription`
- `/api/auth/connexion`

---

## Base de Données

### Schéma

La base de données `vrp_db` contient les tables suivantes :

- `utilisateurs` : Utilisateurs du système
- `depots` : Dépôts/Entrepôts
- `vehicules` : Véhicules de livraison
- `clients` : Points de livraison
- `tournees` : Tournées calculées
- `etape_tournees` : Étapes des tournées

### Données d'Échantillon

Le fichier `data.sql` contient des données d'échantillon qui sont automatiquement insérées au démarrage de l'application :

- 3 utilisateurs (1 admin, 2 clients)
- 3 dépôts (Paris, Lyon, Marseille)
- 5 véhicules
- 15 clients (10 à Paris, 3 à Lyon, 2 à Marseille)

### Comptes de Test

**Administrateur :**
- Nom d'utilisateur : `admin`
- Mot de passe : `password`

**Clients :**
- Nom d'utilisateur : `client1`
- Mot de passe : `password`
- Nom d'utilisateur : `client2`
- Mot de passe : `password`

---

## Déploiement

### Déploiement Local

1. Assurez-vous que MySQL est en cours d'exécution
2. Configurez `application.properties`
3. Exécutez : `mvn spring-boot:run`

### Déploiement en Production

1. **Compiler le JAR :**
   ```bash
   mvn clean package
   ```

2. **Exécuter le JAR :**
   ```bash
   java -jar target/vrp-backend-1.0.0.jar
   ```

3. **Configuration Production :**
   - Modifiez `application.properties` pour l'environnement de production
   - Utilisez une base de données MySQL en production
   - Changez la clé secrète JWT
   - Configurez les origines CORS appropriées

### Docker (Optionnel)

Créez un `Dockerfile` :

```dockerfile
FROM openjdk:25
COPY target/vrp-backend-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

Construisez et exécutez :

```bash
docker build -t vrp-backend .
docker run -p 8080:8080 vrp-backend
```

---

## Dépannage

### Erreur de Connexion à la Base de Données

**Problème :** `Communications link failure`

**Solution :**
1. Vérifiez que MySQL est en cours d'exécution
2. Vérifiez les identifiants dans `application.properties`
3. Vérifiez que la base de données `vrp_db` existe

### Erreur de Compilation

**Problème :** Erreur lors de `mvn clean install`

**Solution :**
1. Vérifiez que Java 25 est installé
2. Nettoyez le cache Maven : `mvn clean`
3. Supprimez le dossier `target` et réessayez

### Token JWT Invalide

**Problème :** `401 Unauthorized`

**Solution :**
1. Vérifiez que le token est inclus dans l'en-tête Authorization
2. Vérifiez que le token n'a pas expiré
3. Reconnectez-vous pour obtenir un nouveau token

### Erreur CORS

**Problème :** `Access blocked by CORS policy`

**Solution :**
1. Vérifiez la configuration CORS dans `application.properties`
2. Ajoutez l'origine de votre frontend dans la configuration

### Optimisation en Échec

**Problème :** L'optimisation ne retourne pas de résultat

**Solution :**
1. Vérifiez qu'il y a des véhicules et des clients actifs
2. Vérifiez que les coordonnées GPS sont correctes
3. Vérifiez les logs du backend pour les erreurs

---

## Support

Pour toute question ou problème, contactez l'équipe de développement à l'adresse : support@vrp.com
