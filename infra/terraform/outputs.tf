output "ecr_repository_url" {
  description = "Push target for the deploy workflow."
  value       = aws_ecr_repository.app.repository_url
}

output "github_deploy_role_arn" {
  description = "Set as the AWS_DEPLOY_ROLE repository variable in GitHub."
  value       = aws_iam_role.github_deploy.arn
}

output "ecs_cluster_name" {
  value = aws_ecs_cluster.main.name
}

output "ecs_service_name" {
  value = aws_ecs_service.app.name
}

output "db_endpoint" {
  description = "Private endpoint. Not reachable from outside the VPC."
  value       = aws_db_instance.main.address
}

output "find_app_url" {
  description = "The task gets a new public IP on every deploy; this prints the current one."
  value       = <<-EOT
    aws ecs list-tasks --cluster ${aws_ecs_cluster.main.name} --service-name ${aws_ecs_service.app.name} --query 'taskArns[0]' --output text \
      | xargs -I{} aws ecs describe-tasks --cluster ${aws_ecs_cluster.main.name} --tasks {} \
          --query 'tasks[0].attachments[0].details[?name==`networkInterfaceId`].value' --output text \
      | xargs -I{} aws ec2 describe-network-interfaces --network-interface-ids {} \
          --query 'NetworkInterfaces[0].Association.PublicIp' --output text
  EOT
}
