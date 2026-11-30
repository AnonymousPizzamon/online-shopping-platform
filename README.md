# ShoppingWebAppTeam9

CS 3773 (Software Engineering) — Fall 2026, Team 9. Online shopping web application.

**Stack:** Java 21, Spring Boot 4.1 (Web, Thymeleaf, Security, Data JPA, Validation), Bootstrap 5 via CDN, PostgreSQL 16, Docker Compose, deployed to AWS. One codebase, one build, one deploy.

### Which document is which

**Read this README once.** It is the only one you need front to back. The
others are lookups — go to them when the question comes up, not before.

| Document | Purpose | When you read it |
|----------|---------|------------------|
| **This README** | Setup, git workflow, who owns what, what to build | Once, now |
| [`TeamDocs/TEAM_PLAN.md`](TeamDocs/TEAM_PLAN.md) | The schedule — what happens each week, who does it | Once, then at the start of each sprint |
| [`TeamDocs/SCHEMA.md`](TeamDocs/SCHEMA.md) | The database tables, and **five open decisions** | Once — reply to the decisions, then only when the data model comes up |
| [`TeamDocs/CONTRACTS.md`](TeamDocs/CONTRACTS.md) | Which names you may invent vs. which are fixed | Look up while coding |
| [`infra/terraform/README.md`](infra/terraform/README.md) | The AWS stack — bootstrap, costs, scaling down, teardown | Before touching infra, or when a deploy misbehaves |
| [`docs/adr/`](docs/adr/) | Why the two biggest technical calls were made the way they were | When the reasoning behind a decision comes up |
| `templates/README.md` | What to call a new page | When adding a template |
| `package-info.java` in each folder | Who owns this folder, what it must do | When you open an unfamiliar folder |

`TeamDocs/SCRUM_MASTER_ROLE.pdf` and `TECH_STACK.pdf` are Week 1 submissions,
kept as a record. The Week 1 plan PDF was removed once `TEAM_PLAN.md` replaced
it — it is still in git history if the submitted version is ever needed.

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

One-time setup inside the repo:

```bash
git config user.name  "Your Name"
git config user.email "your-github-email@example.com"
```

If you set `core.hooksPath` to `.githooks` earlier, undo it with `git config --unset core.hooksPath`. That hook blocked pushes to `main` and has been removed.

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

Everyone pushes straight to `main` — there are no pull requests. That makes `main` only as healthy as the last push, so test before you push:

```bash
# 1. Start from the latest main
git checkout main
git pull

# 2. Commit as you go
git add -A
git commit -m "Add item-to-cart service and controller"

# 3. Run the tests, pull anything new, then push
./mvnw verify
git pull            # resolve any conflicts here, then re-run verify
git push
```

If `git push` is rejected because someone pushed first, run `git pull` and push again. Don't force-push.

CI runs the full build and tests on every push to `main`. If it goes red, fix it before pushing anything else.

### The four merge rules

Agreed in Week 1. These exist because six people editing one Spring Boot app is where group projects usually break.

1. **One file, one owner.** Need a change outside your area? Message the owner — don't edit it.
2. **Shared files are frozen after Week 2.** Layout, nav, global CSS, and routing go through Nicc only.
3. **Pull from `main` before every work session.** Every time, not just when you remember.
4. **Push daily, not weekly.** Small pushes conflict far less than big ones.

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
- **The database stores an image reference, never image bytes.** Seed and catalog images live in `src/main/resources/static/images/` and are referenced by filename. Photos uploaded through admin My Listings — added after this rule was written — are saved to `app.upload-dir` under a generated name and stored as `uploads/{name}`, so `'/images/' + imageFile` renders both kinds with no change to any template. On AWS that directory is the EFS mount; see §10.
- **Postgres in Docker from day one — tests included.** No H2, no in-memory substitute. Dialect differences only surface at integration, which is the worst time to find them.
- **`docker compose up --build` is the whole setup on a new machine.** If it takes more than that, fix the compose file.
- **Server-rendered Thymeleaf only.** No REST API layer, no JWT, no npm, no separate frontend build. Controllers return pages.
- **Bootstrap 5 comes from the CDN** (`fragments/layout.html`). Prefer a Bootstrap utility class over new CSS; `static/css/app.css` is for the few overrides that Bootstrap can't express.

## 7. Ownership

> **Before you write your first class, read [`TeamDocs/CONTRACTS.md`](TeamDocs/CONTRACTS.md).**
> This section says which *files* are yours. That one says which *names* are
> yours to invent and which are contracts other people's code depends on —
> entity fields, URL prefixes, the layout fragment, method seams.

Roles are fixed for the whole project. Only Scrum Master rotates, weekly — whoever is SM that week still does their normal work, plus runs standups and keeps the board current.

| Role | Area | Owner | Files after the Week 2 freeze |
|------|------|-------|-------------------------------|
| R1 | User accounts + auth | Emily · `@emilymonge` | Auth pages — owner only |
| R2 | Items / catalog + search | Max · `@Maxsav7` | Catalog and search pages — owner only |
| R3 | Cart & checkout | Amir · `@zoeeeyyy` | Cart and checkout pages — owner only |
| R4 | Admin backend | Figgy · `@RFigueroa7410` | Admin pages — owner only |
| R5 | Cloud / infra, plus shared entities + order persistence | Alden · `@AnonymousPizzamon` | CI, deploy config, env files, entity classes, order confirmation — owner only |
| R6 | QA / testing + integration | Nicc · `@nicdoescomp` | Layout, nav, global CSS, routing — **frozen**, changes go through Nicc |

**Where cart hands off to orders.** Both R3 and R5 were written down as owning "order placement and persistence." That phrase is ambiguous — *placement* can mean the checkout flow that produces an order, or the code that creates and stores it — so the split is defined by a method signature instead of by words:

```java
// order/OrderService.java — owned by Alden (R5)
Order placeOrder(Map<Long, Integer> quantitiesByItemId, User customer, DiscountCode discount);
```

(Exceptions, the shared totals math, and what to do after it returns are in
[`CONTRACTS.md`](TeamDocs/CONTRACTS.md#4-cross-package-method-seams).)

**Amir (R3)** owns everything up to and including the call: the cart view, the checkout flow, quantity edits, subtotal, 8.25% sales tax, discount code validation and the discounted amounts shown, sale price display, and the form that submits. His code builds the arguments and calls `placeOrder`.

**Alden (R5)** owns `placeOrder` itself and everything downstream: the `domain/` entity classes and seed data, writing the order and its line items to the database, and the confirmation page the customer lands on (C5).

So "who owns order placement?" is settled by asking who owns `placeOrder` — one method, one owner. `OrderService` lives in `order/`, never in `checkout/`; that is what keeps the CODEOWNERS rules matching the actual split.

**Alden stores orders; Figgy displays them.** The order history requirement (A7) and the current-orders view (A6) are *admin* features — they read Alden's `Order` and `OrderItem` rows and render them under `templates/admin/`. There is no customer-facing order history in the project description, so nobody is building one. Sorting by date, customer, and dollar total is Figgy's, but it needs Alden's entities to carry an order date, a customer reference, and a total — agree those fields before either of you starts.

Template filenames carry that same split — `checkout-*` is Amir's, `order-*` is Alden's, and CODEOWNERS routes reviews by that prefix. Rules are in [`templates/README.md`](src/main/resources/templates/README.md); check it before naming a page.

**The database schema is implemented** — entities in `domain/` and `catalog/Item.java`, columns and decisions in [`TeamDocs/SCHEMA.md`](TeamDocs/SCHEMA.md). Every open decision shipped with its default: no email on users, percent-only discount codes, one role per user, no order status, and a cart requires login.

**Decided:** placing an order reduces `items.quantity`, inside `placeOrder`, in the same transaction as the order insert. Checkout does not decrement. Detail is in the `checkout/` and `order/` package docs.

The schema is owned by the whole team. Alden writes the JPA entity classes that express it, so changes get announced to everyone *and* reviewed by Alden.

Two coordination points worth remembering: discount codes and sale items are created in Figgy's admin and consumed in Amir's cart, so those two data shapes have to match; and Max and Amir carry the most surface area, so spare capacity goes to helping them, not to new scope.

### Requirements → owner

Every bullet from the project description, and who owns it. Functionality is
30% of the grade, marked from a checklist with **roughly equal weight per
item** — so a missed bullet costs the same whether it was hard or trivial.
Build these, and stop.

| # | Requirement | Owner |
|---|-------------|-------|
| **Users** | | |
| U1 | Register for an account | R1 Emily |
| U2 | Change account information (name etc.) | R1 Emily |
| **Items** | | |
| I1 | Items have images | R2 Max (show) · R4 Figgy (set) |
| I2 | Items have price | R2 Max (show) · R4 Figgy (set) |
| I3 | Available quantity **on the main sale page, not the detail page** | R2 Max |
| I4 | Add new items | R4 Figgy |
| **Search** | | |
| S1 | Search by item / description | R2 Max |
| S2 | Sort by price | R2 Max |
| S3 | Sort by availability | R2 Max |
| **Cart** | | |
| C1 | Show items in cart | R3 Amir |
| C2 | Calculate tax at 8.25% | R3 Amir |
| C3 | Show discount codes and the amount discounted | R3 Amir |
| C4 | Indicate when a price is a sale price | R3 Amir |
| C5 | Show order summary and allow the order to be placed | R3 Amir (summary) → R5 Alden (`placeOrder`) |
| **Admin** | | |
| A1 | A dedicated admin UI | R4 Figgy |
| A2 | Modify all items | R4 Figgy |
| A3 | Create discount codes — **must reflect into the cart** | R4 Figgy → R3 Amir |
| A4 | Create sale items — **must reflect into the cart** | R4 Figgy → R3 Amir |
| A5 | Modify users | R4 Figgy (coordinate with R1) |
| A6 | Show currently placed orders | R4 Figgy (reads R5 data) |
| A7 | Order history, sortable by date / customer / dollar size | R4 Figgy (reads R5 data) |
| **Cross-cutting** | | |
| X1 | Database driven | R5 Alden |
| X2 | Intuitive, responsive UI; color scheme (20% of grade) | R6 Nicc + everyone |

Bonus, not required: cloud hosting (R5, already done), mobile-friendly layout
(R6), and anything the team adds to stand out.

### Not in scope — do not build

The description never asks for these. Each one is unpaid work that costs time
the checklist won't reward:

- **Payment processing.** Orders are placed, not paid for.
- **Shipping, addresses, delivery.**
- **A customer-facing order history page.** Order history is an *admin*
  requirement (A7). Customers are only required to register, edit their
  account, and place an order.
- Email or notifications, product reviews, wishlists, a REST API, or a
  separate frontend.

Photo upload was on that list and got built anyway, late, in admin My
Listings, and it was not free: Fargate disks are ephemeral, so keeping the
photos meant adding an EFS volume to the infrastructure after the fact
(`infra/terraform/efs.tf`, §10). It is on record here as what an out-of-scope
feature actually costs, not as permission for the next one.

If you think something here is genuinely needed, raise it with the team before
writing it — bonus points exist, but only after every row above is green.

**The one deliberate exception** is a minimal order confirmation page (R5).
No checklist item asks for it — C5's "summary of order" is the checkout screen
*before* placing — but a POST has to land somewhere, and an empty cart reads
as a crash. Order number, line items, total, link home. It stays small.

### Dates that matter

| Date | What |
|------|------|
| Oct 18 | Feature-complete against the full requirement list. The real deadline — everything after is polish. |
| Nov 1 | Feature freeze. No new features. |
| Nov 9 | Demo, 15 minutes, every member presents their own section. |

Full week-by-week plan, role detail, and grading breakdown: [`TeamDocs/TEAM_PLAN.md`](TeamDocs/TEAM_PLAN.md).

## 8. Layout

```
src/main/java/edu/utsa/cs3773/shoppingwebappteam9/
  ShopApplication.java        entry point
  auth/                       registration, login, account      R1  Emily
  catalog/                    item listing, detail, search      R2  Max
  cart/                       quantities, subtotal, sale price  R3  Amir
  checkout/                   discounts, 8.25% tax, submit      R3  Amir
  admin/                      item mgmt, sales, discount codes  R4  Figgy
  domain/                     shared JPA entities               R5  Alden
  order/                      placement, persistence, history   R5  Alden
  config/                     SecurityConfig is Emily's; rest shared
  web/                        cross-cutting glue only           shared
src/main/resources/
  application.properties      dev config; Docker overrides datasource via env vars
  data.sql                    seed data                         R5  Alden
  templates/                  Thymeleaf views — see templates/README.md
  static/css/app.css          overrides on top of Bootstrap — frozen, R6
  static/images/              item images, referenced by filename
src/test/                     tests; TestcontainersConfiguration starts real Postgres
docs/adr/                     architecture decision records
infra/terraform/              AWS infrastructure as code                R5  Alden
.github/workflows/            ci.yml tests every push and PR; deploy.yml ships main to AWS
compose.yaml                  app + Postgres
Dockerfile                    multi-stage build (JDK 21 build, JRE 21 runtime)
TeamDocs/                     team plan, tech stack, role docs
```

## 9. Configuration

Datasource settings in `application.properties` point at `localhost` for IDE runs. Compose overrides them with `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD`, so the same build works in both places.

Schema is still managed by `spring.jpa.hibernate.ddl-auto=update`, on AWS as well as locally — the move to a migration tool before the deploy never happened. Hibernate creates and updates the tables at startup, and `data.sql` reseeds users and discount codes on every boot.

`SPRING_PROFILES_ACTIVE=prod` on the ECS task layers [`application-prod.properties`](src/main/resources/application-prod.properties) over the defaults: Thymeleaf caching on, SQL logging down to `warn`, DevTools off, uploads at `/app/uploads`, and only the health endpoints exposed.

Credentials in `compose.yaml` are local-development only. On AWS the database password is generated by Terraform, kept in Secrets Manager, and injected into the container by the ECS agent at task start — it is never in the repo, never in the task definition, and never in a Terraform output.

## 10. Deployment

Merge to `main` and the new build goes live on AWS without anyone running a command. The pipeline is [`.github/workflows/deploy.yml`](.github/workflows/deploy.yml); everything it deploys onto is declared in [`infra/terraform/`](infra/terraform/).

### One image, two places

`docker compose up --build` builds the same image that ships to AWS. The [`Dockerfile`](Dockerfile) is a two-stage build: a JDK 21 stage runs `mvnw package`, then the runtime stage copies only the jar onto a JRE 21 base, so no compiler and no source ship in the final image. It runs as a non-root user with UID/GID 10001 — pinned, because the EFS access point on AWS forces that same UID onto every uploaded file, and if the two numbers drift the app gets a permission error on its first upload.

Locally, [`compose.yaml`](compose.yaml) runs that image beside a `postgres:16` container and waits for `pg_isready` before starting the app. On AWS the container is identical. Only the environment differs: the datasource URL points at RDS, `SPRING_PROFILES_ACTIVE=prod` is set, and the password arrives from Secrets Manager instead of being written in a file.

### What runs on AWS

```
browser ──HTTP :8080──> Fargate task  (0.5 vCPU / 1 GB, public subnet, public IP)
                           ├── JDBC ──> RDS PostgreSQL 16  (private subnets, no internet route)
                           ├── NFS  ──> EFS /app/uploads   (listing photos)
                           └── logs ──> CloudWatch  /ecs/team9shop
```

| Service | What it does here |
|---------|-------------------|
| **ECS Fargate** | Runs the container — one task, 0.5 vCPU / 1 GB, no servers to patch |
| **ECR** | Stores the images. Scanned on push, last 10 kept |
| **RDS PostgreSQL 16** | The database. `db.t4g.micro`, encrypted, private, not reachable from the internet |
| **EFS** | Uploaded listing photos, mounted at `/app/uploads`. Fargate disks are ephemeral, so without this every deploy would delete the photos while the `items` rows still pointed at them |
| **Secrets Manager** | The database password, generated by Terraform and injected at task start |
| **CloudWatch Logs** | Container output, 7-day retention |
| **AWS Budgets** | A $5 monthly ceiling. With an address set in `terraform.tfvars` it emails when actual spend passes 80% or the month's forecast passes 100% |

No load balancer and no NAT Gateway. A NAT Gateway alone would cost more than the rest of the stack put together, and a public IP plus a security group that admits only port 8080 gets the same isolation here. The consequences are accepted in [`docs/adr/0002-aws-deploy-architecture.md`](docs/adr/0002-aws-deploy-architecture.md): traffic is HTTP-only, and the address changes on every deploy.

### Shipping a change

Merge to `main`, and the workflow:

1. Asks GitHub for an OIDC token and trades it with AWS for short-lived credentials. There are no AWS access keys in GitHub — the role's trust policy accepts only tokens issued for `refs/heads/main` of this repo, so a branch or a fork cannot assume it.
2. Builds the image and pushes it to ECR, tagged with the 12-character commit SHA as well as `latest`.
3. Reads the task definition that is live right now, swaps in the new image, and registers that as a new revision.
4. Updates the service and waits for the rollout to stabilize. If the container never passes its health check the job fails, instead of going green on a broken deploy.
5. Prints the app's URL into the job summary.

Deploys do not overlap — the workflow holds a `deploy-main` concurrency group, so a second merge queues behind the first.

Two things to expect:

- **A short outage on every deploy.** One task and no load balancer means the old task stops before the replacement starts (`deployment_minimum_healthy_percent = 0` in `ecs.tf`). The new task needs a JVM start, a Hibernate schema update, and `data.sql` before it answers; the health check gives it 90 seconds.
- **A new URL every deploy.** Take it from the workflow's job summary, or run `terraform output -raw find_app_url` and execute the command it prints.

Logs are in CloudWatch under `/ecs/team9shop`, which is the first place to look when a deploy goes green but the site does not answer.

### Changing the infrastructure

Nothing on AWS was clicked together in the console. Ten `.tf` files, one per concern — `network.tf`, `ecs.tf`, `rds.tf`, `efs.tf`, `ecr.tf`, `iam.tf`, `budget.tf`, plus `variables.tf`, `outputs.tf`, and `versions.tf`.

```bash
cd infra/terraform
terraform plan     # read this before applying
terraform apply
```

R5 owns this and is the only one who applies: state is a local file, and two people running `apply` would corrupt it. State and `*.tfvars` are gitignored and must stay that way — state holds the generated database password in plaintext.

Screenshots of the running stack, and what each one is evidence of, are in [`docs/deployment/README.md`](docs/deployment/README.md).

Left running, the stack costs roughly $35 a month, so it is not meant to sit idle between demos. Scaling the service to zero only stops the Fargate half; RDS bills whether a task is running or not. Bootstrap, per-resource costs, and teardown are in [`infra/terraform/README.md`](infra/terraform/README.md).
