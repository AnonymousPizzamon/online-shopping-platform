# Persistent storage for marketplace listing photos.
#
# Why this file exists: admin/FileStorageService writes uploaded photos to
# app.upload-dir on local disk, and UploadsConfig serves them back from
# /images/uploads/**. Fargate task storage is ephemeral, so without a volume
# every redeploy or task replacement deletes every photo while the Item rows
# still reference them -- the catalog fills up with broken images. The upload
# feature landed eight weeks after this infra was first written, which is how
# it came to be missing.
#
# EFS rather than S3 because S3 means rewriting FileStorageService and
# UploadsConfig; this is a mount path change and no application code.

resource "aws_efs_file_system" "uploads" {
  creation_token = "${var.project}-uploads"
  encrypted      = true

  # Photos that have not been read in 30 days cost ~1/10th as much to keep.
  lifecycle_policy {
    transition_to_ia = "AFTER_30_DAYS"
  }

  tags = { Name = "${var.project}-uploads" }
}

resource "aws_security_group" "efs" {
  name        = "${var.project}-efs"
  description = "EFS: NFS from the Fargate task only"
  vpc_id      = aws_vpc.main.id

  ingress {
    description     = "NFS from the Fargate task only"
    from_port       = 2049
    to_port         = 2049
    protocol        = "tcp"
    security_groups = [aws_security_group.app.id]
  }

  tags = { Name = "${var.project}-efs-sg" }
}

# The task runs in the public subnets, so the mount targets live there too --
# a mount target is only reachable from within its own subnet's AZ. One per
# AZ is the maximum EFS allows, and the two public subnets are in two AZs.
resource "aws_efs_mount_target" "uploads" {
  count = length(aws_subnet.public)

  file_system_id  = aws_efs_file_system.uploads.id
  subnet_id       = aws_subnet.public[count.index].id
  security_groups = [aws_security_group.efs.id]
}

# The access point forces every file to uid/gid 10001 regardless of what the
# container asks for, which is what makes the mount writable by the unroot
# 'spring' user. 10001 is pinned in the Dockerfile for exactly this reason --
# if the two numbers drift apart the app gets EACCES on its first upload.
resource "aws_efs_access_point" "uploads" {
  file_system_id = aws_efs_file_system.uploads.id

  posix_user {
    uid = 10001
    gid = 10001
  }

  root_directory {
    path = "/uploads"

    creation_info {
      owner_uid   = 10001
      owner_gid   = 10001
      permissions = "0755"
    }
  }

  tags = { Name = "${var.project}-uploads-ap" }
}
