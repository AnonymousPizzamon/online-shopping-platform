# Deployment evidence — screenshot guide

What to capture, where to find it, and what each shot proves. Written against
the live stack on **2026-11-29**; every ID and URL below was read from the
running account, not copied out of the Terraform files.

Drop the images in [`images/`](images/) using the filenames given here and the
captions render with them. The prose that explains the architecture is
[README §10](../../README.md#10-deployment) — this file is the picture half.

---

## Before you start

**The stack was up when these were captured** (it has since been torn down). Verified 2026-11-29:

| | |
|---|---|
| App | http://3.132.213.1:8080 — HTTP 200, `/actuator/health/liveness` reports `UP` |
| ECS | `team9shop-service`, 1/1 running, task definition revision **3**, `HEALTHY` since 2026-11-25 19:03 |
| Image | `83106b1bb060` (+ `latest`), pushed 2026-11-25 |
| RDS | `team9shop-db`, PostgreSQL **16.13**, `db.t4g.micro`, available, not publicly accessible, encrypted |
| Terraform | `terraform plan` → **No changes. Your infrastructure matches the configuration.** |
| Account | `<account-id>` (redacted), region `us-east-2` |

**Capture everything before you tear anything down.** Most of these shots
cannot be retaken after `terraform destroy`, and the stack is costing money
every day it stays up — see [After the capture](#after-the-capture).

**You may not be able to sign in to the console as the identity the CLI uses.**
The AWS CLI here authenticates as the IAM *user* `terraform_deploy`, which may
have access keys but no console password. Console screenshots need a login
that can reach the browser console — the root user or your own IAM user.

**The public IP changes on every deploy.** `3.132.213.1` is current. If you
redeploy mid-capture, re-run this and use the new address:

```powershell
terraform -chdir=infra/terraform output -raw find_app_url
```

### How to capture

Take the shots in **your own browser**, not in a preview pane — a pane capture
is limited to its on-screen size (443 px wide here) and comes out as JPEG.

**Win+PrtScn** writes a full-resolution PNG to the Screenshots folder. On
this machine that is **not** `%USERPROFILE%\Pictures\` — the Pictures
folder is redirected to OneDrive, so shots land in:

```
%USERPROFILE%\OneDrive\Pictures\Screenshots\
```

That folder already holds older screenshots, the newest from 2026-11-25,
so the capture run is identified **by date**: anything stamped 2026-11-29 or
later is from this run. Take the shots in the order below and they sort by
capture time, which makes renaming them to the filenames here a single pass.

⚠️ **That folder syncs to OneDrive.** Every console screenshot — account ID,
ARNs, public IP — is uploaded automatically. That is fine for a private
repo, but it does mean the images exist outside this machine before anyone
has reviewed them. See [Redaction](#redaction).

**Every console link below was opened and verified**, and each one lands on
the tab that actually shows the evidence. Two things to know:

- **Console pages take 5–10 seconds to render.** The frame around the data
  appears first. Wait for the values before you press Win+PrtScn.
- **The AWS console is one browser tab.** Opening the next link replaces the
  last page, so capture each before moving on.

### Never screenshot these

- **Secrets Manager → "Retrieve secret value"** — that is the live database
  password. The secret's *overview* page is fine and proves the same point.
- `infra/terraform/terraform.tfvars` — holds the budget alert email address.
- `infra/terraform/terraform.tfstate` — holds the database password in plaintext.
- Any `terraform output` run without `-raw` filtering, and any terminal
  scrollback where `terraform apply` printed sensitive values.

### Redaction

This write-up is public, so the **account ID** is redacted: it is blacked out
of every ARN in `images/` and written as `<account-id>` in the text.

The **public IP** `3.132.213.1` is left in. It belonged to the Fargate task,
and the stack has since been torn down (see
[Then tear it down](#then-tear-it-down)), so the address no longer reaches
this app. While the stack was up it mattered: the app is HTTP-only, has no
load balancer in front of it, and the seeded accounts in `data.sql` all use
the password `password`.

---

## The core eight

If you only have time for eight, take these. They cover packaging, the
registry, the runtime, the database, the pipeline, the keyless auth, the IaC,
and the live result.

1. `01-compose-up.png` — local Docker Compose
2. `03-actions-deploy-run.png` — the green deploy
3. `06-github-secrets-empty.png` — no AWS keys in GitHub
4. `07-ecr-images.png` — the image in ECR
5. `08b-ecs-service.png` — the task running on Fargate
6. `11-rds-instance.png` — RDS, private and encrypted
7. `19-terraform-plan.png` — no drift
8. `24-live-storefront.png` — the app answering on an AWS address

---

## Figure list

One line per image, for a report's list of figures or for alt text. The longer
`Caption:` blocks further down are what goes *under* each figure; these are
what goes in an index.

| Image | Description |
|---|---|
| `01-compose-up.png` | `docker compose up --build` starting the app container alongside PostgreSQL 16 |
| `02-localhost-storefront.png` | The storefront served from `localhost:8080` by the locally built image |
| `03-actions-deploy-run.png` | A successful deploy run in GitHub Actions, triggered by a merge to `main` |
| `03b-actions-failures.png` | Two earlier failed runs of the same workflow, before the trust policy was corrected |
| `04-actions-job-summary.png` | The job summary printing the deployed application's public URL |
| `05-actions-oidc-step.png` | The credentials step trading a GitHub OIDC token for temporary AWS credentials |
| `06-github-secrets-empty.png` | The repository's Actions secrets page, holding no AWS access keys |
| `07-ecr-images.png` | The ECR repository showing the image tagged with its commit SHA |
| `08-ecs-cluster.png` | The ECS Clusters list — one cluster, one service, one running task, **0 EC2** container instances |
| `08b-ecs-service.png` | The service's configuration: Fargate launch type and task definition revision 3 |
| `08c-ecs-service-tasks.png` | The service's Tasks tab — deployment **Success**, one **Healthy** task on revision 3 |
| `09-ecs-task-configuration.png` | The running task — **Launch type: Fargate**, revision 3, .5 vCPU / 1 GiB, and the external address `3.132.213.1:8080` |
| `10-taskdef-efs-volume.png` | The task definition's `uploads` volume bound to the EFS file system |
| `11-rds-instance.png` | The RDS instance — PostgreSQL 16.13, `db.t4g.micro`, encrypted, not publicly accessible |
| `12-vpc-resource-map.png` | The VPC resource map — four subnets across two availability zones, no NAT gateway |
| `13-sg-db-inbound.png` | The database security group's single inbound rule, port 5432 from the app's group |
| `14-secrets-manager-overview.png` | The Secrets Manager entry holding the generated database password, value not shown |
| `15-cloudwatch-logs.png` | A CloudWatch log stream showing the application's startup lines |
| `16-efs-filesystem.png` | The EFS file system — encrypted, two mount targets, access point pinning uid/gid 10001 |
| `17-iam-trust-policy.png` | The deploy role's trust policy, scoped to one repository and the `main` branch |
| `18-budget.png` | The monthly AWS budget and its alert thresholds |
| `19-terraform-plan.png` | `terraform plan` reporting no difference between the code and the running account |
| `20-terraform-state-list.png` | `terraform state list` enumerating the 41 managed resources *(optional)* |
| `21-upload-before.png` | A listing displaying a freshly uploaded photo, before the task is replaced |
| `22-new-task.png` | A new task ID and new public IP in the ECS console after a forced deployment |
| `23-upload-after.png` | The same listing photo still rendering at the new address |
| `24-live-storefront.png` | The storefront answering at `3.132.213.1:8080`, the same address the task reports |

---

## Group A — Local packaging (Docker)

### `01-compose-up.png` — Compose brings up app + database

**Where:** your terminal, in the repo root.

```powershell
docker compose down -v; docker compose up --build
```

**Must show:** both `db` and `app` services starting, and the Spring Boot
banner with `Started ShopApplication`. If the scrollback is too long, take
`docker compose ps` instead — it shows both containers and the `healthy`
state of `db` in one frame.

> **Caption:** One command builds the image and starts it beside a
> PostgreSQL 16 container. The app waits for the database's `pg_isready`
> health check before it starts.

### `02-localhost-storefront.png` — the app on localhost

**Where:** http://localhost:8080

> **Caption:** The same image that runs on AWS, running locally. The only
> difference between the two is the environment the container is handed.

---

## Group B — The pipeline (GitHub Actions)

### `03-actions-deploy-run.png` — the green deploy

**Where:** [run 45732780081](https://github.com/Software-Engineering1-project/ShoppingWebAppTeam9/actions/runs/45732780081)
— "Alarm on monthly spend crossing a $5 ceiling", 14m23s, success.

**Must show:** all steps green, especially *Build and push image*, *Deploy*,
and *Print the app URL*.

> **Caption:** Merging to `main` builds the image, pushes it to ECR, registers
> a new task definition revision, and waits for the ECS rollout to stabilize.
> No one runs a command.

**Worth capturing too:** the two **failed** runs above it in the list
(`45712489165`, `45711237052`). They are the OIDC trust policy being wrong
before it was right, and a failure you diagnosed is better evidence of
understanding than a green tick. Optional: `03b-actions-failures.png`.

### `04-actions-job-summary.png` — the deployed URL

**Where:** same run, scroll to the job summary at the top.

**Must show:** the `### Deployed` heading and the `http://<ip>:8080` line.

> **Caption:** The workflow resolves the new task's public IP through the ECS
> and EC2 APIs and writes it into the run summary, because without a load
> balancer the address changes on every deploy.

### `05-actions-oidc-step.png` — assuming the role, keylessly

**Where:** same run → expand **Configure AWS credentials**.

**Must show:** the step succeeding with no access-key input.

> **Caption:** GitHub signs a token that states which repository and branch
> the job is running from; AWS trades it for credentials that expire with the
> job.

### `06-github-secrets-empty.png` — nothing to leak

**Where:** repo → Settings → Secrets and variables → Actions.

**Must show:** the **Secrets** tab holding no AWS credentials, and the
**Variables** tab holding `AWS_DEPLOY_ROLE` — a role ARN, which is an
identifier, not a credential.

> **Caption:** There is no AWS access key stored in this repository. A leaked
> repository secret cannot be replayed against the account because there is no
> secret to leak.

---

## Group C — The AWS console

All links below are region `us-east-2` and are best-effort deep links; if one
has drifted, the click path in each entry still works.

### `07-ecr-images.png` — the image registry

**Where:** [ECR → team9shop](https://us-east-2.console.aws.amazon.com/ecr/repositories/private/<account-id>/team9shop?region=us-east-2)

**Must show:** the image tagged `83106b1bb060` and `latest`, ~176 MB.
Verified on the page.

**Scan on push is not on this screen.** It is a repository setting, not an
image property — the image rows do not mention it. Capture it from
**ECR → Repositories** (the list has a *Scan on push* column) or from this
repository's **Settings**. The value is `true`, confirmed against the API.

> **Caption:** Every image is tagged with the commit SHA that produced it, so
> a running task can always be traced back to a commit. A lifecycle policy
> expires everything past the most recent ten.

### `08-ecs-cluster.png` — the cluster, and what is in it

**Where:** [ECS → Clusters → team9shop-cluster](https://us-east-2.console.aws.amazon.com/ecs/v2/clusters/team9shop-cluster?region=us-east-2)

The page opens on the **Services** tab. Everything below is in the
**Cluster overview** strip above the tabs, so the landing tab does not matter.

**Must show:** status **Active**, Services **1 active | 0 draining**, Tasks
**1 running | 0 pending**, and **Registered container instances: –**.
Captured and confirmed on 2026-11-30.

**The console does not use the words "Container Insights".** The overview
strip calls the field **CloudWatch monitoring**, and its value here reads
**Default** — which is how the console renders a cluster that has not turned
Insights on. The API reports `containerInsights = disabled`, and `ecs.tf:11`
sets it that way on purpose (`# billable, and not useful at this scale`).
Caption it from the code, not from the word "Default" on screen, or the shot
will not support the sentence.

**Registered container instances shows a dash, not a zero.** Same meaning —
nothing is registered — but do not write "0 instances" in a caption when the
screenshot says `–`.

Worth knowing before you caption it: the cluster has **no capacity providers
attached**. The service asks for `launch_type = "FARGATE"` directly
(`ecs.tf:132`) rather than going through a capacity provider strategy, so do
not describe the cluster as "configured for Fargate" — it is configured for
nothing in particular, and the service names Fargate itself. If you want that
visible, the **Infrastructure** tab is where capacity providers would be
listed; the overview strip does not mention them.

> **Caption:** No container instances are registered to this cluster — the
> dash is the point. There are no EC2 machines underneath it, which is what
> makes this Fargate rather than ECS-on-EC2: the cluster is a scheduling
> boundary, not a pool of servers. One service, one task.

### `08b-ecs-service.png` — the running service

**Where:** [ECS service → Configuration and networking](https://us-east-2.console.aws.amazon.com/ecs/v2/clusters/team9shop-cluster/services/team9shop-service/configuration?region=us-east-2)

⚠️ **Use that link, not the plain service link.** The service URL opens on
*Health and metrics*, which shows CPU and memory graphs and mentions neither
the launch type nor the task definition revision. The
**Configuration and networking** tab is where both live — verified.

**Must show:** Launch type **Fargate**, task definition `team9shop:3`, and the
service's 1/1 running count in the overview strip at the top.

> **Caption:** One Fargate task, 0.5 vCPU and 1 GB. There is no EC2 instance
> to patch, size, or pay for while idle.

### `09-ecs-task-networking.png` — how traffic reaches it

**Where:** [the running task → Networking](https://us-east-2.console.aws.amazon.com/ecs/v2/clusters/team9shop-cluster/tasks/eeee5a99f0834779bd04762699d090ca/networking?region=us-east-2)
— task `eeee5a99f0834779bd04762699d090ca` as of 2026-11-29. If you have run
the Group E demo, that task is gone; take the current one from the service's
**Tasks** tab instead.

**Must show:** the public IP, the subnet, and security group
`team9shop-app-sg`.

> **Caption:** The task sits in a public subnet with a public IP. That is what
> replaces a NAT Gateway, which would cost more per month than the rest of the
> stack combined.

### `10-taskdef-efs-volume.png` — the persistent volume

**Where:** [task definition `team9shop:3`](https://us-east-2.console.aws.amazon.com/ecs/v2/task-definitions/team9shop/3?region=us-east-2)
→ **Volumes** / **Storage**.

**Must show:** the `uploads` volume, the EFS file system ID
`fs-0ba2950c841dd8b49`, the access point, **transit encryption enabled**, and
the container mount path `/app/uploads`.

> **Caption:** Fargate task storage is ephemeral. Without this volume every
> deploy would delete the uploaded listing photos while the `items` rows still
> pointed at them.

### `11-rds-instance.png` — the database

**Where:** [RDS → team9shop-db](https://us-east-2.console.aws.amazon.com/rds/home?region=us-east-2#database:id=team9shop-db;is-cluster=false)

**Must show:** status **Available**, engine **PostgreSQL 16.13**, class
**db.t4g.micro**, **Publicly accessible: No**, and **Encryption: Enabled**.

> **Caption:** The same PostgreSQL major version as Compose and the
> Testcontainers test suite, so the same SQL runs in development, in CI, and
> here. It has no route to the internet.

### `12-vpc-resource-map.png` — the network

**Where:** [VPC → vpc-03ff5020afcdc83ef → Resource map](https://us-east-2.console.aws.amazon.com/vpcconsole/home?region=us-east-2#VpcDetails:VpcId=vpc-03ff5020afcdc83ef)

**Must show:** two public and two private subnets across two availability
zones, the internet gateway, and **no NAT gateway**. Verified: the link opens
with the **Resource map** tab already selected, showing VPC, Subnets (4) and
Route tables (2) side by side.

> **Caption:** Public subnets hold the task; private subnets hold only the
> database. RDS requires subnets in two availability zones even for a
> single-AZ instance.

### `13-sg-db-inbound.png` — the database is not open

**Where:** [security group `sg-01c3299e42abd88c1` (team9shop-db)](https://us-east-2.console.aws.amazon.com/vpcconsole/home?region=us-east-2#SecurityGroup:groupId=sg-01c3299e42abd88c1)
— opens on **Inbound rules** already selected.

**Must show:** exactly one rule — TCP, port 5432, source
`sg-06c9e69a61061461b` (the app security group), **not** `0.0.0.0/0`.
Verified: one rule, nothing else.

> **Caption:** Postgres accepts connections from the application's security
> group and from nothing else. The same pattern gates EFS on port 2049.

### `14-secrets-manager-overview.png` — the password

**Where:** [Secrets Manager → team9shop/db-password](https://us-east-2.console.aws.amazon.com/secretsmanager/secret?name=team9shop%2Fdb-password&region=us-east-2)
— goes straight to the secret, verified.

**Must show:** the secret's overview page. **Do not click "Retrieve secret
value."**

> **Caption:** Terraform generates the database password and stores it here.
> The ECS agent injects it into the container at task start, so it never
> appears in the repository, the task definition, or an environment variable
> anyone can print.

### `15-cloudwatch-logs.png` — the application's logs

**Where:** [CloudWatch → /ecs/team9shop](https://us-east-2.console.aws.amazon.com/cloudwatch/home?region=us-east-2#logsV2:log-groups/log-group/$252Fecs$252Fteam9shop)
→ then click the newest stream, `app/app/eeee5a99f0834779bd04762699d090ca`.
The log group page opens correctly; the stream list takes a few seconds.

**Must show:** the Spring Boot startup lines, ideally `Started
ShopApplication`, with timestamps.

Worth pointing out in the caption: the stream name ends in
`eeee5a99f0834779bd04762699d090ca`, which **is** the running task's ID. A log
stream traces back to the exact task that produced it.

> **Caption:** Container output goes straight to CloudWatch Logs with 7-day
> retention. This is the first place to look when a deploy goes green but the
> site does not answer.

### `16-efs-filesystem.png` — where the photos live

**Where:** [EFS → fs-0ba2950c841dd8b49](https://us-east-2.console.aws.amazon.com/efs/home?region=us-east-2#/file-systems/fs-0ba2950c841dd8b49)

**Must show:** **Encrypted: Yes**, two mount targets in two AZs, and the
access point's POSIX user **uid/gid 10001**.

> **Caption:** The access point forces every file to uid/gid 10001 regardless
> of what the container asks for. The Dockerfile pins the `spring` user to the
> same numbers; if they drift apart the first upload fails with a permission
> error.

### `17-iam-trust-policy.png` — who is allowed to deploy

**Where:** [IAM → team9shop-github-deploy → Trust relationships](https://us-east-1.console.aws.amazon.com/iam/home#/roles/details/team9shop-github-deploy?section=trust_relationships)

IAM is a global service, so this one leaves `us-east-2` and lands in the
`us-east-1` console. That is expected, not a wrong link — verified.

**Must show:** the `sts:AssumeRoleWithWebIdentity` action and both
`StringEquals` conditions — the `:aud` check and the `:sub` check pinned to
`ref:refs/heads/main`.

> **Caption:** The trust policy names one repository and one branch. A pull
> request from a fork, or any other branch, cannot assume this role even with
> a valid GitHub token.

### `18-budget.png` — the cost guardrail

**Where:** [Billing → Budgets](https://us-east-1.console.aws.amazon.com/billing/home#/budgets)
— redirects to `costmanagement/home#/budgets/overview`, which is correct.
Billing is global, not `us-east-2`. Verified: all three budgets listed.

**Must show:** the `team9shop-monthly` budget and its $5 limit.

> **Caption:** A monthly ceiling with alerts at 80% of actual spend and at a
> forecast crossing 100%. Spend approaching the limit does not mean the app
> got popular — it means something is running that should not be.

⚠️ **Read [After the capture](#after-the-capture) before you screenshot this
page.** The console shows three budgets, and two of them do not say what you
would want a grader to read.

---

## Group D — Terraform

### `19-terraform-plan.png` — the code matches reality

**Where:** your terminal.

```powershell
terraform -chdir=infra/terraform plan
```

**Must show:** the final line — **"No changes. Your infrastructure matches the
configuration."** Verified 2026-11-29.

> **Caption:** Nothing in this account was clicked together in the console.
> Terraform's plan against the live account reports no difference between the
> code and what is running: 41 managed resources across ten `.tf` files.

### `20-terraform-state-list.png` — the inventory (optional)

```powershell
terraform -chdir=infra/terraform state list
```

> **Caption:** Every resource the project owns, by name — VPC, subnets,
> security groups, ECS, ECR, RDS, EFS, Secrets Manager, CloudWatch, IAM, and
> the budget.

---

## Group E — The EFS persistence demo

This is the sequence worth the most, because it shows a problem being solved
rather than a service being switched on. It needs three shots and about five
minutes.

Sign in to the deployed app at http://3.132.213.1:8080 as the seeded admin
account (`admin`, in `data.sql`) and go to **My Listings**.

| Shot | Do this | Must show |
|---|---|---|
| `21-upload-before.png` | Upload a photo to any listing | The listing rendering the uploaded photo, not the grey placeholder |
| `22-new-task.png` | Force a replacement task (below), wait for it to go healthy | A new task ID and a **new public IP** in the ECS console |
| `23-upload-after.png` | Reload the catalog at the **new** IP | The same photo still there |

```powershell
aws ecs update-service --cluster team9shop-cluster --service team9shop-service --force-new-deployment --region us-east-2
```

> **Caption:** The container that stored the photo no longer exists, and the
> address changed. The photo survived because it was written to an EFS mount
> rather than the container's own disk.

Note that today the catalog shows `product-placeholder.svg` for all four
seeded items — `static/images/` contains no product photos, so an upload is
the only way to get a real image on screen. That makes the before/after
contrast unusually clear.

---

## Group F — The live application

### `24-live-storefront.png` — it is actually on the internet

**Where:** http://3.132.213.1:8080

**Must show:** the catalog rendering, **with the address bar visible** — the
public IP is the whole point of the shot.

> **Caption:** The storefront, served by a Fargate task in `us-east-2`,
> reading from RDS and serving photos from EFS.

---

## After the capture

### Check the budgets before you screenshot them

The account currently has **three** budgets, and only one of them is this
project's:

| Budget | Limit | Actual | Forecast |
|---|---|---|---|
| `team9shop-monthly` (Terraform) | $5 | $0.00 | $1.11 |
| `My Monthly Cost Budget` | $10 | **$18.20** | $18.47 |
| `My Zero-Spend Budget` | $1 | $0.00 | $1.11 |

Two things to understand before this page goes into a report:

1. **Real month-to-date spend is $18.20, already over the $10 budget.** The
   `team9shop-monthly` budget reporting `$0.00` is not evidence that the stack
   is free — a budget created on Nov 25 has not been attributed a full month
   of cost. Do not caption the $5 budget as proof of a cheap stack.
2. **The other two budgets are not from this project.** Crop or exclude them,
   or explain them; a grader looking at a page that says a $10 budget is 182%
   consumed will ask.

### Then tear it down

The demo was Nov 9. The stack has been running since Nov 25 and bills every
day it stays up — roughly $35 a month at this shape. Once the screenshots are
in `images/`, destroy it:

```powershell
terraform -chdir=infra/terraform destroy
```

Scaling the service to zero is not enough: RDS bills whether a task is running
or not. Teardown order, and the ECR-must-be-empty-first gotcha, are in
[`infra/terraform/README.md`](../../infra/terraform/README.md).

Everything in this guide is reproducible from the Terraform in the repo, so a
teardown costs nothing but the twelve minutes of a fresh `terraform apply`.
