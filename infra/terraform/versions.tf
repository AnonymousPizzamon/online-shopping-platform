terraform {
  required_version = ">= 1.9"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.60"
    }
    random = {
      source  = "hashicorp/random"
      version = "~> 3.6"
    }
  }

  # State stays local for this project. Six people are not applying
  # concurrently — infra changes go through the R5 owner. If that changes,
  # move state to an S3 backend with DynamoDB locking.
}

provider "aws" {
  region = var.region

  default_tags {
    tags = {
      Project = "cs3773-team9-shop"
      Owner   = "R5-infra"
      Managed = "terraform"
    }
  }
}
