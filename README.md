# ShoppingWebAppTeam9

CS 3773 (Software Engineering) — Fall 2026, Team 9. Online shopping web application.

**Stack:** Java 21, Spring Boot 4.1 (Web, Thymeleaf, Security, Data JPA, Validation), Bootstrap 5 via CDN, PostgreSQL 16, Docker Compose, deployed to AWS. One codebase, one build, one deploy.

---

## 1. Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| JDK | 21 | Temurin recommended. `java -version` must report 21. |
| Docker Desktop | current | Needed for the Postgres container. |
| Git | current | |

Maven is not required — the repo ships the wrapper (`mvnw` / `mvnw.cmd`).

## 2. First-time setup

```bash
git clone https://github.com/Software-Engineering1-project/ShoppingWebAppTeam9.git
cd ShoppingWebAppTeam9
```

Two one-time commands inside the repo:

```bash
git config user.name  "Your Name"
git config user.email "your-github-email@example.com"

git config core.hooksPath .githooks
```

The second one enables a pre-push hook that refuses direct pushes to `main`. Everyone runs it — the repo is private on a free plan, so GitHub itself will not block those pushes, and this hook is what stops the accidental ones. A CI job also flags any commit that reaches `main` without a pull request.

## 3. Running the app

### Option A — everything in Docker (matches CI and the deploy target)

```bash
docker compose up --build
```

App: http://localhost:8080 · Postgres: `localhost:5432` (db `shopdb`, user `shop`, password `shop`).

Stop with `Ctrl+C`. To wipe the database volume and start clean:

```bash
docker compose down -v
```

### Option B — database in Docker, app from the IDE

Faster inner loop. DevTools restart and Thymeleaf cache-off are already configured.

```bash
docker compose up -d db
./mvnw spring-boot:run
```

On Windows use `mvnw.cmd` instead of `./mvnw`.

### Running tests

```bash
./mvnw verify
```

Tests run against a real PostgreSQL 16 container started by Testcontainers, so **Docker must be running**. No manual database setup: the container is created for the test run and thrown away afterward, and Spring Boot wires the connection details automatically. Reasoning is in [`docs/adr/0001-real-postgres-in-tests.md`](docs/adr/0001-real-postgres-in-tests.md).

The first run pulls the `postgres:16` image and takes a minute; after that, container startup adds roughly 10 to 20 seconds.

## 4. Git workflow

`main` is always deployable. Nobody commits to `main` directly — everything lands through a pull request.

```bash
# 1. Start from the latest main
git checkout main
git pull

# 2. Branch for your work
git checkout -b feat/cart-add-item

# 3. Commit as you go
git add -A
git commit -m "Add item-to-cart service and controller"

# 4. Push and open a PR
git push -u origin feat/cart-add-item
```

Then open the PR on GitHub against `main`, fill in the template, and request a review.

### Branch naming

| Prefix | Use for | Example |
|--------|---------|---------|
| `feat/` | new functionality | `feat/cart-discount-code` |
| `fix/` | bug fixes | `fix/login-redirect` |
| `chore/` | build, config, deps | `chore/bump-postgres-driver` |
| `docs/` | documentation only | `docs/sprint2-report` |

### Keeping a branch current

If `main` moved while you were working:

```bash
git checkout main && git pull
git checkout feat/your-branch
git merge main          # resolve conflicts here, not in the PR
```

### The four merge rules

Agreed in Week 1. These exist because six people editing one Spring Boot app is where group projects usually break.

1. **One file, one owner.** Need a change outside your area? Message the owner — don't edit it.
2. **Shared files are frozen after Week 2.** Layout, nav, global CSS, and routing go through Nicc only.
3. **Pull from `main` before every work session.** Every time, not just when you remember.
4. **Merge daily, not weekly.** Small pull requests conflict far less than big ones.

Plus the repo hygiene ones: never commit `target/`, `.env`, IDE workspace files, or credentials; run `./mvnw verify` before pushing; never force-push `main`.

### When a merge breaks the build

Nicc triages red CI first. It goes to Alden only when the failure is in the pipeline or the environment rather than the code. If Nicc is overloaded in Weeks 6–8, merge coordination moves to whoever is Scrum Master that week.

## 5. When something breaks

**`Could not find a valid Docker environment` during `mvnw verify`**
Docker Desktop is not running. Start it, wait for the whale icon to settle, and check with `docker info`. The stack trace above this line is long and mentions `entityManagerFactory` and `dataSource` — ignore all of it, the last `Caused by` is the real one.

**`invalid target release: 21` or unrecognized class file version**
Wrong JDK. Run `java -version`; it must report 21. Not 17, not 24. In IntelliJ also check File → Project Structure → SDK.

**Port 8080 or 5432 already in use**
Something else is on the port — often a previous run that did not shut down. `docker compose down` first. For 5432, a locally installed PostgreSQL service will conflict with the container; stop the service or change the host-side port in `compose.yaml`.

**`exec format error` or `mvnw: not found` inside the Docker build**
Line endings on `mvnw` got converted to CRLF. `.gitattributes` prevents this, but a file committed before it existed can carry the problem. Fix with `git add --renormalize .`.

**App starts but pages 404 or show a Thymeleaf error**
Template name mismatch between the controller's return string and the file in `src/main/resources/templates/`. The exception names the template it looked for.

**Tests pass locally but CI fails**
Usually a file that was never committed. Check `git status` for untracked files that the build needs.

## 6. Project conventions

Locked in Week 1. These are not style preferences — breaking them causes rework.

- **Money is `BigDecimal`, never `double` or `float`.** Floating point produces wrong totals, and the 8.25% tax has to be exact.
- **Item images go in `src/main/resources/static/images/`.** The database stores only the filename; the admin form takes a filename or a URL string. No file-upload handling.
- **Postgres in Docker from day one — tests included.** No H2, no in-memory substitute. Dialect differences only surface at integration, which is the worst time to find them.
- **`docker compose up --build` is the whole setup on a new machine.** If it takes more than that, fix the compose file.
- **Server-rendered Thymeleaf only.** No REST API layer, no JWT, no npm, no separate frontend build. Controllers return pages.
- **Bootstrap 5 comes from the CDN** (`fragments/layout.html`). Prefer a Bootstrap utility class over new CSS; `static/css/app.css` is for the few overrides that Bootstrap can't express.

## 7. Ownership

Roles are fixed for the whole project. Only Scrum Master rotates, weekly — whoever is SM that week still does their normal work, plus runs standups and keeps the board current.

| Role | Area | Owner | Files after the Week 2 freeze |
|------|------|-------|-------------------------------|
| R1 | User accounts + auth | Emily | Auth pages — owner only |
| R2 | Items / catalog + search | Max | Catalog and search pages — owner only |
| R3 | Cart & checkout | Amir | Cart and checkout pages — owner only |
| R4 | Admin backend | Figgy | Admin pages — owner only |
| R5 | Cloud / infra | Alden | CI, deploy config, env files — owner only |
| R6 | QA / testing + integration | Nicc | Layout, nav, global CSS, routing — **frozen**, changes go through Nicc |

The database schema is owned by the whole team: it was agreed in Week 1, and changes get announced to everyone.

Two coordination points worth remembering: discount codes and sale items are created in Figgy's admin and consumed in Amir's cart, so those two data shapes have to match; and Max and Amir carry the most surface area, so spare capacity goes to helping them, not to new scope.

### Dates that matter

| Date | What |
|------|------|
| Oct 18 | Feature-complete against the full requirement list. The real deadline — everything after is polish. |
| Nov 1 | Feature freeze. No new features. |
| Nov 9 | Demo, 15 minutes, every member presents their own section. |

Full week-by-week plan, role detail, and grading breakdown: [`TeamDocs/TEAM_PLAN_1.pdf`](TeamDocs/TEAM_PLAN_1.pdf).

## 8. Layout

```
src/main/java/edu/utsa/cs3773/shoppingwebappteam9/
  ShopApplication.java        entry point
  config/                     Spring Security and app configuration
  web/                        controllers and view advice
src/main/resources/
  application.properties      dev config; Docker overrides datasource via env vars
  templates/                  Thymeleaf views (fragments/layout.html is the shell)
  static/css/app.css          overrides on top of Bootstrap
  static/images/              item images, referenced by filename
src/test/                     tests; TestcontainersConfiguration starts real Postgres
docs/adr/                     architecture decision records
.github/workflows/           CI, plus the guard that flags direct pushes to main
.githooks/pre-push            blocks direct pushes to main (enable with core.hooksPath)
compose.yaml                  app + Postgres
Dockerfile                    multi-stage build (JDK 21 build, JRE 21 runtime)
TeamDocs/                     team plan, tech stack, role docs
```

## 9. Configuration

Datasource settings in `application.properties` point at `localhost` for IDE runs. Compose overrides them with `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD`, so the same build works in both places.

Schema is managed by `spring.jpa.hibernate.ddl-auto=update` for now. Before the AWS deploy this moves to a migration tool so schema changes are reviewable.

Credentials in `compose.yaml` are local-development only. Real secrets go in environment variables on the deploy target, never in the repo.
