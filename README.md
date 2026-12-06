# AppliBanque

Application de gestion bancaire développée avec Spring Boot dans le cadre du Master Informatique à Ynov Campus.

Le projet permet aux utilisateurs de gérer leurs comptes bancaires depuis un espace personnel sécurisé et de consulter des cours de bourse fictifs.

## Aperçu de l'application

### Consultation des cours de bourse

Consultation des actions depuis une API REST sécurisée,
avec recherche, indicateurs et variations boursières.

![Cours de bourse](docs/screenshots/stocks.png)

### Espace bancaire personnel

Consultation du profil, gestion des comptes bancaires
et affichage du solde total.

![Espace bancaire](docs/screenshots/accounts.png)

### Connexion sécurisée

Authentification avec Spring Security et JWT.

![Connexion](docs/screenshots/login.png)

### Inscription

Création d'un utilisateur et de son profil client associé.

![Inscription](docs/screenshots/register.png)

### Documentation des API REST

Documentation interactive avec Swagger et OpenAPI.

![Swagger](docs/screenshots/swagger.png)

---

## 1. Fonctionnalités

### Authentification et sécurité

- Inscription d'un utilisateur avec création du client associé.
- Connexion sécurisée par identifiant et mot de passe.
- Hachage des mots de passe avec BCrypt.
- Authentification par token JWT.
- Protection des API REST avec Spring Security.
- Isolation des données bancaires par utilisateur.
- Gestion de l'expiration du token et déconnexion.

### Gestion bancaire

- Consultation du profil du client connecté.
- Création de comptes bancaires.
- Consultation des comptes personnels.
- Affichage du nombre de comptes et du solde total.
- Gestion des différents types de comptes bancaires.
- Validation des données et gestion des erreurs.

### Consultation des cours de bourse

- Consultation de dix actions d'entreprises françaises.
- Stockage des données dans PostgreSQL.
- Initialisation des données avec Liquibase.
- Chargement dynamique depuis une API REST sécurisée.
- Affichage des cours en euros et des variations en pourcentage.
- Indicateurs des actions en hausse et en baisse.
- Recherche par nom ou symbole boursier.
- Actualisation des données sans rechargement complet de la page.

Les cours de bourse sont des données fictives destinées à la démonstration. Aucune API boursière externe n'est utilisée.

## 2. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java 25 | Langage backend |
| Spring Boot | Framework applicatif |
| Spring Web | API REST et Spring MVC |
| Spring Security | Authentification et autorisation |
| JWT | Authentification sans session serveur |
| BCrypt | Hachage des mots de passe |
| Spring Data JPA | Persistance des données |
| PostgreSQL | Base de données relationnelle |
| Liquibase | Gestion des migrations |
| Thymeleaf | Moteur de templates HTML |
| Alpine.js | Interactions dynamiques |
| Bootstrap 5 | Interface responsive |
| Swagger / OpenAPI | Documentation et tests des API |
| Gradle | Gestion des dépendances et compilation |
| JUnit | Tests automatisés |
| Git / GitHub | Gestion de versions |

## 3. Architecture du projet

L'application repose sur une architecture hexagonale (Ports and Adapters), permettant de séparer la logique métier des dépendances techniques.

```text
src/
├── main/
│   ├── java/com/AppliBanque/Appli/
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   ├── port/
│   │   │   ├── usecase/
│   │   │   └── exception/
│   │   └── infrastructure/
│   │       ├── application/
│   │       │   └── config/
│   │       ├── driving/
│   │       │   ├── rest/
│   │       │   │   ├── dto/
│   │       │   │   └── exception/
│   │       │   ├── security/
│   │       │   └── web/
│   │       └── driven/
│   │           ├── jpa/
│   │           └── security/
│   └── resources/
│       ├── db/changelog/
│       ├── static/
│       │   ├── css/
│       │   └── js/
│       ├── templates/
│       │   ├── fragments/
│       │   ├── accounts.html
│       │   ├── stocks.html
│       │   ├── login.html
│       │   ├── register.html
│       │   └── index.html
│       └── application.yaml
└── test/
```

### Domain — Cœur métier

Contient les modèles métier, les interfaces des repositories, les cas d'utilisation et les exceptions métier.

Cette couche est indépendante des frameworks techniques.

### Driving — Adaptateurs entrants

Contient les contrôleurs REST, les DTO, les contrôleurs Web et les composants de sécurité chargés de traiter les requêtes entrantes.

### Driven — Adaptateurs sortants

Contient les implémentations des repositories, les entités JPA et le service de hachage des mots de passe.

### Application — Configuration

Assure l'injection des dépendances, la configuration de Spring Security et la documentation OpenAPI.

### Flux de consultation des cours de bourse

```text
Interface Thymeleaf / Alpine.js
              |
              v
       StockController
              |
              v
          ListStocks
              |
              v
       StockRepository
          (interface)
              |
              v
      JpaStockRepository
              |
              v
   JpaStockSpringRepository
              |
              v
          PostgreSQL
```

## 4. Base de données

La base de données PostgreSQL contient quatre tables métier principales.

| Table | Description |
|---|---|
| clients | Informations des clients |
| accounts | Comptes bancaires associés aux clients |
| users | Utilisateurs et mots de passe hachés |
| stocks | Cours de bourse fictifs |

La table `stocks` est indépendante des utilisateurs et des comptes bancaires. Tous les utilisateurs authentifiés consultent les mêmes données boursières.

Liquibase assure la création et l'évolution du schéma ainsi que l'initialisation des données boursières.

## 5. Installation et démarrage

### Prérequis

- JDK 25
- PostgreSQL
- Git
- IntelliJ IDEA ou un autre environnement Java

Le projet utilise Gradle Wrapper : aucune installation globale de Gradle n'est nécessaire.

### Cloner le projet

```bash
git clone -b master https://github.com/Aziza33/AppliBanque.git
cd AppliBanque
```

### Créer la base de données

Dans PostgreSQL :

```sql
CREATE DATABASE applibanque;
```

### Configurer les variables d'environnement

La configuration utilise les variables suivantes :

| Variable | Description |
|---|---|
| POSTGRES_PASSWORD | Mot de passe PostgreSQL |
| JWT_SECRET | Clé secrète JWT encodée en Base64 |

Dans Git Bash :

```bash
read -rsp "Mot de passe PostgreSQL : " POSTGRES_PASSWORD
echo
export POSTGRES_PASSWORD
```

Générer une clé JWT de 256 bits avec OpenSSL :

```bash
export JWT_SECRET="$(openssl rand -base64 32)"
```

Conserver une clé stable pour les différents démarrages de l'application.

Ces variables peuvent également être configurées dans IntelliJ IDEA, dans Run > Edit Configurations > Environment variables.

La configuration PostgreSQL utilise par défaut :

- Hôte : localhost
- Port : 5432
- Base de données : applibanque
- Utilisateur : postgres

Aucun mot de passe ni aucune clé secrète ne doivent être enregistrés dans le dépôt Git.

### Démarrer l'application

```bash
./gradlew bootRun
```

Liquibase applique automatiquement les migrations nécessaires au démarrage.

L'application est accessible à l'adresse :

http://localhost:8080

## 6. API REST

### Authentification

| Méthode | Endpoint | Description |
|---|---|---|
| POST | /api/auth/register | Inscription |
| POST | /api/auth/login | Connexion |

### Gestion bancaire

| Méthode | Endpoint | Description |
|---|---|---|
| GET | /api/clients/me | Profil du client connecté |
| GET | /api/accounts | Liste des comptes personnels |
| POST | /api/accounts | Création d'un compte |
| GET | /api/account-types | Liste des types de comptes |

### Cours de bourse

| Méthode | Endpoint | Description |
|---|---|---|
| GET | /api/stocks | Liste des cours de bourse |

Les endpoints métier nécessitent un token JWT valide transmis dans le header HTTP :

```http
Authorization: Bearer <token>
```

### Documentation Swagger

http://localhost:8080/swagger-ui/index.html

Swagger permet de consulter la documentation et de tester les endpoints REST.

Pour tester les endpoints protégés, effectuer une inscription ou une connexion, récupérer le token JWT retourné puis utiliser le bouton Authorize.

## 7. Interface utilisateur

| Page | URL |
|---|---|
| Connexion | /login |
| Inscription | /register |
| Espace bancaire | /accounts |
| Cours de bourse | /stocks |

L'interface repose sur Thymeleaf, Bootstrap et Alpine.js.

La navbar et le footer sont mutualisés grâce aux fragments Thymeleaf. Le service JavaScript d'authentification est partagé entre les différentes pages.

Cette organisation favorise la réutilisabilité, la cohérence graphique et le respect du principe DRY.

## 8. Sécurité

La sécurité repose sur Spring Security et JWT.

- Vérification de la signature et de l'expiration des tokens.
- Hachage des mots de passe avec BCrypt.
- Authentification obligatoire pour les API métier.
- Identification du client à partir du JWT.
- Isolation des comptes bancaires.
- Gestion des erreurs HTTP 401 et 403.
- Redirection vers la connexion en cas de token absent, invalide ou expiré.

Les structures HTML des pages sont accessibles sans authentification, mais leurs données sont protégées côté serveur. Le contrôle de navigation est assuré par JavaScript.

Dans le cadre pédagogique du projet, le token JWT est conservé dans le localStorage. Une application bancaire de production nécessiterait des mesures de sécurité supplémentaires.

## 9. Tests et validation

### Exécuter les tests automatisés

```bash
./gradlew test
```

### Compiler et construire le projet

```bash
./gradlew build
```

### Vérifier la protection de l'API boursière

Sans token :

```bash
curl -i http://localhost:8080/api/stocks
```

Avec un token invalide :

```bash
curl -i -H "Authorization: Bearer token-invalide" \
http://localhost:8080/api/stocks
```

Résultat attendu : HTTP 401 Unauthorized.

### Tests fonctionnels réalisés

- Inscription et connexion.
- Validation des formulaires.
- Création et consultation des comptes.
- Isolation des comptes entre utilisateurs.
- Consultation des dix cours de bourse.
- Recherche et actualisation des cours.
- Protection des API sans JWT ou avec un JWT invalide.
- Redirection en cas d'expiration du token.
- Navigation entre les pages.
- Déconnexion.
- Vérification de la non-régression des fonctionnalités bancaires.

Les tests Gradle et le build complet ont été exécutés avec succès.

## 10. Bonnes pratiques de développement

- Architecture hexagonale.
- Principes SOLID.
- Principe DRY (Don't Repeat Yourself).
- Injection de dépendances par constructeur.
- Séparation des responsabilités.
- Utilisation de DTO.
- Validation des données.
- Gestion centralisée des exceptions.
- Externalisation des secrets.
- Versionnement des migrations de base de données.
- Documentation des API REST.

## 11. Contexte pédagogique

Ce projet a été réalisé dans le cadre du Master Informatique à Ynov Campus Bordeaux.

AppliBanque est un projet fil rouge développé progressivement au cours de six travaux pratiques (TP1 à TP6), puis enrichi d'une nouvelle fonctionnalité dans le cadre de l'évaluation finale.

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

### Évaluation finale — Consultation des cours de bourse

L'évaluation finale consiste à faire évoluer l'application bancaire existante en intégrant une fonctionnalité de consultation des cours de bourse.

Cette évolution comprend :

- La création d'un nouveau modèle métier Stock.
- La définition d'un port de persistance et d'un cas d'utilisation.
- La création d'une table PostgreSQL indépendante.
- L'initialisation de dix cours de bourse fictifs avec Liquibase.
- L'implémentation d'un adaptateur de persistance JPA.
- L'exposition d'une API REST sécurisée par JWT.
- Le développement d'une interface Thymeleaf et Alpine.js.
- L'intégration d'indicateurs boursiers et d'une recherche dynamique.
- La mutualisation des éléments communs de l'interface avec les fragments Thymeleaf.
- La vérification de la non-régression des fonctionnalités existantes.

### Objectifs pédagogiques

## 13. Contexte pédagogique

Ce projet a été réalisé dans le cadre du Master Informatique à Ynov Campus Bordeaux.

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

## Auteur

Aziza Aït Lahcen

Master Informatique — Ynov Campus Bordeaux

2026–2027