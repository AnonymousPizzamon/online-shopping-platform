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
  description = "owner/repo that is allowed to assume the deploy role."
  type        = string
  default     = "Software-Engineering1-project/ShoppingWebAppTeam9"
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
