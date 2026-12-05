# Gestion de Bibliothèque — Architecture Micro-services (Spring Boot / Spring Cloud)

Application de gestion d'une bibliothèque : **livres**, **adhérents** et **emprunts**.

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
          /auth/**  │      │      │      │ /api/loans/**
      ┌─────────────▼┐ ┌───▼──────────┐ ┌▼─────────────┐ ┌▼─────────────┐
      │ auth-service │ │ book-service │ │member-service│ │ loan-service │
      │    :8081     │ │    :8082     │ │    :8083     │ │    :8084     │
      │  AppUser     │ │    Book      │ │   Member     │ │    Loan      │
      └──────────────┘ └──────▲───────┘ └──────▲───────┘ └──┬───────────┘
                              │   OpenFeign (synchrone)     │
                              └────────────────┴────────────┘
```

| Module              | Port | Rôle                                                         | Entité   | Flyway |
|---------------------|------|--------------------------------------------------------------|----------|--------|
| `discovery-service` | 8761 | Annuaire Eureka                                              | —        | —      |
| `gateway-service`   | 8888 | Point d'entrée unique, vérifie le JWT, route vers les services | —      | —      |
| `auth-service`      | 8081 | Inscription / connexion, émission des JWT                    | `AppUser`| ✅ V1-V2 |
| `book-service`      | 8082 | Catalogue des livres + gestion du stock d'exemplaires         | `Book`   | ✅ V1-V3 |
| `member-service`    | 8083 | Adhérents et type d'abonnement                                | `Member` | ✅ V1-V2 |
| `loan-service`      | 8084 | Emprunts / retours (appelle book & member)                    | `Loan`   | ✅ V1-V2 |

## Correspondance avec le cahier des charges

| Exigence | Réalisation |
|---|---|
| ≥ 3 micro-services fonctionnels, ≥ 1 entité chacun | `book-service` (Book), `member-service` (Member), `loan-service` (Loan) + `auth-service` (AppUser) |
| Migration BD par **Flyway** | `src/main/resources/db/migration/V*__*.sql` dans chaque service ; `ddl-auto: validate` → Hibernate ne crée **rien**, le schéma vient uniquement de Flyway. `book-service/V3` montre une évolution de schéma (ajout de colonne). |
| Communication **synchrone** entre 2 MS | `loan-service` → `member-service` (GET adhérent) et → `book-service` (PUT `/borrow`, `/return`) via **OpenFeign** + Eureka (`loan-service/.../client/`). Le JWT est propagé par un `RequestInterceptor`, et les erreurs distantes (404/409) sont traduites par un `ErrorDecoder` (`FeignConfig`). |
| Pattern **DTO** Présentation ↔ Métier | Dans `book-service`, `member-service` et `loan-service` : `dto/*RequestDTO`, `dto/*ResponseDTO`, `mapper/*Mapper`. Les contrôleurs ne voient jamais les entités JPA. |
| Sécurité **JWT** | `auth-service` signe des JWT HS256 (claim `roles`). La **gateway** rejette toute requête sans JWT valide (sauf `/auth/login`, `/auth/register`), et **chaque service** est lui-même *resource server* (défense en profondeur) avec `@PreAuthorize` par rôle. |

## Règles métier (loan-service)

À la création d'un emprunt :
1. l'adhérent doit exister (404 sinon) et être **actif** ;
2. il ne doit pas dépasser sa limite d'emprunts (`STANDARD`=3, `STUDENT`=5, `PREMIUM`=10) ;
3. il ne peut pas emprunter deux fois le même livre en même temps ;
4. `book-service` décrémente le stock, ou répond **409** s'il n'y a plus d'exemplaire ;
5. si l'enregistrement local échoue, une **compensation** rend l'exemplaire.

## Sécurité / rôles

| Utilisateur (seed Flyway) | Mot de passe | Rôle  |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `user`  | `user123`  | USER  |

- **ADMIN** : CRUD livres et adhérents, liste de tous les emprunts.
- **USER** (et ADMIN) : consultation, emprunt, retour.
- `/auth/register` crée un compte `USER`.

La clé secrète (Base64, ≥ 256 bits) est partagée via la variable `JWT_SECRET` (valeur par défaut fournie pour le développement).

## Lancement

Prérequis : Java 17+, Maven 3.9+.

```bash
mvn clean package
```

Puis, dans cet ordre (un terminal par service) :

```bash
java -jar discovery-service/target/discovery-service-1.0.0.jar
java -jar auth-service/target/auth-service-1.0.0.jar
java -jar book-service/target/book-service-1.0.0.jar
java -jar member-service/target/member-service-1.0.0.jar
java -jar loan-service/target/loan-service-1.0.0.jar
java -jar gateway-service/target/gateway-service-1.0.0.jar
```

Par défaut chaque service utilise une base **H2 en mémoire** (mode MySQL) : console sur
`http://localhost:808X/h2-console` (JDBC URL `jdbc:h2:mem:book_db`, etc.). La table
`flyway_schema_history` montre les migrations appliquées.

### Avec MySQL (profil `mysql`)

```bash
mvn clean package -DskipTests
docker compose up --build
```

ou en local : `java -jar book-service/target/book-service-1.0.0.jar --spring.profiles.active=mysql`
(variables `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASSWORD`).

## Scénario de test (via la gateway :8888)

Voir aussi [`requests.http`](requests.http) (IntelliJ / VS Code REST Client).

```bash
# 1. Sans token -> 401
curl -i http://localhost:8888/api/books

# 2. Connexion
TOKEN=$(curl -s -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' \
  http://localhost:8888/auth/login | jq -r .accessToken)

# 3. Catalogue
curl -H "Authorization: Bearer $TOKEN" http://localhost:8888/api/books

# 4. Emprunt (communication synchrone loan -> member + book)
curl -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"bookId":4,"memberId":1,"durationDays":14}' http://localhost:8888/api/loans

# 5. Le stock du livre 4 est passé à 0 ; un 2e emprunt donne 409
curl -H "Authorization: Bearer $TOKEN" http://localhost:8888/api/books/4

# 6. Retour
curl -X PUT -H "Authorization: Bearer $TOKEN" http://localhost:8888/api/loans/1/return
```

## Endpoints

| Méthode | URL | Rôle |
|---|---|---|
| POST | `/auth/register`, `/auth/login` | public |
| GET | `/auth/me` | authentifié |
| GET | `/api/books?keyword=&category=` , `/api/books/{id}` | authentifié |
| POST / PUT / DELETE | `/api/books`, `/api/books/{id}` | ADMIN |
| PUT | `/api/books/{id}/borrow`, `/api/books/{id}/return` | authentifié (appelé par loan-service) |
| GET | `/api/members`, `/api/members/{id}` | authentifié |
| POST / PUT / DELETE / PATCH | `/api/members…`, `/{id}/activate`, `/{id}/deactivate` | ADMIN |
| GET | `/api/loans` | ADMIN |
| GET | `/api/loans/{id}`, `/api/loans/member/{memberId}` | authentifié |
| POST | `/api/loans` | authentifié |
| PUT | `/api/loans/{id}/return` | authentifié |
