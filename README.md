# Agence de Location de Voitures — Architecture Micro-services (Spring Boot / Spring Cloud)

Application de gestion d'une agence de location de voitures : **parc automobile**, **clients**
(avec permis de conduire) et **contrats de location** (départ, retour, kilométrage, facturation).

## Architecture

```
                         ┌───────────────────────┐
                         │  discovery-service    │  Eureka  :8761
                         └───────────▲───────────┘
                                     │ enregistrement / découverte
 Client ──JWT──► ┌───────────────────┴───┐
                 │   gateway-service     │ :8888  (validation JWT + routage lb://)
                 └──┬──────┬──────┬──────┬┘
                    │      │      │      │
          /auth/**  │      │      │      │ /api/rentals/**
      ┌─────────────▼┐ ┌───▼──────────┐ ┌▼───────────────┐ ┌▼──────────────┐
      │ auth-service │ │ car-service  │ │customer-service│ │rental-service │
      │    :8081     │ │    :8082     │ │     :8083      │ │    :8084      │
      │  AppUser     │ │     Car      │ │   Customer     │ │    Rental     │
      └──────────────┘ └──────▲───────┘ └───────▲────────┘ └──┬────────────┘
                              │    OpenFeign (synchrone)      │
                              └─────────────────┴─────────────┘
```

| Module              | Port | Rôle                                                              | Entité    | Flyway   |
|---------------------|------|-------------------------------------------------------------------|-----------|----------|
| `discovery-service` | 8761 | Annuaire Eureka                                                   | —         | —        |
| `gateway-service`   | 8888 | Point d'entrée unique, vérifie le JWT, route vers les services    | —         | —        |
| `auth-service`      | 8081 | Inscription / connexion, émission des JWT                         | `AppUser` | ✅ V1-V2 |
| `car-service`       | 8082 | Parc automobile : véhicules, statut (disponible / loué / entretien), kilométrage | `Car` | ✅ V1-V3 |
| `customer-service`  | 8083 | Clients, permis de conduire, liste noire, éligibilité             | `Customer`| ✅ V1-V2 |
| `rental-service`    | 8084 | Contrats de location : départ, retour, facturation                | `Rental`  | ✅ V1-V2 |

## Correspondance avec le cahier des charges

| Exigence | Réalisation |
|---|---|
| ≥ 3 micro-services fonctionnels, ≥ 1 entité chacun | `car-service` (Car), `customer-service` (Customer), `rental-service` (Rental) + `auth-service` (AppUser) |
| Migration BD par **Flyway** | `src/main/resources/db/migration/V*__*.sql` dans chaque service ; `ddl-auto: validate` → Hibernate ne crée **rien**, le schéma vient uniquement de Flyway. `car-service/V3__add_car_category.sql` illustre une évolution de schéma (ajout de colonne + reprise de données). |
| Communication **synchrone** entre 2 MS | `rental-service` → `customer-service` (GET client, vérification d'éligibilité) et → `car-service` (PUT `/reserve`, `/release`) via **OpenFeign** + Eureka (`rental-service/.../client/`). Le JWT est propagé par un `RequestInterceptor`, et les erreurs distantes (404/409) sont traduites par un `ErrorDecoder` (`FeignConfig`). |
| Pattern **DTO** Présentation ↔ Métier | Dans `car-service`, `customer-service` et `rental-service` : `dto/*RequestDTO`, `dto/*ResponseDTO`, `mapper/*Mapper`. Les contrôleurs ne voient jamais les entités JPA ; les DTO de sortie exposent des champs calculés par le métier (`label`, `age`, `licenseYears`, `eligibleToRent`, `distanceKm`, `late`…). |
| Sécurité **JWT** | `auth-service` signe des JWT HS256 (claim `roles`). La **gateway** rejette toute requête sans JWT valide (sauf `/auth/login`, `/auth/register`), et **chaque service** est lui-même *resource server* (défense en profondeur) avec `@PreAuthorize` par rôle. |

## Règles métier

**Éligibilité d'un client** (`customer-service`, `RentalEligibilityPolicy`) :
- au moins **21 ans** ;
- permis obtenu depuis au moins **2 ans** ;
- pas sur **liste noire**.

**Nouvelle location** (`rental-service`) :
1. le client doit exister (404) et être éligible (409 sinon) ;
2. un client ne peut avoir **qu'une seule location en cours** ;
3. `car-service` passe le véhicule de `AVAILABLE` à `RENTED`, ou répond **409** s'il est déjà loué ou **en entretien** ;
4. le contrat enregistre le prix journalier et le kilométrage de départ (instantané) ;
5. si l'enregistrement local échoue, une **compensation** libère le véhicule.

**Retour du véhicule** :
- le kilométrage relevé ne peut pas être inférieur à celui du départ ;
- `car-service` met à jour le kilométrage et remet le véhicule `AVAILABLE` ;
- prix final = jours prévus × prix journalier + **jours de retard × prix journalier × 1,20** (pénalité de 20 %).

## Sécurité / rôles

| Utilisateur (seed Flyway) | Mot de passe | Rôle  |
|---|---|---|
| `admin` | `admin123` | ADMIN (agent de l'agence) |
| `user`  | `user123`  | USER  |

- **ADMIN** : gestion du parc (ajout, modification, entretien), gestion des clients (liste noire), historique de toutes les locations.
- **USER** (et ADMIN) : consultation, création d'une location, retour.
- `/auth/register` crée un compte `USER`.

La clé secrète (Base64, ≥ 256 bits) est partagée via la variable `JWT_SECRET` (valeur par défaut fournie pour le développement).

## Base de données

Chaque micro-service fonctionnel possède **sa propre base** (*database per service*) :
`auth_db`, `car_db`, `customer_db`, `rental_db`.

| Mode | SGBD | Activation |
|---|---|---|
| Par défaut (développement) | **H2 en mémoire**, mode compatibilité MySQL | rien à faire |
| Profil `mysql` | **MySQL 8** | `--spring.profiles.active=mysql` ou `docker compose up` |

Dans les deux cas, les tables sont créées et alimentées **uniquement par Flyway** (mêmes scripts SQL).
⚠️ En mode H2 les données sont perdues à chaque redémarrage (les scripts Flyway les recréent).

## Documentation Swagger / OpenAPI

| Interface | URL |
|---|---|
| **Swagger UI agrégée** (tous les services, via la gateway) | http://localhost:8888/swagger-ui.html |
| Swagger UI d'un service | http://localhost:8081/swagger-ui.html … http://localhost:8084/swagger-ui.html |
| Spécification JSON | http://localhost:8888/{auth,car,customer,rental}-service/v3/api-docs |

Utilisation :
1. ouvrir la Swagger UI de la gateway, choisir `auth-service` dans la liste en haut à droite ;
2. exécuter `POST /auth/login` (`admin` / `admin123`) et copier `accessToken` ;
3. cliquer sur **Authorize**, coller le token ;
4. choisir un autre service (`car-service`, `rental-service`…) et utiliser **Try it out** :
   les requêtes passent par la gateway (`http://localhost:8888`) avec le JWT.

## Lancement

Prérequis : Java 17+, Maven 3.9+.

```bash
mvn clean package
```

Puis, dans cet ordre (un terminal par service) :

```bash
java -jar discovery-service/target/discovery-service-1.0.0.jar
java -jar auth-service/target/auth-service-1.0.0.jar
java -jar car-service/target/car-service-1.0.0.jar
java -jar customer-service/target/customer-service-1.0.0.jar
java -jar rental-service/target/rental-service-1.0.0.jar
java -jar gateway-service/target/gateway-service-1.0.0.jar
```

Par défaut chaque service utilise une base **H2 en mémoire** (mode MySQL) : console sur
`http://localhost:808X/h2-console` (JDBC URL `jdbc:h2:mem:car_db`, `customer_db`, `rental_db`, `auth_db`).
La table `flyway_schema_history` montre les migrations appliquées.

### Avec VS Code

1. Installer les extensions recommandées (VS Code les propose à l'ouverture du dossier) :
   *Extension Pack for Java*, *Spring Boot Extension Pack*, *REST Client*.
2. Ouvrir le dossier racine, attendre la fin de l'import Maven (barre d'état « Java: Ready »).
3. Onglet **Run and Debug** (Ctrl+Shift+D) → configuration **All services** → ▶.
   Les 6 services démarrent ; ils apparaissent dans Eureka (http://localhost:8761) en ~30 s.

### Avec MySQL (profil `mysql`)

```bash
mvn clean package -DskipTests
docker compose up --build
```

ou en local : `java -jar car-service/target/car-service-1.0.0.jar --spring.profiles.active=mysql`
(variables `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASSWORD`).

## Scénario de démonstration (via la gateway :8888)

Voir aussi [`requests.http`](requests.http) (extension VS Code *REST Client* : cliquer sur « Send Request », en commençant par la connexion).

```bash
# 1. Sans token -> 401
curl -i http://localhost:8888/api/cars

# 2. Connexion
TOKEN=$(curl -s -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' \
  http://localhost:8888/auth/login | jq -r .accessToken)

# 3. Véhicules disponibles
curl -H "Authorization: Bearer $TOKEN" "http://localhost:8888/api/cars?status=AVAILABLE"

# 4. Location de la Polo (id 1) pour 3 jours par le client 1
#    (rental-service -> customer-service + car-service)
curl -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"carId":1,"customerId":1,"days":3}' http://localhost:8888/api/rentals

# 5. La Polo est maintenant RENTED ; la relouer -> 409
curl -H "Authorization: Bearer $TOKEN" http://localhost:8888/api/cars/1

# 6. Client 3 (permis récent) ou 4 (liste noire) -> 409
curl -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"carId":2,"customerId":3,"days":2}' http://localhost:8888/api/rentals

# 7. Retour avec relevé du compteur -> kilométrage mis à jour, prix final calculé
curl -X PUT -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"mileage":38920}' http://localhost:8888/api/rentals/1/return
```

## Endpoints

| Méthode | URL | Rôle |
|---|---|---|
| POST | `/auth/register`, `/auth/login` | public |
| GET | `/auth/me` | authentifié |
| GET | `/api/cars?brand=&category=&status=`, `/api/cars/{id}` | authentifié |
| POST / PUT / DELETE | `/api/cars`, `/api/cars/{id}` | ADMIN |
| PATCH | `/api/cars/{id}/maintenance`, `/api/cars/{id}/maintenance/end` | ADMIN |
| PUT | `/api/cars/{id}/reserve`, `/api/cars/{id}/release` | authentifié (appelé par rental-service) |
| GET | `/api/customers?lastName=`, `/api/customers/{id}` | authentifié |
| POST / PUT / DELETE | `/api/customers`, `/api/customers/{id}` | ADMIN |
| PATCH | `/api/customers/{id}/blacklist`, `/api/customers/{id}/whitelist` | ADMIN |
| GET | `/api/rentals`, `/api/rentals/car/{carId}` | ADMIN |
| GET | `/api/rentals/{id}`, `/api/rentals/customer/{customerId}` | authentifié |
| POST | `/api/rentals` | authentifié |
| PUT | `/api/rentals/{id}/return` | authentifié |

## Données de départ

| id | Véhicule | Catégorie | Prix/jour | Statut |
|---|---|---|---|---|
| 1 | Volkswagen Polo 2022 | CITADINE | 90 | AVAILABLE |
| 2 | Peugeot 208 2023 | CITADINE | 95 | AVAILABLE |
| 3 | Hyundai Tucson 2024 | SUV | 180 | AVAILABLE |
| 4 | Kia Picanto 2021 | CITADINE | 70 | MAINTENANCE |
| 5 | Tesla Model 3 2025 | LUXE | 260 | AVAILABLE |
| 6 | Renault Trafic 2022 | UTILITAIRE | 210 | AVAILABLE |

| id | Client | Éligible |
|---|---|---|
| 1 | Amine Ben Salah | ✅ |
| 2 | Sarra Trabelsi | ✅ |
| 3 | Youssef Gharbi | ❌ permis obtenu en 2026 |
| 4 | Karim Mansour | ❌ liste noire |
