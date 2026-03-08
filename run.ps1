<#
.SYNOPSIS
    ShopEase – shortcut runner for Windows PowerShell.
    Usage:  .\run.ps1 <command>  [options]

.DESCRIPTION
    Available commands:
      up          Build and start app + PostgreSQL in the background
      run         Build and start app + PostgreSQL in the foreground (stream logs)
      down        Stop containers (keep DB volume)
      clean       Stop containers AND delete database volume
      restart     Stop then start all services
      logs        Follow logs (all services)
      logs-app    Follow logs (Spring Boot app only)
      logs-db     Follow logs (PostgreSQL only)
      ps          Show status of running containers
      dev         Run app locally with mvnw spring-boot:run (needs local Postgres)
      build       Compile the project (skip tests)
      test        Run all tests
      test-unit   Run unit tests only
      test-it     Run integration tests only
      db-shell    Open psql inside the Postgres container
      db-reset    Wipe database volume and restart fresh
      status      Show git branch + status
      help        Show this help

.EXAMPLE
    .\run.ps1 up
    .\run.ps1 test
    .\run.ps1 logs-app
#>

param(
    [Parameter(Position=0)]
    [string]$Command = "help",

    # Optional commit message for a future 'push' command
    [string]$Msg = ""
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$COMPOSE = "docker"
$MVN     = ".\mvnw"

function Invoke-Compose {
    & $COMPOSE compose @args
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

function Invoke-Maven {
    & $MVN @args
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

switch ($Command) {

    "up" {
        Write-Host ">> Starting ShopEase (detached)..." -ForegroundColor Cyan
        Invoke-Compose up, "--build", "-d"
        Write-Host ">> App running at http://localhost:8080" -ForegroundColor Green
    }

    "run" {
        Write-Host ">> Starting ShopEase (foreground)..." -ForegroundColor Cyan
        Invoke-Compose up, "--build"
    }

    "down" {
        Write-Host ">> Stopping containers..." -ForegroundColor Yellow
        Invoke-Compose down
    }

    "clean" {
        Write-Host ">> Stopping containers and removing volumes..." -ForegroundColor Yellow
        Invoke-Compose down, "-v"
        Write-Host ">> Cleaned." -ForegroundColor Green
    }

    "restart" {
        Write-Host ">> Restarting..." -ForegroundColor Yellow
        Invoke-Compose down
        Invoke-Compose up, "--build", "-d"
        Write-Host ">> App running at http://localhost:8080" -ForegroundColor Green
    }

    "logs" {
        Invoke-Compose logs, "-f"
    }

    "logs-app" {
        Invoke-Compose logs, "-f", "app"
    }

    "logs-db" {
        Invoke-Compose logs, "-f", "db"
    }

    "ps" {
        Invoke-Compose ps
    }

    "dev" {
        Write-Host ">> Running locally (needs local PostgreSQL)..." -ForegroundColor Cyan
        Invoke-Maven spring-boot:run
    }

    "build" {
        Write-Host ">> Building JAR (skipping tests)..." -ForegroundColor Cyan
        Invoke-Maven package, "-DskipTests", "-q"
        Write-Host ">> JAR built in target/" -ForegroundColor Green
    }

    "test" {
        Write-Host ">> Running all tests..." -ForegroundColor Cyan
        Invoke-Maven test
    }

    "test-unit" {
        Write-Host ">> Running unit tests..." -ForegroundColor Cyan
        Invoke-Maven test, '-Dtest=*Test,*Tests', "-DfailIfNoTests=false"
    }

    "test-it" {
        Write-Host ">> Running integration tests..." -ForegroundColor Cyan
        Invoke-Maven test, '-Dtest=*IntegrationTest,*IT', "-DfailIfNoTests=false"
    }

    "db-shell" {
        Write-Host ">> Opening psql shell..." -ForegroundColor Cyan
        $dbUser = if ($env:POSTGRES_USER) { $env:POSTGRES_USER } else { "postgres" }
        $dbName = if ($env:POSTGRES_DB)   { $env:POSTGRES_DB   } else { "shopease" }
        Invoke-Compose exec, "db", "psql", "-U", $dbUser, "-d", $dbName
    }

    "db-reset" {
        Write-Host ">> Resetting database (all data will be lost)..." -ForegroundColor Red
        $confirm = Read-Host "Type 'yes' to confirm"
        if ($confirm -ne "yes") { Write-Host "Aborted."; exit 0 }
        Invoke-Compose down, "-v"
        Invoke-Compose up, "--build", "-d"
        Write-Host ">> Database reset. App running at http://localhost:8080" -ForegroundColor Green
    }

    "status" {
        git branch --show-current
        git status --short
    }

    default {
        Write-Host ""
        Write-Host "  ShopEase Run Script" -ForegroundColor Cyan
        Write-Host "  Usage: .\run.ps1 <command>" -ForegroundColor White
        Write-Host ""
        Write-Host "  DOCKER (full stack)"
        Write-Host "    up          Build images and start app + PostgreSQL (detached)"
        Write-Host "    run         Start in foreground (stream logs)"
        Write-Host "    down        Stop containers (keep DB data)"
        Write-Host "    clean       Stop containers AND delete DB volume"
        Write-Host "    restart     Stop then start all services"
        Write-Host "    logs        Follow logs from all services"
        Write-Host "    logs-app    Follow Spring Boot app logs"
        Write-Host "    logs-db     Follow PostgreSQL logs"
        Write-Host "    ps          Show running container status"
        Write-Host ""
        Write-Host "  LOCAL DEV (no Docker)"
        Write-Host "    dev         Run with mvnw spring-boot:run"
        Write-Host "    build       Compile JAR (skip tests)"
        Write-Host ""
        Write-Host "  TESTING"
        Write-Host "    test        Run all tests"
        Write-Host "    test-unit   Run unit tests only"
        Write-Host "    test-it     Run integration tests only"
        Write-Host ""
        Write-Host "  DATABASE"
        Write-Host "    db-shell    Open psql in the running Postgres container"
        Write-Host "    db-reset    Wipe DB volume and restart fresh"
        Write-Host ""
        Write-Host "  GIT"
        Write-Host "    status      Show current branch and changed files"
        Write-Host ""
    }
}
