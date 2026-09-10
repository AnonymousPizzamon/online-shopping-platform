# Postgres 16, matching compose.yaml and the Testcontainers image so the
# same SQL runs in development, tests, and here.

resource "random_password" "db" {
  length  = 24
  special = false # keeps the password safe to paste into a JDBC URL
}

resource "aws_secretsmanager_secret" "db" {
  name                    = "${var.project}/db-password"
  description             = "Master password for the shop database"
  recovery_window_in_days = 0 # allows a clean destroy/recreate during the project
}

resource "aws_secretsmanager_secret_version" "db" {
  secret_id     = aws_secretsmanager_secret.db.id
  secret_string = random_password.db.result
}

resource "aws_db_subnet_group" "main" {
  name       = "${var.project}-db-subnets"
  subnet_ids = aws_subnet.private[*].id
}

resource "aws_db_instance" "main" {
  identifier     = "${var.project}-db"
  engine         = "postgres"
  engine_version = "16"
  instance_class = var.db_instance_class

  allocated_storage     = 20
  max_allocated_storage = 50
  storage_type          = "gp3"
  storage_encrypted     = true

  db_name  = var.db_name
  username = var.db_username
  password = random_password.db.result

  db_subnet_group_name   = aws_db_subnet_group.main.name
  vpc_security_group_ids = [aws_security_group.db.id]
  publicly_accessible    = false
  multi_az               = false

  backup_retention_period = 1
  skip_final_snapshot     = true
  deletion_protection     = false
  apply_immediately       = true

  # Auto minor version upgrades during a graded demo window are not worth
  # the surprise.
  auto_minor_version_upgrade = false
}
