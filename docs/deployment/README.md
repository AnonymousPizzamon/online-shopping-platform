# Deployment evidence

Screenshots of the stack running in AWS (`us-east-2`), taken in late November
and early December 2026. The stack has since been torn down. The AWS account
ID is blacked out wherever it appeared. For how the pieces fit together, see
the [README](../../README.md#architecture).

## Locally: the same image in Docker

### One command starts the app and its database

![docker compose up starting the app container beside PostgreSQL 16](images/01-compose-up.png)

`docker compose up --build` builds the image and starts it beside a
PostgreSQL 16 container. The app waits for the database's health check before
it starts. AWS runs this same image; only the environment it's given differs.

## The pipeline

### A merge to `main` deploys itself

![A successful run of the Deploy to AWS workflow, every step green](images/03-actions-deploy-run.png)

The workflow builds the image, pushes it to ECR, registers a new task
definition revision, and waits for the ECS rollout to settle. Nobody runs a
command. Most of the 14 minutes is ECS waiting for the new task to pass its
health check.

### Credentials without keys

![The Configure AWS credentials step assuming the deploy role through OIDC](images/05-actions-oidc-step.png)

GitHub signs a token that says which repository and branch the job is running
from. AWS trades it for credentials that expire when the job ends.

### Nothing stored that could leak

![The repository's Actions secrets page, with no secrets](images/06-github-secrets-empty.png)

The repository has no secrets at all: no AWS access keys, nothing at the
environment level. The workflow reads only the deploy role's ARN, which
identifies the role but grants nothing on its own.

### Only one repository and one branch can deploy

![The deploy role's trust policy, with audience and subject conditions](images/17-iam-trust-policy.png)

The deploy role's trust policy checks the token's audience and its subject,
and the subject is pinned to the `main` branch of the course repository. A
fork, or any other branch, can't assume the role even with a valid GitHub
token.

## Running in AWS

### Images, tagged by commit

![The ECR repository listing images tagged with commit SHAs](images/07-ecr-images.png)

Every image is tagged with the commit SHA that produced it, so a running task
can be traced back to its commit. A lifecycle policy keeps the newest ten.
These tags come from the original repository; commit IDs in this mirror are
different.

### A cluster with no servers in it

![The ECS clusters list: one service, one running task, 0 EC2 instances](images/08-ecs-cluster.png)

One cluster, one service, one running task, and zero EC2 container instances.
Fargate supplies the compute, so there's no machine to patch, size, or pay for
while idle.

### The service

![The ECS service configuration: Fargate launch type, task definition revision 3](images/08b-ecs-service.png)

The service runs on Fargate with task definition revision 3. The task gets a
public IP address, which stands in for a NAT gateway that would cost more than
the rest of the stack combined.

### The rollout

![The service's Tasks tab: deployment Success, one Healthy task](images/08c-ecs-service-tasks.png)

The deployment succeeded, and its one task is running and passing its health
check.

### The running task

![The running task's configuration: Fargate, 0.5 vCPU and 1 GiB, port 8080 on a public IP](images/09-ecs-task-configuration.png)

0.5 vCPU and 1 GiB on Fargate, with separate task and execution roles, serving
port 8080 on the task's public IP. That address was released when the stack
was torn down.

### The database

![The RDS instance: db.t4g.micro, encrypted, PostgreSQL 16.13, not publicly accessible](images/11-rds-instance.png)

PostgreSQL 16 on `db.t4g.micro`, encrypted and not publicly accessible. It's
the same major version that Compose and the test suite use, so the same SQL
runs in development, in CI, and in production.

### The network

![The VPC resource map: public and private subnets in two availability zones](images/12-vpc-resource-map.png)

Public subnets hold the task; private subnets hold only the database. There
are two of each because RDS needs subnets in two availability zones, even for
a single-AZ instance. There's no NAT gateway.

### The database isn't open

![The database security group's single inbound rule: PostgreSQL from the app security group](images/13-sg-db-inbound.png)

One inbound rule: PostgreSQL on port 5432, only from the app's security
group. EFS is locked down the same way, on port 2049.

### The password

![The Secrets Manager entry for the database password, value not shown](images/14-secrets-manager-overview.png)

Terraform generates the database password and stores it here. ECS injects it
into the container when the task starts, so it never appears in the
repository or the task definition.

## Terraform

### The code matches the account

![terraform plan reporting no changes](images/19-terraform-plan.png)

`terraform plan` against the live account found no differences between the
code and what was running. Nothing was set up by hand in the console.

## Live

### The storefront

![The storefront served from the task's public IP address](images/24-live-storefront.png)

The storefront, served by the Fargate task and reading from RDS. The address
in the screenshot belonged to the torn-down stack and no longer reaches this
app.
