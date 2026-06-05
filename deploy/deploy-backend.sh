#!/usr/bin/env bash
set -euo pipefail

AWS_REGION="${AWS_REGION:-us-east-1}"
AWS_ACCOUNT_ID="$(aws sts get-caller-identity --query Account --output text)"
ECR_REPO="getting-killed"

aws ecr describe-repositories --repository-names "$ECR_REPO" --region "$AWS_REGION" \
  || aws ecr create-repository --repository-name "$ECR_REPO" --region "$AWS_REGION"

(cd getting-killed && mvn -DskipTests package)
docker build -t "$ECR_REPO" getting-killed
docker tag "$ECR_REPO:latest" "$AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/$ECR_REPO:latest"
aws ecr get-login-password --region "$AWS_REGION" \
  | docker login --username AWS --password-stdin "$AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com"
docker push "$AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/$ECR_REPO:latest"

echo "Image pushed. Register deploy/ecs-task-definition.json with ECS Fargate."
