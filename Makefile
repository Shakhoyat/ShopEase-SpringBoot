# ShopEase — Shortcut Commands
# Usage: make <target>
# Requires: make, Docker, Java 17+, Maven (or use ./mvnw)

.DEFAULT_GOAL := help
COMPOSE        := docker compose
MVN            := ./mvnw

# ─── Help ────────────────────────────────────────────────────────────────────

.PHONY: help
help:           ## Show this help message
	@grep -E '^[a-zA-Z_-]+:.*##' $(MAKEFILE_LIST) | \
	  awk 'BEGIN{FS=":.*##"} {printf "  \033[36m%-18s\033[0m %s\n", $$1, $$2}'

# ─── Docker (full stack) ─────────────────────────────────────────────────────

.PHONY: up
up:             ## Build images and start app + PostgreSQL (detached)
	$(COMPOSE) up --build -d
	@echo "✓ App running at http://localhost:8080"

.PHONY: run
run:            ## Build images and start app + PostgreSQL (foreground, stream logs)
	$(COMPOSE) up --build

.PHONY: down
down:           ## Stop and remove containers (keeps DB volume)
	$(COMPOSE) down

.PHONY: clean
clean:          ## Stop and remove containers AND delete database volume
	$(COMPOSE) down -v
	@echo "✓ Containers and volumes removed"

.PHONY: restart
restart: down up  ## Restart all services

.PHONY: logs
logs:           ## Follow logs for all services
	$(COMPOSE) logs -f

.PHONY: logs-app
logs-app:       ## Follow logs for the Spring Boot app only
	$(COMPOSE) logs -f app

.PHONY: logs-db
logs-db:        ## Follow logs for PostgreSQL only
	$(COMPOSE) logs -f db

.PHONY: ps
ps:             ## Show status of running containers
	$(COMPOSE) ps

# ─── Local dev (no Docker) ───────────────────────────────────────────────────

.PHONY: dev
dev:            ## Run app locally with Spring Boot DevTools (needs local Postgres)
	$(MVN) spring-boot:run

.PHONY: build
build:          ## Compile the project (skip tests)
	$(MVN) package -DskipTests -q
	@echo "✓ JAR built: target/shopease-*.jar"

# ─── Testing ─────────────────────────────────────────────────────────────────

.PHONY: test
test:           ## Run all tests (unit + integration)
	$(MVN) test

.PHONY: test-unit
test-unit:      ## Run unit tests only
	$(MVN) test -Dtest="*Test,*Tests" -DfailIfNoTests=false

.PHONY: test-it
test-it:        ## Run integration tests only
	$(MVN) test -Dtest="*IntegrationTest,*IT" -DfailIfNoTests=false

.PHONY: test-report
test-report:    ## Print last test results summary
	@grep -h "Tests run:" target/surefire-reports/*.txt 2>/dev/null | \
	  awk '{r+=$$3; f+=$$5; e+=$$7} END{printf "Tests: %d  Failures: %d  Errors: %d\n",r,f,e}' \
	  || echo "No surefire report found — run 'make test' first"

# ─── Database ────────────────────────────────────────────────────────────────

.PHONY: db-shell
db-shell:       ## Open psql shell inside the running Postgres container
	$(COMPOSE) exec db psql -U $${POSTGRES_USER:-postgres} -d $${POSTGRES_DB:-shopease}

.PHONY: db-reset
db-reset:        ## Drop DB volume and restart (full data wipe)
	$(COMPOSE) down -v
	$(COMPOSE) up --build -d
	@echo "✓ Database reset and app restarted"

# ─── Git workflow ────────────────────────────────────────────────────────────

.PHONY: push
push:           ## Stage all, commit (message via MSG=), and push current branch
	@if [ -z "$(MSG)" ]; then echo "Usage: make push MSG=\"your message\""; exit 1; fi
	git add -A
	git commit -m "$(MSG)"
	git push

.PHONY: status
status:         ## Show git branch + status
	git branch --show-current
	git status --short
