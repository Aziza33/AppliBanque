# AppliBanque

Application de gestion bancaire développée avec Spring Boot dans le cadre du Master Informatique à Ynov Campus Bordeaux.

AppliBanque est un projet fil rouge réalisé progressivement au cours de six travaux pratiques (TP1 à TP6), complétés par un TP supplémentaire consacré à l'intégration d'un nouveau cas d'utilisation métier : la consultation des cours de bourse.

L'application permet aux utilisateurs de gérer leurs comptes bancaires depuis un espace personnel sécurisé et de consulter des cours de bourse fictifs.

Le projet repose sur une architecture hexagonale et s'appuie sur les principes DDD, SOLID et DRY afin de favoriser la séparation des responsabilités, la maintenabilité et l'évolutivité du code.

---

## Sommaire

- [1. Aperçu de l'application](#1-aperçu-de-lapplication)
- [2. Fonctionnalités](#2-fonctionnalités)
- [3. Technologies utilisées](#3-technologies-utilisées)
- [4. Architecture du projet](#4-architecture-du-projet)
- [5. Fonctionnement du use case ListStocks](#5-fonctionnement-du-use-case-liststocks)
- [6. Base de données](#6-base-de-données)
- [7. Installation et démarrage](#7-installation-et-démarrage)
- [8. API REST](#8-api-rest)
- [9. Documentation Swagger](#9-documentation-swagger)
- [10. Interface utilisateur](#10-interface-utilisateur)
- [11. Sécurité](#11-sécurité)
- [12. Tests et validation](#12-tests-et-validation)
- [13. Bonnes pratiques de développement](#13-bonnes-pratiques-de-développement)
- [14. Contexte pédagogique](#14-contexte-pédagogique)
- [15. Perspectives d'évolution](#15-perspectives-dévolution)
- [16. Conclusion](#16-conclusion)

---

## 1. Aperçu de l'application

### Page de connexion

Authentification sécurisée permettant à chaque utilisateur d'accéder à son espace bancaire personnel.

![Page de connexion](docs/screenshots/login.png)

### Page d'inscription

Création d'un utilisateur et de son profil client associé.

![Page d'inscription](docs/screenshots/register.png)

### Espace bancaire personnel

Consultation du profil, affichage des indicateurs bancaires, création et consultation des comptes personnels.

![Espace bancaire personnel](docs/screenshots/accounts.png)

### Consultation des cours de bourse

Consultation des cours de bourse depuis une API REST sécurisée, avec indicateurs, recherche dynamique et affichage des variations.

![Cours de bourse](docs/screenshots/stocks.png)

### Documentation des API REST

Documentation interactive des endpoints avec Swagger et OpenAPI.

![Documentation Swagger](docs/screenshots/swagger.png)

---

## 2. Fonctionnalités

### Authentification et sécurité

- Inscription d'un utilisateur avec création du client associé.
- Connexion par identifiant et mot de passe.
- Hachage des mots de passe avec BCrypt.
- Authentification par token JWT.
- Protection des API REST avec Spring Security.
- Isolation des données bancaires par utilisateur.
- Gestion de l'expiration des tokens.
- Déconnexion et redirection vers la page de connexion.

### Gestion des clients

- Création d'un client lors de l'inscription.
- Consultation du profil du client connecté.
- Affichage personnalisé de l'espace bancaire.
- Validation des informations personnelles.
- Gestion des erreurs métier.

### Gestion des comptes bancaires

- Création de comptes bancaires.
- Consultation des comptes personnels.
- Gestion des différents types de comptes.
- Affichage du nombre de comptes.
- Calcul et affichage du solde total.
- Actualisation dynamique de la liste des comptes.
- Validation des données.
- Gestion des erreurs et messages de confirmation.

### Consultation des cours de bourse

- Consultation de dix actions d'entreprises françaises.
- Stockage des cours dans PostgreSQL.
- Initialisation des données avec Liquibase.
- Chargement dynamique depuis une API REST sécurisée.
- Affichage des cours en euros.
- Affichage des variations en pourcentage.
- Identification visuelle des hausses et des baisses.
- Indicateurs de synthèse.
- Recherche par nom ou symbole boursier.
- Actualisation des données sans rechargement complet de la page.

Les cours de bourse sont des données fictives destinées à la démonstration.

Aucune API boursière externe n'est utilisée.

---

## 3. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java 25 | Langage de programmation backend |
| Spring Boot | Framework applicatif |
| Spring Web | API REST et Spring MVC |
| Spring Security | Authentification et autorisation |
| JWT | Authentification sans session serveur |
| BCrypt | Hachage des mots de passe |
| Spring Data JPA | Persistance des données |
| Hibernate | Mapping objet-relationnel |
| PostgreSQL | Base de données relationnelle |
| Liquibase | Gestion des migrations |
| ULID | Génération des identifiants |
| Thymeleaf | Moteur de templates HTML |
| Alpine.js | Interactions dynamiques |
| Bootstrap 5 | Interface utilisateur responsive |
| HTML / CSS / JavaScript | Développement frontend |
| Swagger / OpenAPI | Documentation et tests des API |
| Gradle | Gestion des dépendances et compilation |
| JUnit | Tests automatisés |
| Git / GitHub | Gestion de versions |
| IntelliJ IDEA | Environnement de développement |

---

## 4. Architecture du projet

L'application repose sur une architecture hexagonale, également appelée Ports and Adapters.

Cette architecture permet d'isoler la logique métier des dépendances techniques, notamment des frameworks, de la base de données et de l'interface utilisateur.

Elle favorise :

- La séparation des responsabilités.
- L'indépendance du domaine métier.
- Le faible couplage entre les composants.
- La testabilité.
- La maintenabilité.
- L'ajout de nouvelles fonctionnalités.

### Vue d'ensemble de l'architecture

```mermaid
flowchart LR
    A["Utilisateur"]
    B["Thymeleaf / Alpine.js"]
    C["Driving - Adaptateurs entrants"]
    D["Domain - Use cases et modèles"]
    E["Ports du domaine"]
    F["Driven - Adaptateurs sortants"]
    G[("PostgreSQL")]

    A --> B
    B --> C
    C --> D
    D --> E
    F -.->|Implémente| E
    F --> G
```

### Organisation des dossiers

```text
AppliBanque/
├── docs/
│   └── screenshots/
│       ├── login.png
│       ├── register.png
│       ├── accounts.png
│       ├── stocks.png
│       └── swagger.png
│
├── src/
│   ├── main/
│   │   ├── java/com/AppliBanque/Appli/
│   │   │   ├── domain/
│   │   │   │   ├── model/
│   │   │   │   ├── port/
│   │   │   │   ├── usecase/
│   │   │   │   └── exception/
│   │   │   │
│   │   │   └── infrastructure/
│   │   │       ├── application/
│   │   │       │   └── config/
│   │   │       │
│   │   │       ├── driving/
│   │   │       │   ├── rest/
│   │   │       │   │   ├── dto/
│   │   │       │   │   └── exception/
│   │   │       │   ├── security/
│   │   │       │   └── web/
│   │   │       │
│   │   │       └── driven/
│   │   │           ├── jpa/
│   │   │           └── security/
│   │   │
│   │   └── resources/
│   │       ├── db/
│   │       │   └── changelog/
│   │       │       └── db.changelog-master.yaml
│   │       │
│   │       ├── static/
│   │       │   ├── css/
│   │       │   │   └── style.css
│   │       │   └── js/
│   │       │       ├── app.js
│   │       │       ├── auth.js
│   │       │       └── stocks.js
│   │       │
│   │       ├── templates/
│   │       │   ├── fragments/
│   │       │   │   ├── navbar.html
│   │       │   │   └── footer.html
│   │       │   ├── accounts.html
│   │       │   ├── stocks.html
│   │       │   ├── login.html
│   │       │   ├── register.html
│   │       │   └── index.html
│   │       │
│   │       └── application.yaml
│   │
│   └── test/
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── compose.yaml
├── gradlew
├── gradlew.bat
├── .gitignore
└── README.md
```

### Domain — Cœur métier

La couche Domain contient les règles métier de l'application.

Elle est indépendante des frameworks techniques, de JPA et de PostgreSQL.

#### Modèles métier

| Modèle | Responsabilité |
|---|---|
| Client | Représentation d'un client bancaire |
| Account | Représentation d'un compte bancaire |
| AccountType | Définition des types de comptes |
| User | Représentation d'un utilisateur |
| Stock | Représentation d'une action boursière |

#### Ports

Les ports définissent les contrats utilisés par le domaine pour communiquer avec les services techniques.

| Port | Responsabilité |
|---|---|
| ClientRepository | Persistance des clients |
| AccountRepository | Persistance des comptes |
| UserRepository | Persistance des utilisateurs |
| StockRepository | Consultation des cours de bourse |
| PasswordHasher | Hachage et vérification des mots de passe |

#### Use cases

Les cas d'utilisation représentent les actions métier de l'application.

| Use case | Responsabilité |
|---|---|
| CreateClient | Créer un client |
| ListClients | Lister les clients |
| GetClient | Récupérer un client |
| CreateAccount | Créer un compte bancaire |
| ListAccounts | Consulter les comptes d'un client |
| CreateUser | Créer un utilisateur |
| FindUser | Rechercher un utilisateur |
| ListStocks | Consulter les cours de bourse |

#### Exceptions métier

Les exceptions métier permettent de signaler les situations invalides et de préserver la cohérence des données.

### Driving — Adaptateurs entrants

Cette couche permet aux utilisateurs et aux systèmes externes d'interagir avec le domaine.

Elle contient :

- Les contrôleurs REST.
- Les contrôleurs Web.
- Les DTO.
- La gestion centralisée des exceptions.
- Les composants de sécurité JWT.

Principaux contrôleurs :

| Contrôleur | Responsabilité |
|---|---|
| AuthController | Inscription et connexion |
| ClientController | Consultation du profil client |
| AccountController | Gestion des comptes bancaires |
| AccountTypeController | Consultation des types de comptes |
| StockController | Consultation des cours de bourse |
| PageController | Navigation et affichage des pages Web |

### Driven — Adaptateurs sortants

Cette couche permet au domaine de communiquer avec les services techniques.

Elle contient :

- Les entités JPA.
- Les repositories Spring Data JPA.
- Les implémentations des ports du domaine.
- L'implémentation du hachage BCrypt.

Les adaptateurs sortants assurent notamment la conversion entre les entités de persistance et les modèles métier.

### Application — Configuration

Cette couche assure la configuration et l'assemblage des différents composants de l'application.

Elle contient notamment :

| Classe | Responsabilité |
|---|---|
| UseCaseConfiguration | Déclaration et injection des use cases |
| SecurityConfiguration | Configuration de Spring Security |
| OpenApiConfig | Configuration de Swagger et OpenAPI |

L'injection des dépendances est réalisée principalement par constructeur.

---

## 5. Fonctionnement du use case ListStocks

Le TP supplémentaire consiste à intégrer un nouveau cas d'utilisation métier permettant de consulter les cours de bourse.

Cette fonctionnalité respecte l'architecture hexagonale existante et reste indépendante de la gestion des comptes bancaires.

### Flux de récupération des données

```mermaid
flowchart TD
    A["Interface Thymeleaf / Alpine.js"]
    B["GET /api/stocks"]
    C["JwtAuthenticationFilter"]
    D["StockController"]
    E["ListStocks"]
    F["StockRepository - Port"]
    G["JpaStockRepository - Adaptateur"]
    H["JpaStockSpringRepository"]
    I[("PostgreSQL - stocks")]

    A --> B
    B --> C
    C --> D
    D --> E
    E --> F
    F -->|Appel via le port| G
    G --> H
    H --> I
```

### Composants métier

| Composant | Type | Responsabilité |
|---|---|---|
| Stock | Record | Représentation métier d'une action |
| StockRepository | Interface | Port de persistance |
| ListStocks | Class | Cas d'utilisation de consultation |

### Composants techniques

| Composant | Responsabilité |
|---|---|
| StockEntity | Mapping avec la table stocks |
| JpaStockSpringRepository | Accès aux données avec Spring Data JPA |
| JpaStockRepository | Implémentation du port métier |
| StockController | Exposition de l'API REST |
| StockDTO | Transfert des données vers le frontend |
| UseCaseConfiguration | Injection du use case ListStocks |
| stocks.js | Gestion dynamique de l'interface |
| stocks.html | Affichage des cours de bourse |

### Fonctionnement

1. L'utilisateur accède à la page des cours de bourse.
2. Alpine.js déclenche une requête GET vers /api/stocks.
3. Le token JWT est transmis dans le header Authorization.
4. Spring Security vérifie l'authentification.
5. StockController appelle le use case ListStocks.
6. ListStocks utilise le port StockRepository.
7. L'adaptateur JPA récupère les données dans PostgreSQL.
8. Les données sont converties en modèles métier puis en DTO.
9. L'API retourne les données au format JSON.
10. Alpine.js actualise l'interface utilisateur.

Cette fonctionnalité illustre la capacité à enrichir une application existante sans modifier les règles métier des fonctionnalités bancaires.

---

## 6. Base de données

L'application utilise PostgreSQL pour assurer la persistance des données.

### Tables métier

| Table | Description |
|---|---|
| clients | Informations personnelles des clients |
| accounts | Comptes bancaires associés aux clients |
| users | Utilisateurs et mots de passe hachés |
| stocks | Cours de bourse fictifs |

### Relations entre les tables

```mermaid
erDiagram
    CLIENTS ||--o{ ACCOUNTS : possede
    CLIENTS ||--o| USERS : associe

    CLIENTS {
        varchar id PK
    }

    ACCOUNTS {
        varchar id PK
        varchar client_id FK
    }

    USERS {
        varchar id PK
        varchar login UK
        varchar password
        varchar client_id FK
    }

    STOCKS {
        varchar id PK
        varchar symbol UK
        varchar name
        numeric price
        numeric variation
    }
```

La table stocks est indépendante des autres tables.

Tous les utilisateurs authentifiés peuvent consulter les mêmes cours de bourse.

### Gestion des migrations avec Liquibase

Liquibase permet de versionner et d'appliquer automatiquement les modifications du schéma de base de données.

Les migrations permettent notamment :

- La création des tables clients et accounts.
- La création de la table users.
- La création de la table stocks.
- L'ajout des contraintes d'intégrité.
- L'initialisation des dix cours de bourse fictifs.

Les migrations sont centralisées dans :

```text
src/main/resources/db/changelog/db.changelog-master.yaml
```

### Données boursières de démonstration

| Symbole | Entreprise | Cours | Variation |
|---|---|---:|---:|
| AIR | Airbus | 165,80 € | +1,25 % |
| MC | LVMH | 625,40 € | -0,85 % |
| BNP | BNP Paribas | 72,35 € | +2,10 % |
| TTE | TotalEnergies | 58,90 € | -1,30 % |
| OR | L'Oréal | 385,60 € | +0,75 % |
| SAN | Sanofi | 95,20 € | -0,45 % |
| SU | Schneider Electric | 245,70 € | +1,80 % |
| ORA | Orange | 12,45 € | 0,00 % |
| CAP | Capgemini | 172,30 € | +2,45 % |
| DSY | Dassault Systèmes | 38,65 € | -1,15 % |

Ces données sont définies en dur dans une migration Liquibase, puis enregistrées dans PostgreSQL.

Elles sont récupérées dynamiquement par l'application via son API REST interne.

Ces valeurs sont fictives et ne correspondent pas aux cours réels du marché.

### Indicateurs boursiers

Les indicateurs sont calculés dynamiquement à partir des données récupérées :

- Nombre total d'actions : 10.
- Actions en hausse : 5.
- Actions en baisse : 4.
- Actions stables : 1.

---

## 7. Installation et démarrage

### Prérequis

- JDK 25.
- PostgreSQL.
- Git.
- IntelliJ IDEA ou un autre environnement de développement Java.
- Une connexion Internet pour télécharger les dépendances et les bibliothèques frontend.

Le projet utilise Gradle Wrapper.

Il n'est donc pas nécessaire d'installer Gradle globalement.

Docker n'est pas nécessaire pour un démarrage avec une instance PostgreSQL locale.

### Cloner le projet

```bash
git clone -b master https://github.com/Aziza33/AppliBanque.git
cd AppliBanque
```

### Vérifier la version de Java

```bash
java -version
```

### Vérifier Gradle

```bash
./gradlew --version
```

### Créer la base de données

Créer une base PostgreSQL nommée applibanque depuis pgAdmin ou avec la commande SQL suivante :

```sql
CREATE DATABASE applibanque;
```

### Configuration PostgreSQL

La configuration par défaut est la suivante :

| Paramètre | Valeur |
|---|---|
| Hôte | localhost |
| Port | 5432 |
| Base de données | applibanque |
| Utilisateur | postgres |

Le fichier de configuration se trouve dans :

```text
src/main/resources/application.yaml
```

### Variables d'environnement

Pour des raisons de sécurité, les informations sensibles sont externalisées.

Deux variables d'environnement doivent être configurées :

| Variable | Description |
|---|---|
| POSTGRES_PASSWORD | Mot de passe PostgreSQL |
| JWT_SECRET | Clé secrète JWT encodée en Base64 |

#### Configuration depuis Git Bash

Saisir le mot de passe PostgreSQL :

```bash
read -rsp "Mot de passe PostgreSQL : " POSTGRES_PASSWORD
echo
export POSTGRES_PASSWORD
```

Générer une clé JWT de 256 bits avec OpenSSL :

```bash
export JWT_SECRET="$(openssl rand -base64 32)"
```

OpenSSL doit être disponible pour utiliser cette commande.

Il est recommandé de conserver une clé stable entre les démarrages de l'application.

Les variables exportées dans Git Bash sont disponibles uniquement dans la session du terminal concernée et ses processus enfants.

#### Configuration depuis IntelliJ IDEA

1. Ouvrir le projet.
2. Accéder à Run > Edit Configurations.
3. Sélectionner la configuration Spring Boot.
4. Renseigner les variables POSTGRES_PASSWORD et JWT_SECRET.
5. Enregistrer la configuration localement.
6. Démarrer l'application.

Les secrets ne doivent jamais être enregistrés dans le dépôt GitHub.

### Compiler le projet

```bash
./gradlew compileJava
```

### Construire le projet

```bash
./gradlew build
```

### Démarrer l'application

```bash
./gradlew bootRun
```

Liquibase applique automatiquement les migrations au démarrage de l'application.

L'application est ensuite accessible à l'adresse :

[http://localhost:8080](http://localhost:8080)

---

## 8. API REST

Les API REST permettent la communication entre le frontend et le backend.

### Authentification

| Méthode | Endpoint | Description | Authentification |
|---|---|---|---|
| POST | /api/auth/register | Inscription | Non |
| POST | /api/auth/login | Connexion et génération du JWT | Non |

### Gestion du client

| Méthode | Endpoint | Description | Authentification |
|---|---|---|---|
| GET | /api/clients/me | Consultation du profil connecté | JWT |

### Gestion bancaire

| Méthode | Endpoint | Description | Authentification |
|---|---|---|---|
| GET | /api/accounts | Consultation des comptes personnels | JWT |
| POST | /api/accounts | Création d'un compte bancaire | JWT |
| GET | /api/account-types | Consultation des types de comptes | JWT |

### Cours de bourse

| Méthode | Endpoint | Description | Authentification |
|---|---|---|---|
| GET | /api/stocks | Consultation des cours de bourse | JWT |

### Authentification des requêtes

Les endpoints métier nécessitent un token JWT valide.

Le token doit être transmis dans le header HTTP :

```http
Authorization: Bearer <token>
```

### Codes de réponse HTTP

| Code | Signification |
|---|---|
| 200 | Requête réussie |
| 201 | Ressource créée |
| 400 | Données invalides |
| 401 | Authentification requise ou invalide |
| 403 | Accès interdit |
| 404 | Ressource introuvable |
| 405 | Méthode HTTP non autorisée |
| 409 | Conflit ou ressource déjà existante |
| 500 | Erreur interne du serveur |

La gestion des exceptions REST est centralisée dans GlobalExceptionHandler.

---

## 9. Documentation Swagger

La documentation OpenAPI permet de consulter et de tester les endpoints REST.

Swagger UI est accessible à l'adresse :

[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### Tester les endpoints sécurisés

1. Exécuter POST /api/auth/register ou POST /api/auth/login.
2. Récupérer le token JWT retourné.
3. Cliquer sur le bouton Authorize.
4. Renseigner le token sans ajouter le préfixe Bearer.
5. Exécuter les endpoints protégés.

### Exemple d'inscription

Endpoint :

```http
POST /api/auth/register
```

Corps de la requête :

```json
{
  "firstName": "Jean",
  "lastName": "Dupont",
  "login": "jeandupont",
  "password": "DemoBanque2026!"
}
```

### Exemple de connexion

Endpoint :

```http
POST /api/auth/login
```

Corps de la requête :

```json
{
  "login": "jeandupont",
  "password": "DemoBanque2026!"
}
```

Exemple de structure de réponse :

```json
{
  "token": "<JWT>",
  "login": "jeandupont",
  "clientId": "<identifiant-client>"
}
```

### Exemple de création d'un compte bancaire

Endpoint :

```http
POST /api/accounts
```

Corps de la requête :

```json
{
  "type": "CURRENT",
  "name": "Compte courant"
}
```

Le compte est automatiquement associé au client identifié par le JWT.

### Exemple de consultation des cours de bourse

Endpoint :

```http
GET /api/stocks
```

Exemple d'objet retourné dans la liste :

```json
{
  "id": "01J00000000000000000000001",
  "symbol": "AIR",
  "name": "Airbus",
  "price": 165.80,
  "variation": 1.25
}
```

L'API retourne les dix actions enregistrées dans PostgreSQL.

---

## 10. Interface utilisateur

L'interface utilisateur repose sur Thymeleaf, Alpine.js et Bootstrap 5.

### Pages disponibles

| Page | URL | Description |
|---|---|---|
| Accueil | / | Redirection vers la connexion |
| Connexion | /login | Authentification |
| Inscription | /register | Création d'un utilisateur |
| Mes comptes | /accounts | Espace bancaire personnel |
| Cours de bourse | /stocks | Consultation des actions |

### Thymeleaf

Thymeleaf permet de générer les pages HTML côté serveur.

Les fragments permettent de mutualiser les éléments communs de l'interface.

### Alpine.js

Alpine.js permet notamment :

- Le chargement dynamique des données.
- La gestion des formulaires.
- Les appels aux API REST.
- La gestion des états de chargement.
- L'affichage conditionnel.
- La gestion des erreurs.
- Le calcul des indicateurs.
- La recherche des cours de bourse.
- L'actualisation des données.

### Bootstrap

Bootstrap permet de créer une interface cohérente et responsive à partir de composants et de classes CSS réutilisables.

### Fragments réutilisables

Afin de respecter le principe DRY, les éléments communs sont centralisés dans :

```text
templates/fragments/
├── navbar.html
└── footer.html
```

La navbar est partagée entre les pages Mes comptes et Cours de bourse.

Le footer est partagé entre les pages de connexion, d'inscription, de gestion bancaire et de consultation des cours de bourse.

### Organisation JavaScript

| Fichier | Responsabilité |
|---|---|
| auth.js | Authentification, inscription, JWT et requêtes sécurisées |
| app.js | Gestion des comptes bancaires |
| stocks.js | Gestion des cours de bourse |

Le service Auth est mutualisé afin d'éviter la duplication de la logique d'authentification.

### Organisation CSS

Les styles personnalisés sont centralisés dans :

```text
src/main/resources/static/css/style.css
```

Cette organisation garantit une cohérence graphique entre les différentes pages.

---

## 11. Sécurité

La sécurité de l'application repose sur Spring Security, BCrypt et JWT.

### Fonctionnement de l'authentification

```mermaid
sequenceDiagram
    participant U as Utilisateur
    participant F as Frontend
    participant A as AuthController
    participant S as Spring Security
    participant B as PostgreSQL

    U->>F: Identifiant et mot de passe
    F->>A: POST /api/auth/login
    A->>S: Authentification
    S->>B: Recherche utilisateur
    B-->>S: Utilisateur et mot de passe haché
    S->>S: Vérification BCrypt
    S-->>A: Authentification réussie
    A-->>F: Token JWT
    F->>F: Stockage du token
    F->>S: Requête avec Bearer JWT
    S->>S: Vérification du token
    S-->>F: Accès aux données autorisées
```

### Composants de sécurité

| Composant | Responsabilité |
|---|---|
| SecurityConfiguration | Configuration des règles de sécurité |
| AuthenticationManager | Vérification des identifiants |
| JwtTokenService | Génération et validation des JWT |
| JwtAuthenticationFilter | Interception et authentification des requêtes |
| UserPrincipal | Représentation de l'utilisateur authentifié |
| PasswordHasher | Contrat de hachage des mots de passe |
| BCryptPasswordHasher | Implémentation du hachage BCrypt |

### Mesures de sécurité

- Hachage des mots de passe avec BCrypt.
- Vérification de la signature des JWT.
- Vérification de la date d'expiration.
- Authentification sans session serveur.
- Protection des endpoints REST.
- Identification du client depuis le JWT.
- Isolation des comptes bancaires par utilisateur.
- Externalisation des informations sensibles.
- Gestion des accès non autorisés.
- Redirection en cas de token absent, invalide ou expiré.

### Isolation des données bancaires

Le clientId est récupéré depuis le JWT authentifié.

Il n'est pas fourni librement par l'utilisateur lors de la consultation ou de la création d'un compte bancaire.

Un utilisateur ne peut donc pas accéder aux comptes bancaires d'un autre utilisateur via les endpoints prévus.

### Sécurité des cours de bourse

L'endpoint GET /api/stocks nécessite une authentification valide.

Les données boursières sont communes à tous les utilisateurs authentifiés.

Les structures HTML des pages restent accessibles sans authentification côté serveur. Cependant, les données sont protégées par Spring Security et leur affichage est contrôlé côté navigateur avec Alpine.js.

### Gestion de la déconnexion

Lors de la déconnexion :

- Le token JWT est supprimé du localStorage.
- L'utilisateur est redirigé vers la page de connexion.
- Les nouvelles requêtes protégées nécessitent une nouvelle authentification.

### Limites du contexte pédagogique

Le token JWT est stocké dans le localStorage dans le cadre de ce projet pédagogique.

Une application bancaire destinée à la production nécessiterait des mesures complémentaires, notamment concernant :

- Le stockage sécurisé des tokens.
- La protection contre les attaques XSS.
- La révocation des tokens.
- La protection serveur des pages.
- L'authentification multifacteur.
- La journalisation des événements de sécurité.

---

## 12. Tests et validation

### Exécuter les tests automatisés

```bash
./gradlew test
```

### Compiler et construire le projet

```bash
./gradlew build
```

Les variables d'environnement PostgreSQL et JWT doivent être disponibles pour les tests nécessitant le démarrage du contexte Spring.

### Tester l'API boursière sans authentification

```bash
curl -i http://localhost:8080/api/stocks
```

Résultat attendu :

```text
HTTP 401 Unauthorized
```

### Tester avec un token invalide

```bash
curl -i \
-H "Authorization: Bearer token-invalide" \
http://localhost:8080/api/stocks
```

Résultat attendu :

```text
HTTP 401 Unauthorized
```

### Tester avec un token valide

```bash
curl -i \
-H "Authorization: Bearer <token>" \
http://localhost:8080/api/stocks
```

Résultat attendu :

```text
HTTP 200 OK
```

L'API retourne les dix cours de bourse au format JSON.

### Tests fonctionnels réalisés

#### Authentification et sécurité

| Fonctionnalité | Résultat |
|---|---|
| Inscription d'un utilisateur | Validé |
| Connexion | Validé |
| Validation des formulaires | Validé |
| Refus des identifiants déjà utilisés | Validé |
| Protection de l'API sans JWT | Validé |
| Protection de l'API avec JWT invalide | Validé |
| Gestion de l'expiration du JWT | Validé |
| Redirection vers la connexion | Validé |
| Déconnexion | Validé |

#### Gestion bancaire

| Fonctionnalité | Résultat |
|---|---|
| Consultation du profil | Validé |
| Création d'un compte bancaire | Validé |
| Consultation des comptes | Validé |
| Affichage des indicateurs bancaires | Validé |
| Actualisation des comptes | Validé |
| Isolation des comptes par utilisateur | Validé |

#### Cours de bourse

| Fonctionnalité | Résultat |
|---|---|
| Création de la table stocks | Validé |
| Initialisation des données | Validé |
| Consultation des dix actions | Validé |
| Affichage des cours en euros | Validé |
| Affichage des variations | Validé |
| Indicateurs boursiers | Validé |
| Recherche des actions | Validé |
| Actualisation des cours | Validé |
| Accès avec un JWT valide | Validé |
| Refus d'accès sans JWT | Validé |
| Données communes aux utilisateurs authentifiés | Validé |

#### Navigation et non-régression

| Fonctionnalité | Résultat |
|---|---|
| Navigation entre les pages | Validé |
| Fragments Thymeleaf réutilisables | Validé |
| Maintien des fonctionnalités bancaires | Validé |
| Tests Gradle | BUILD SUCCESSFUL |
| Build complet | BUILD SUCCESSFUL |

Les résultats correspondent aux vérifications effectuées dans l'environnement de développement local.

---

## 13. Bonnes pratiques de développement

### Architecture hexagonale

Séparation de la logique métier et des dépendances techniques.

Le domaine définit les contrats nécessaires à son fonctionnement sans dépendre directement des implémentations techniques.

### Domain-Driven Design — DDD

L'organisation du projet s'appuie sur plusieurs principes du DDD :

- Modélisation du domaine métier.
- Utilisation d'un vocabulaire métier explicite.
- Centralisation des règles métier.
- Identification des cas d'utilisation.
- Indépendance de la logique métier.

### Principes SOLID

| Principe | Application dans le projet |
|---|---|
| S — Single Responsibility | Séparation des responsabilités entre modèles, use cases, contrôleurs et repositories |
| O — Open/Closed | Extension de l'application avec le use case ListStocks |
| L — Liskov Substitution | Possibilité de substituer des implémentations respectant les contrats des ports |
| I — Interface Segregation | Définition de ports spécialisés |
| D — Dependency Inversion | Dépendance du domaine envers des abstractions |

### Principe DRY

Don't Repeat Yourself.

Ce principe est appliqué notamment à travers :

- La mutualisation des fragments Thymeleaf.
- La centralisation du service d'authentification.
- La réutilisation des méthodes de gestion des erreurs.
- La centralisation des styles CSS.
- La réutilisation des composants techniques existants.

### Injection de dépendances

L'injection de dépendances par constructeur permet :

- De rendre les dépendances explicites.
- De limiter le couplage.
- De faciliter les tests.
- De favoriser la maintenabilité.

Les use cases sont déclarés dans UseCaseConfiguration et assemblés par le conteneur Spring.

### Qualité du code

- Nommage explicite des classes et des méthodes.
- Utilisation de records pour les modèles et DTO adaptés.
- Séparation des responsabilités.
- Validation des données entrantes.
- Gestion centralisée des exceptions.
- Externalisation des secrets.
- Versionnement des migrations de base de données.
- Documentation des API avec OpenAPI.
- Tests automatisés et fonctionnels.
- Gestion de versions avec Git.

---

## 14. Contexte pédagogique

Ce projet a été réalisé dans le cadre du Mastère Expert en développement informatique à Ynov Campus Bordeaux.

AppliBanque est un projet fil rouge développé progressivement au cours de six travaux pratiques (TP1 à TP6), complétés par un TP supplémentaire consacré à l'intégration d'un nouveau cas d'utilisation métier.

### TP1 à TP6 — Construction progressive de l'application bancaire

Les six travaux pratiques ont permis de mettre en œuvre les compétences suivantes :

- Modélisation du domaine métier bancaire.
- Mise en place d'une architecture hexagonale (Ports and Adapters).
- Application des principes DDD, SOLID et DRY.
- Développement des modèles métier, ports et cas d'utilisation.
- Mise en place de Spring Boot et de l'injection de dépendances.
- Développement et documentation des API REST.
- Gestion des clients et des comptes bancaires.
- Validation des données et gestion centralisée des exceptions.
- Persistance des données avec PostgreSQL et Spring Data JPA.
- Gestion des migrations avec Liquibase.
- Développement d'une interface Web avec Thymeleaf et Alpine.js.
- Sécurisation de l'application avec Spring Security, BCrypt et JWT.
- Réalisation de tests automatisés et fonctionnels.
- Gestion du versionnement avec Git et GitHub.

### TP supplémentaire — Intégration d'un nouveau use case

L'objectif de ce TP est de faire évoluer l'application bancaire existante en ajoutant un nouveau cas d'utilisation : la consultation des cours de bourse (ListStocks).

Cette évolution permet de mettre en pratique l'extensibilité de l'architecture hexagonale sans remettre en cause les fonctionnalités existantes.

Les développements réalisés comprennent :

- Création du modèle métier Stock.
- Définition du port StockRepository.
- Implémentation du use case ListStocks.
- Création d'une table PostgreSQL indépendante.
- Initialisation de dix cours de bourse fictifs avec Liquibase.
- Implémentation d'un adaptateur de persistance JPA.
- Injection des dépendances.
- Exposition d'une API REST sécurisée par JWT.
- Développement d'une page Thymeleaf avec Alpine.js.
- Intégration d'indicateurs boursiers et d'une recherche dynamique.
- Mutualisation des éléments communs avec les fragments Thymeleaf.
- Vérification de la non-régression des fonctionnalités existantes.

### Objectifs pédagogiques

Ce projet fil rouge permet de mettre en pratique l'ensemble du cycle de développement d'une application full-stack Java :

- Analyse et modélisation métier.
- Conception architecturale.
- Développement backend et frontend.
- Persistance des données.
- Sécurisation des échanges.
- Tests et validation.
- Documentation technique.
- Gestion de versions.
- Évolution d'une application existante.

L'intégration du nouveau use case ListStocks illustre les avantages d'une architecture modulaire, faiblement couplée, maintenable et extensible.

---

## 15. Perspectives d'évolution

Dans le cadre d'une évolution future du projet, plusieurs fonctionnalités pourraient être envisagées :

- Gestion des opérations bancaires.
- Dépôts et retraits.
- Virements entre comptes.
- Historique des transactions.
- Gestion des rôles et des autorisations.
- Gestion d'un portefeuille d'actions.
- Historique des cours de bourse.
- Graphiques d'évolution des actions.
- Renforcement de la sécurité.
- Augmentation de la couverture des tests.
- Mise en place d'une pipeline CI/CD.

Ces fonctionnalités constituent des perspectives d'évolution et ne font pas partie du périmètre actuellement implémenté.

---

## 16. Conclusion

AppliBanque est une application bancaire pédagogique qui met en pratique les principales technologies de l'écosystème Java et Spring Boot.

La réalisation progressive des TP1 à TP6 a permis de construire une application full-stack intégrant la modélisation métier, l'architecture hexagonale, la persistance des données, les API REST, la sécurité et une interface utilisateur dynamique.

L'intégration du use case supplémentaire ListStocks démontre la capacité à faire évoluer une application existante tout en respectant son architecture, ses principes de conception et ses fonctionnalités.

Ce projet illustre l'importance de la qualité du code, de la séparation des responsabilités, de la sécurité, de la maintenabilité et de l'évolutivité dans la conception d'une application logicielle.

---

## Auteur

**Aziza Aït Lahcen**

Mastère Expert en développement informatique — Ynov Campus Bordeaux

Année universitaire 2026–2027

GitHub : [Aziza33](https://github.com/Aziza33)

Dépôt du projet : [AppliBanque](https://github.com/Aziza33/AppliBanque)
