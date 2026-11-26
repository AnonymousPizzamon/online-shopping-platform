variable "region" {
  description = "AWS region. us-east-2 is cheap and close to San Antonio."
  type        = string
  default     = "us-east-2"
}

variable "project" {
  description = "Name prefix for every resource."
  type        = string
  default     = "team9shop"
}

variable "github_repo" {
  # This repo has GitHub's immutable subject claims turned on, so the OIDC
  # token's sub is NOT plain owner/repo -- each name carries its numeric id:
  #   repo:<org>@<org_id>/<repo>@<repo_id>:ref:refs/heads/main
  # The ids are what make the claim immutable: renaming the org or the repo
  # cannot silently hand this role to a different one. A plain owner/repo
  # value here fails with "Not authorized to perform sts:AssumeRoleWithWebIdentity".
  # Check the live value with:
  #   gh api repos/<owner>/<repo>/actions/oidc/customization/sub
  description = "owner@org_id/repo@repo_id that is allowed to assume the deploy role."
  type        = string
  default     = "Software-Engineering1-project@323814001/ShoppingWebAppTeam9@1357783900"
}

variable "container_port" {
  description = "Port the Spring Boot app listens on."
  type        = number
  default     = 8080
}

variable "task_cpu" {
  description = "Fargate CPU units. 256 = 0.25 vCPU, the cheapest option."
  type        = number
  default     = 512
}

variable "task_memory" {
  description = "Fargate memory in MiB. JVM plus Spring needs more than 512."
  type        = number
  default     = 1024
}

variable "db_instance_class" {
  description = "RDS instance size."
  type        = string
  default     = "db.t4g.micro"
}

variable "db_name" {
  type    = string
  default = "shopdb"
}

variable "db_username" {
  type    = string
  default = "shop"
}

variable "budget_limit" {
  description = "Monthly USD ceiling before the budget alarm fires. The stack's steady state is under a dollar a month when torn down between demos."
  type        = string
  default     = "5"
}

variable "alert_email" {
  # Deliberately empty: a personal address does not belong in a repo six
  # people can read. Set it in terraform.tfvars, which .gitignore excludes.
  # With no address the budget is still created and visible in the console,
  # it just cannot email anyone.
  description = "Address the budget alarm notifies. Empty disables the notifications."
  type        = string
  default     = ""
}
