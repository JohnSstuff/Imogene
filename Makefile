GRADLE = ./gradlew

# Project Names (from settings.gradle)
GA_SERVICE_PROJECT = Imogene-GA-Service
GEN_SERVICE_PROJECT = Imogene-Gen-Service
EUREKA_PROJECT = imogene-eurekaserver
GATEWAY_PROJECT = imogene-gateway

# Deployment & Environment Files
K8S_MANIFEST = kubernetes-manifest.yaml
DOCKER_COMPOSE_FILE = docker-compose.yml

#---------------------------------------------------
# Core Build, Test, and Deploy Targets
#---------------------------------------------------

.PHONY: all clean test build-images deploy undeploy run-app

# Build all projects (compiles JARs)
all:
	$(GRADLE) build

# Clean all build outputs
clean:
	$(GRADLE) clean

test:
	$(GRADLE) test

run-app:
	$(GRADLE) run
# Build all Docker images using Spring Boot's bootBuildImage task
build-images: all
	@echo "--- Building Docker Images using bootBuildImage ---"
	$(GRADLE) :$(EUREKA_PROJECT):bootBuildImage
	$(GRADLE) :$(GEN_SERVICE_PROJECT):bootBuildImage
	$(GRADLE) :$(GA_SERVICE_PROJECT):bootBuildImage
	$(GRADLE) :$(GATEWAY_PROJECT):bootBuildImage
	@echo "--- Building React Frontend Image ---"
	docker build -t imogene-frontend:0.0.1-snapshot ./${FRONTEND_PROJECT}

# Apply the Kubernetes manifest to the cluster (requires images to be built first)
deploy: build-images
	@echo "--- Applying Kubernetes Manifest ($(K8S_MANIFEST)) ---"
	kubectl apply -f $(K8S_MANIFEST)

# Remove the Kubernetes deployment
undeploy:
	@echo "--- Deleting Kubernetes Resources ($(K8S_MANIFEST)) ---"
	kubectl delete -f $(K8S_MANIFEST)

#---------------------------------------------------
# Local Development Targets
#---------------------------------------------------

.PHONY: local-dev local-dev-up local-dev-down

# Build images and start all services via Docker Compose
local-dev-up: build-images
	@echo "--- Starting Docker Compose Services ---"
	docker-compose -f $(DOCKER_COMPOSE_FILE) up -d

# Stop and remove Docker Compose services
local-dev-down:
	@echo "--- Stopping Docker Compose Services ---"
	docker-compose -f $(DOCKER_COMPOSE_FILE) down

# Alias for starting services locally
local-dev: local-dev-up

#---------------------------------------------------
# Individual Service Run Targets (For Hot-Reload Local Dev)
#---------------------------------------------------

.PHONY: run-eureka run-gen run-ga run-gateway runServices

# Run the Eureka Discovery Server
run-eureka:
	$(GRADLE) :$(EUREKA_PROJECT):bootRun

# Run the Imogene Generation Service
run-gen:
	$(GRADLE) :$(GEN_SERVICE_PROJECT):bootRun

# Run the Imogene Genetic Algorithm Service
run-ga:
	$(GRADLE) :$(GA_SERVICE_PROJECT):bootRun

# Run the Imogene API Gateway
run-gateway:
	$(GRADLE) :$(GATEWAY_PROJECT):bootRun

# Alias for 'local-dev-up' or instructions
runServices: local-dev-up