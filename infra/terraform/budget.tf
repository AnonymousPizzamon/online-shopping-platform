# A cost budget is the backstop for every other assumption in here being
# wrong. The stack is sized to cost cents an hour -- no NAT gateway, no load
# balancer, db.t4g.micro, one 0.5 vCPU task -- so spend approaching the limit
# does not mean the app got popular. It means something is running that should
# not be: a teardown that half-failed, a second apply in another region, or a
# task that outlived its service.
#
# Budgets are free for the first two, and this is the only alarm in the stack
# that still works after `terraform destroy` fails to finish.

resource "aws_budgets_budget" "monthly" {
  name         = "${var.project}-monthly"
  budget_type  = "COST"
  limit_amount = var.budget_limit
  limit_unit   = "USD"
  time_unit    = "MONTHLY"

  # Actual spend crossing 80% of the limit -- something is already wrong.
  dynamic "notification" {
    for_each = var.alert_email == "" ? [] : [1]
    content {
      comparison_operator        = "GREATER_THAN"
      threshold                  = 80
      threshold_type             = "PERCENTAGE"
      notification_type          = "ACTUAL"
      subscriber_email_addresses = [var.alert_email]
    }
  }

  # And the month forecast to finish over the limit, which arrives days
  # earlier than the one above and is the alert that actually saves money.
  dynamic "notification" {
    for_each = var.alert_email == "" ? [] : [1]
    content {
      comparison_operator        = "GREATER_THAN"
      threshold                  = 100
      threshold_type             = "PERCENTAGE"
      notification_type          = "FORECASTED"
      subscriber_email_addresses = [var.alert_email]
    }
  }
}
