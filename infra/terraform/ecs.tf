resource "aws_cloudwatch_log_group" "app" {
  name              = "/ecs/${var.project}"
  retention_in_days = 7 # the project ends Nov 9; longer retention is just cost
}

resource "aws_ecs_cluster" "main" {
  name = "${var.project}-cluster"

  setting {
    name  = "containerInsights"
    value = "disabled" # billable, and not useful at this scale
  }
}

# This definition is the starting point. Every deploy registers a new revision
# with a new image tag, so after the first merge the live revision comes from
# the workflow rather than from here. Terraform ignores the image field for
# that reason.
resource "aws_ecs_task_definition" "app" {
  family                   = var.project
  requires_compatibilities = ["FARGATE"]
  network_mode             = "awsvpc"
  cpu                      = var.task_cpu
  memory                   = var.task_memory
  execution_role_arn       = aws_iam_role.task_execution.arn
  task_role_arn            = aws_iam_role.task.arn

  runtime_platform {
    operating_system_family = "LINUX"
    cpu_architecture        = "X86_64"
  }

  # Listing photos survive here instead of in the container's ephemeral layer.
  # See efs.tf for why. Not part of container_definitions, so the
  # ignore_changes below does not cover it.
  volume {
    name = "uploads"

    efs_volume_configuration {
      file_system_id     = aws_efs_file_system.uploads.id
      transit_encryption = "ENABLED"

      authorization_config {
        access_point_id = aws_efs_access_point.uploads.id
        # Access is already restricted to the app security group and the
        # access point pins uid/gid; IAM auth would add a second failure mode
        # for no isolation this project does not already have.
        iam = "DISABLED"
      }
    }
  }

  container_definitions = jsonencode([{
    name      = "app"
    image     = "${aws_ecr_repository.app.repository_url}:bootstrap"
    essential = true

    portMappings = [{
      containerPort = var.container_port
      protocol      = "tcp"
    }]

    mountPoints = [{
      sourceVolume  = "uploads"
      containerPath = "/app/uploads"
      readOnly      = false
    }]

    # Without this ECS only knows the process is alive, and a Spring boot
    # failure would register as a successful deploy -- the workflow passes
    # wait-for-service-stability, so the check is what gives that any meaning.
    # /actuator/health/liveness reports context state only, deliberately not
    # RDS reachability: with one task and no load balancer, failing on a
    # database blip restarts the container straight back into the same blip.
    healthCheck = {
      command     = ["CMD-SHELL", "curl -fsS http://localhost:${var.container_port}/actuator/health/liveness || exit 1"]
      interval    = 30
      timeout     = 5
      retries     = 3
      startPeriod = 90 # JVM start, Hibernate schema update, then data.sql
    }

    environment = [
      {
        name  = "SPRING_DATASOURCE_URL"
        value = "jdbc:postgresql://${aws_db_instance.main.address}:5432/${var.db_name}"
      },
      {
        name  = "SPRING_DATASOURCE_USERNAME"
        value = var.db_username
      },
      # Turns off template re-parsing, SQL debug logging into CloudWatch, and
      # devtools. See src/main/resources/application-prod.properties.
      {
        name  = "SPRING_PROFILES_ACTIVE"
        value = "prod"
      },
      {
        name  = "APP_UPLOAD_DIR"
        value = "/app/uploads"
      },
    ]

    # The password is injected by the ECS agent from Secrets Manager at task
    # start. It is never in the repo, never in the task definition, and never
    # in an environment variable Terraform can print.
    secrets = [{
      name      = "SPRING_DATASOURCE_PASSWORD"
      valueFrom = aws_secretsmanager_secret.db.arn
    }]

    logConfiguration = {
      logDriver = "awslogs"
      options = {
        "awslogs-group"         = aws_cloudwatch_log_group.app.name
        "awslogs-region"        = var.region
        "awslogs-stream-prefix" = "app"
      }
    }
  }])

  lifecycle {
    ignore_changes = [container_definitions]
  }
}

resource "aws_ecs_service" "app" {
  name            = "${var.project}-service"
  cluster         = aws_ecs_cluster.main.id
  task_definition = aws_ecs_task_definition.app.arn
  desired_count   = 1
  launch_type     = "FARGATE"

  network_configuration {
    subnets          = aws_subnet.public[*].id
    security_groups  = [aws_security_group.app.id]
    assign_public_ip = true # this is what replaces a NAT Gateway
  }

  # One task, no load balancer: allow the old task to stop before the new one
  # starts, otherwise a deploy waits forever for capacity it will not get.
  deployment_minimum_healthy_percent = 0
  deployment_maximum_percent         = 100

  # Revisions come from the deploy workflow after the first apply.
  lifecycle {
    ignore_changes = [task_definition, desired_count]
  }
}
