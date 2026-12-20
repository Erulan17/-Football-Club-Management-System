# ⚽ Football Club Management System

A full-stack **Spring Boot 3** web application for managing football clubs: teams, players,
coaches, stadiums, matches, transfers and player registration requests.
It was built as the **final project of the Java OOP course** and demonstrates OOP principles,
a layered (clean) architecture, a relational database with JPA/Hibernate, a web UI for customers,
an admin panel, a REST API and automated tests.

> All clubs, players, results, budgets and transfers in the database are **demonstration data**
> created for this university project. They do not represent real, current information.

GitHub repository: `https://github.com/<your-username>/football-club-management` *(replace with your link, see "GitHub setup")*

---

## Table of contents
1. [Domain description](#domain-description)
2. [Main features](#main-features)
3. [Technologies](#technologies)
4. [OOP principles demonstrated](#oop-principles-demonstrated)
5. [Architecture](#architecture)
6. [Database structure](#database-structure)
7. [Project folder structure](#project-folder-structure)
8. [Installation, build and run](#installation-build-and-run)
9. [Database console](#database-console)
10. [Admin credentials](#admin-credentials)
11. [Customer and admin workflows](#customer-and-admin-workflows)
12. [Endpoint list](#endpoint-list)
13. [Testing](#testing)
14. [Screenshots](#screenshots)
15. [GitHub setup](#github-setup)
16. [Design decisions](#design-decisions)

---

## Domain description

A football association needs one system for all its clubs.

* A **team** has a name, country, budget, one **coach**, one home **stadium** and a squad of **players**.
* A **player** is a **Forward**, **Defender** or **Goalkeeper**. All players share a name, age, nationality,
  jersey number and market value; each position has its own statistics
  (forwards: goals/assists, defenders: tackles/interceptions, goalkeepers: saves/clean sheets)
  and its own way of calculating a **performance score**.
* **Matches** are played between a home team and an away team; a match has a status
  (Scheduled, Live, Finished, Postponed, Cancelled), a score and a **line-up** (players who took part).
* Players move between clubs through **transfers**: the buying club pays the fee from its budget,
  the selling club receives it, and the move is stored in the transfer history.
* Visitors can send a **registration request** to become a player; the administrator approves it
  (a new player is created) or rejects it.

## Main features

**Customer (public) site** — no login needed
* Home page: hero section, statistics, featured teams, most valuable players, upcoming matches,
  latest results, league table, top scorers.
* Teams list (search) with coach, stadium and squad size; team page with squad and matches; league table.
* Players list with **search by name**, **filter by position and team**, **sort by market value / age**, **pagination**.
* Player page: profile, biography, **position-specific statistics**, performance score, transfer history, appearances.
* Matches page: upcoming and completed matches; match page with the score and both line-ups.
* Registration form with full validation and a confirmation page.

**Admin panel** — `/admin`, ROLE_ADMIN only
* Dashboard: totals (players, teams, matches, pending requests, transfers, market value), recent activity,
  top performers (polymorphism), top scorers (`Scorer` interface), best defenders (`Defending` interface),
  squad structure (count and average age per position), upcoming matches.
* Players CRUD, quick team assignment / release, quick market-value update, statistics editing, search/filter/sort/pagination.
* Teams CRUD, assign coach, assign stadium, squad view, sign free agents.
* Coaches CRUD, assign to a team, remove from a team.
* Stadiums CRUD.
* Matches CRUD, quick score entry, status change, status filter, pagination, line-up management (N:M).
* Transfers: select player → current team → destination team → fee; budget validation; history.
* Registration requests: filter by status, approve (creates a player) or reject.

**Other**
* REST API (JSON) with correct HTTP status codes and uniform error bodies.
* Spring Security: form login for the admin, HTTP Basic for the API, BCrypt password hash, CSRF protection.
* Persistent H2 database file — data survives restarts.
* 50+ automated tests (JUnit 5, Mockito, Spring Boot Test, MockMvc, Data JPA).

## Technologies

| Layer | Technology |
|---|---|
| Language | Java 17 (runs on 17 or 21) |
| Framework | Spring Boot 3.3, Spring MVC, Spring Data JPA, Spring Security, Bean Validation |
| Persistence | Hibernate 6, H2 database (file mode), `schema.sql` / `data.sql`, JdbcTemplate (demo-data loader) |
| View | Thymeleaf, HTML5, CSS3, JavaScript, Bootstrap 5 + Bootstrap Icons (WebJars, work offline) |
| Build | Maven |
| Tests | JUnit 5, Mockito, AssertJ, Spring Boot Test, MockMvc, Spring Security Test |

## OOP principles demonstrated

| Principle | Where |
|---|---|
| **Encapsulation** | All entity fields are `private`; setters validate (`FootballPlayer.setAge` rejects ages outside 15–45). `Team.budget` has **no setter** — it changes only through `spend()` / `earn()`, which forbid a negative budget. `FootballPlayer.setTeam` is package-private so only `Team.addPlayer/removePlayer` can change it (both sides stay in sync). Collections are returned as unmodifiable lists. |
| **Inheritance** | `abstract class FootballPlayer` → `Forward`, `Defender`, `Goalkeeper` (each adds its own fields). `abstract class FootballClubException` → 5 concrete exceptions. |
| **Polymorphism** | `calculatePerformanceScore()`, `calculateAnnualSalary()`, `getKeyStatistics()`, `applyStatistics()` are implemented differently in each subclass. `StatisticsService.getTopPerformers()` sorts a `List<FootballPlayer>` with one call — every object runs its own formula. `PlayerRepository` returns the correct subclass objects from the database. |
| **Abstraction** | Abstract class `FootballPlayer` (cannot be instantiated). Interfaces `Scorer`, `Defending` (roles), `HasTeams` (validation), all Spring Data repository **interfaces** (implementation generated by Spring). |
| **Overriding** | `@Override` of the abstract methods, of `equals/hashCode/toString`, of interface methods. |
| **Overloading** | `calculatePerformanceScore()` vs `calculatePerformanceScore(int matchesPlayed)`; `updateMarketValue(BigDecimal)` vs `updateMarketValue(double percent)`; `PlayerService.search(...)` short and full versions; `EntityNotFoundException(String)` vs `(String, Object)`. |
| **Composition** | `Match` *owns* its `Score` (`@Embeddable`, no table of its own) and its line-up rows (`cascade = ALL, orphanRemoval = true`). |
| **Association / aggregation** | `Team` ↔ `FootballPlayer` (players exist without a team = free agents), `Team` → `Coach`, `Team` → `Stadium`, `Transfer` → `Player`/`Team`. |
| **equals / hashCode / toString** | Every entity: equality by database id, constant hash code (stable before and after saving), readable `toString`. |
| **Interfaces with default methods** | `Scorer.getGoalContributions()`. |
| **Factory** | `PlayerFactory.create(position, ...)` is the only place that chooses the subclass. |

## Architecture

```
 Browser (Thymeleaf pages)        REST client (JSON)
          │                               │
          ▼                               ▼
 ┌──────────────────────────────────────────────────────┐
 │ Controller layer  controller/, controller/admin/,     │  HTTP ⇄ Java, @Valid, choose view
 │                   controller/api/                     │  (no business logic)
 ├──────────────────────────────────────────────────────┤
 │ Service layer     service/  (@Service, @Transactional)│  business rules, validation,
 │                                                       │  transactions, custom exceptions
 ├──────────────────────────────────────────────────────┤
 │ Repository layer  repository/ (Spring Data JPA)       │  CRUD + queries (interfaces)
 ├──────────────────────────────────────────────────────┤
 │ Domain model      entity/  (JPA entities, OOP)        │  data + behaviour
 └──────────────────────────────────────────────────────┘
          │ Hibernate (JPA)
          ▼
       H2 database file  (./data/footballdb.mv.db)
```

* **IoC / DI** — Spring creates every `@Controller`, `@Service` and repository and injects dependencies through
  **constructors only** (`final` fields, no `@Autowired` on fields).
* **DTOs** (`dto/`) — form/request objects with Bean Validation annotations (`PlayerForm`, `TransferForm`, ...) and
  response records for the API (`PlayerResponse`, ...). Entities are never bound directly to HTML forms.
* **Mappers** (`mapper/`) — convert entities ⇄ DTOs.
* **Exceptions** (`exception/`) — custom business exceptions + two `@ControllerAdvice` classes:
  `GlobalExceptionHandler` (HTML error page) and `ApiExceptionHandler` (JSON `ApiError`, correct status codes).
* **Validation** (`validation/`) — custom class-level constraint `@DifferentTeams`.
* **Config** (`config/`) — `SecurityConfig`, `DemoDataLoader`, `GlobalModelAttributes`.

## Database structure

**Tables** (see `src/main/resources/schema.sql`):

| Table | Purpose | Key constraints |
|---|---|---|
| `stadiums` | stadiums | PK, `UNIQUE(name)`, `CHECK capacity > 0` |
| `coaches` | coaches | PK, `CHECK experience 0..60` |
| `teams` | teams | PK, `UNIQUE(name)`, `UNIQUE(coach_id)` FK, `UNIQUE(stadium_id)` FK, `CHECK budget >= 0` |
| `players` | common player columns + `position` discriminator | PK, FK `team_id`, `UNIQUE(team_id, jersey_number)`, `CHECK` age/jersey/value/position |
| `forwards` / `defenders` / `goalkeepers` | position-specific columns | PK = FK → `players.id` `ON DELETE CASCADE` |
| `matches` | matches + embedded score | PK, FK home/away team, FK stadium, `CHECK home <> away`, `CHECK status` |
| `match_players` | line-ups (N:M) | PK, FK match/player/team, `UNIQUE(match_id, player_id)` |
| `transfers` | transfer history | PK, FK player/from/to team, `CHECK fee >= 0` |
| `registration_requests` | registration requests | PK, FK created player, `CHECK status` |

**Entity relationships**

```
 Coach 1 ─── 1 Team 1 ─── 1 Stadium
                │ 1
   ┌────────────┼──────────────┬───────────────┐
   │ N          │ N (home)     │ N (away)      │
 FootballPlayer  Match ────────┘               │
 (Forward |      │ 1                            │
  Defender |     │ N                            │
  Goalkeeper)    MatchPlayer  N ─── 1 FootballPlayer   (Player N:M Match)
   │ 1
   │ N
 Transfer  (from_team N:1 Team, to_team N:1 Team)

 RegistrationRequest 0..1 ─── 0..1 FootballPlayer (player created on approval)
```

* **Team 1:1 Coach** — chosen relationship: a team has at most one head coach and a coach manages at most one
  team (enforced by the `UNIQUE(coach_id)` foreign key). Unassigned coaches are allowed.
* **Inheritance mapping** — `InheritanceType.JOINED`: normalized (no NULL columns for other positions),
  each subclass table has a foreign key to `players`.

**Initialization strategy (one strategy, no conflicts)**
1. `schema.sql` runs on every start; it uses `CREATE TABLE IF NOT EXISTS`, so data is never lost.
2. Hibernate runs with `ddl-auto=validate` — it checks that the JPA mappings match `schema.sql` and never changes tables.
3. `data.sql` (demo data) is executed by `DemoDataLoader` **only when the database is empty** (first launch).
   Changes made in the admin panel therefore survive restarts.

To reset the demo data: stop the application and delete the `data/` folder.

## Project folder structure

```
football-club-management/
├── pom.xml
├── README.md, DEFENSE_GUIDE.md, LIVE_CODING_GUIDE.md
└── src/
    ├── main/java/com/footballclub/
    │   ├── FootballClubApplication.java
    │   ├── config/        SecurityConfig, DemoDataLoader, GlobalModelAttributes
    │   ├── controller/    HomeController, PlayerController, TeamController, MatchController, RegistrationController
    │   │   ├── admin/     AdminDashboard/Player/Team/Coach/Stadium/Match/Transfer/RegistrationController
    │   │   └── api/       Player/Team/Match/Transfer/Registration/StatisticsApiController
    │   ├── entity/        FootballPlayer (abstract), Forward, Defender, Goalkeeper, Team, Coach, Stadium,
    │   │                  Match, Score, MatchPlayer, Transfer, RegistrationRequest, enums, Scorer, Defending,
    │   │                  PlayerFactory, PlayerComparators, PlayerStatistics
    │   ├── repository/    PlayerRepository, TeamRepository, MatchRepository, MatchPlayerRepository,
    │   │                  TransferRepository, CoachRepository, StadiumRepository, RegistrationRepository
    │   ├── service/       PlayerService, TeamService, MatchService, TransferService, CoachService,
    │   │                  StadiumService, RegistrationService, StatisticsService
    │   ├── dto/           forms (PlayerForm, TeamForm, ...), API responses, DashboardStats, StandingRow, ...
    │   ├── mapper/        PlayerMapper, TeamMapper, MatchMapper, TransferMapper, RegistrationMapper
    │   ├── exception/     FootballClubException + 5 subclasses, GlobalExceptionHandler, ApiExceptionHandler
    │   └── validation/    @DifferentTeams, DifferentTeamsValidator, HasTeams
    ├── main/resources/
    │   ├── application.properties, schema.sql, data.sql
    │   ├── templates/     index, login, error, players/, teams/, matches/, registration/, fragments/, admin/
    │   └── static/        css/style.css, js/app.js, images/favicon.svg
    └── test/java/com/footballclub/
        ├── entity/        PlayerHierarchyTest
        ├── service/       PlayerServiceTest, TransferServiceTest, RegistrationServiceTest (Mockito)
        ├── repository/    RepositoryRelationshipTest (@DataJpaTest)
        ├── controller/    WebControllerTest, ApiControllerTest (MockMvc)
        └── FootballClubApplicationTests
```

## Installation, build and run

**Requirements:** JDK 17 or newer (17 and 21 are tested targets), Maven 3.8+ (or IntelliJ IDEA with its bundled Maven).
Internet access is needed only the first time, to download the Maven dependencies.

```bash
# 1. get the code
git clone https://github.com/<your-username>/football-club-management.git
cd football-club-management

# 2. run the tests
mvn clean test

# 3. start the application
mvn spring-boot:run

# 4. or build an executable jar and run it
mvn clean package
java -jar target/football-club-management-1.0.0.jar
```

Open **http://localhost:8080** (customer site) and **http://localhost:8080/admin** (admin panel).

*IntelliJ IDEA:* File → Open → select the folder with `pom.xml` → wait for Maven import →
run `FootballClubApplication` (green ▶ next to `main`).

**Configuration** (environment variables, all optional):

| Variable | Default | Meaning |
|---|---|---|
| `PORT` | `8080` | HTTP port |
| `DB_PATH` | `./data/footballdb` | H2 database file (relative to the start folder; works on Windows and macOS) |
| `ADMIN_USERNAME` | `admin` | admin login |
| `ADMIN_PASSWORD_HASH` | hash of `admin123` | BCrypt hash of the admin password |

## Database console

1. Log in as admin, then open **http://localhost:8080/h2-console** (or "H2 console" in the admin sidebar).
2. JDBC URL: `jdbc:h2:file:./data/footballdb` (the same value as `spring.datasource.url`), user `sa`, empty password.
3. Example: `SELECT p.full_name, f.goals FROM players p JOIN forwards f ON f.player_id = p.id ORDER BY f.goals DESC;`

## Admin credentials

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN |

This is a **development account**. Only the **BCrypt hash** of the password is stored in
`application.properties`; the plain password is never stored. To change it:

```bash
# generate a hash (any BCrypt tool works), e.g. with Python:
python -c "import bcrypt; print(bcrypt.hashpw(b'MyNewPassword', bcrypt.gensalt()).decode())"
# then start the app with it
export ADMIN_PASSWORD_HASH='$2b$12$....'      # Windows PowerShell:  $env:ADMIN_PASSWORD_HASH='$2b$12$....'
mvn spring-boot:run
```

## Customer and admin workflows

**Customer**
1. Open the home page → see statistics, featured teams, valuable players, fixtures, table.
2. *Players* → search "kane", filter Position = Forward, sort by value → open a player → see his statistics,
   performance score and transfer history.
3. *Teams* → open a team → squad, coach, stadium, matches.
4. *Matches* → upcoming / completed tabs → open a match → line-ups.
5. *Join a club* → fill in the form (try invalid data to see validation) → confirmation page.

**Admin**
1. *Admin login* → `admin` / `admin123` → dashboard.
2. *Registrations* → open the new request → approve it (choose team, jersey, value) → a player is created.
3. *Players* → create / edit / delete, change market value or team directly in the list.
4. *Teams* → create a team, assign a coach and a stadium, open the squad, sign a free agent.
5. *Transfers* → choose Haaland, destination FC Barcelona, fee 150 → "cannot afford" error;
   choose Real Madrid → transfer succeeds, budgets and history are updated.
6. *Matches* → create a match, enter a score, change status, manage the line-up.

## Endpoint list

### Web pages (HTML)

| Method | URL | Access | Description |
|---|---|---|---|
| GET | `/` | public | home page |
| GET | `/teams`, `/teams/{id}` | public | teams list (`?q=`), team details |
| GET | `/players`, `/players/{id}` | public | players (`?q=&position=&teamId=&sort=&page=`), details |
| GET | `/matches`, `/matches/{id}` | public | matches, match details |
| GET/POST | `/register`, GET `/register/success` | public | registration form |
| GET/POST | `/login`, POST `/logout` | public | admin login / logout |
| GET | `/admin` | ADMIN | dashboard |
| GET/POST | `/admin/players`, `/new`, `/{id}/edit`, `/{id}`, `/{id}/delete`, `/{id}/team`, `/{id}/market-value` | ADMIN | player management |
| GET/POST | `/admin/teams`, `/new`, `/{id}`, `/{id}/edit`, `/{id}/delete`, `/{id}/coach`, `/{id}/players` | ADMIN | team management |
| GET/POST | `/admin/coaches`, `/new`, `/{id}/edit`, `/{id}`, `/{id}/unassign`, `/{id}/delete` | ADMIN | coach management |
| GET/POST | `/admin/stadiums`, `/new`, `/{id}/edit`, `/{id}`, `/{id}/delete` | ADMIN | stadium management |
| GET/POST | `/admin/matches`, `/new`, `/{id}/edit`, `/{id}`, `/{id}/result`, `/{id}/status`, `/{id}/delete`, `/{id}/lineup`, `/{id}/lineup/{entryId}/delete` | ADMIN | match management |
| GET/POST | `/admin/transfers` | ADMIN | transfer form + history |
| GET/POST | `/admin/registrations`, `/{id}`, `/{id}/approve`, `/{id}/reject` | ADMIN | registration requests |
| GET | `/h2-console` | ADMIN | database console |

### REST API (JSON)

GET requests are public (except registrations). POST/PUT/PATCH/DELETE require the admin account via **HTTP Basic**.

| Method | URL | Success | Errors |
|---|---|---|---|
| GET | `/api/players?q=&position=&teamId=&sort=&page=&size=` | 200 | 400 |
| GET | `/api/players/{id}` | 200 | 404 |
| POST | `/api/players` | 201 + `Location` | 400, 401, 404, 409 |
| PUT | `/api/players/{id}` | 200 | 400, 401, 404, 409 |
| DELETE | `/api/players/{id}` | 204 | 401, 404 |
| GET | `/api/teams?q=`, `/api/teams/{id}`, `/api/teams/{id}/players` | 200 | 404 |
| POST / PUT / DELETE | `/api/teams`, `/api/teams/{id}` | 201 / 200 / 204 | 400, 401, 404, 409 |
| GET | `/api/matches?scope=all\|upcoming\|completed`, `/api/matches/{id}` | 200 | 404 |
| POST / PUT / DELETE | `/api/matches`, `/api/matches/{id}` | 201 / 200 / 204 | 400, 401, 404 |
| PATCH | `/api/matches/{id}/result` | 200 | 400, 401, 404 |
| GET | `/api/transfers`, `/api/transfers/{id}` | 200 | 404 |
| POST | `/api/transfers` | 201 | 400, 401, 404, **422** (budget / invalid transfer) |
| GET | `/api/registrations?status=`, `/api/registrations/{id}` | 200 (ADMIN) | 401, 404 |
| GET | `/api/statistics`, `/api/statistics/standings`, `/api/statistics/top-scorers`, `/api/statistics/top-performers` | 200 | |

Error body example:

```json
{ "timestamp": "2026-12-21T10:15:30", "status": 422, "error": "Unprocessable Entity",
  "message": "FC Barcelona cannot afford this transfer: budget is 60.00 M EUR, fee is 150 M EUR",
  "path": "/api/transfers", "fieldErrors": null }
```

Examples with `curl`:

```bash
curl http://localhost:8080/api/players?position=FORWARD&sort=valueDesc
curl -u admin:admin123 -H "Content-Type: application/json" -X POST http://localhost:8080/api/players \
     -d '{"fullName":"Api Player","age":22,"nationality":"Kyrgyzstan","position":"DEFENDER","jerseyNumber":66,"marketValue":2.5,"teamId":2,"tackles":10,"interceptions":4}'
curl -u admin:admin123 -H "Content-Type: application/json" -X POST http://localhost:8080/api/transfers \
     -d '{"playerId":11,"toTeamId":1,"fee":120}'
```

## Testing

```bash
mvn clean test
```

| Test class | Type | What it checks |
|---|---|---|
| `PlayerHierarchyTest` | unit | polymorphic scores, interfaces, factory, validation, overloading, equals/hashCode, team budget, match and registration rules |
| `PlayerServiceTest` | Mockito | create (right subclass, team), duplicate jersey, update, position change forbidden, search parameters, delete |
| `TransferServiceTest` | Mockito | successful transfer, **insufficient budget (nothing changes)**, same team, wrong current team, jersey conflict, free agent, not found |
| `RegistrationServiceTest` | Mockito | submit, duplicate pending email, approve creates player, cannot approve twice |
| `RepositoryRelationshipTest` | @DataJpaTest | JOINED inheritance, 1:N / 1:1 / N:M relationships, search query, unique constraint, cascade delete |
| `WebControllerTest` | MockMvc | public pages, search, 404 page, **invalid registration**, admin login with the real BCrypt hash, admin pages, player CRUD, transfer errors, approval |
| `ApiControllerTest` | MockMvc | JSON, 201/204/400/401/404/422 status codes, CRUD, security |
| `FootballClubApplicationTests` | Spring Boot | the application starts, `schema.sql` matches the entities, demo data is loaded |

Tests use an in-memory database (profile `test`), so they never touch `./data/footballdb`.

## Screenshots

Add screenshots to a `docs/screenshots/` folder and reference them here, for example:

| Page | Screenshot |
|---|---|
| Home page | `![Home](docs/screenshots/home.png)` |
| Players (search & filters) | `![Players](docs/screenshots/players.png)` |
| Player details | `![Player](docs/screenshots/player-details.png)` |
| Admin dashboard | `![Dashboard](docs/screenshots/admin-dashboard.png)` |
| Transfer with budget error | `![Transfer](docs/screenshots/transfer-error.png)` |

## GitHub setup

```bash
cd football-club-management
git init
git add .
git commit -m "Football Club Management System - final project"
git branch -M main
# create an EMPTY repository named football-club-management on github.com first, then:
git remote add origin https://github.com/<your-username>/football-club-management.git
git push -u origin main
```

`.gitignore` already excludes `target/`, the `data/` database folder and IDE files.
After pushing, put the repository link at the top of this README.

## Design decisions

* **JOINED inheritance** instead of SINGLE_TABLE: a normalized schema without nullable position columns;
  each position has its own table, which is easy to show in the H2 console.
* **Position cannot be changed** for an existing player, because it decides the Java class of the object.
  Create a new player instead.
* **Transfers are atomic** (`@Transactional`): budgets, player team and history change together or not at all.
* **A team with matches or transfers cannot be deleted** (it would break the history / foreign keys); a new team
  without history can be deleted and its players become free agents.
* **Deleting a player** also deletes his transfers and line-up entries (they describe only him).
* **A registration approval creates a player** of the requested position via `PlayerFactory`.
* Money is stored as `DECIMAL` / `BigDecimal` (millions of euros), never as `double`, to avoid rounding errors.
* Bootstrap and icons come from WebJars, so the UI works without internet once dependencies are downloaded.
