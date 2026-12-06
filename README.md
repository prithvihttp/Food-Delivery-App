# FOODORA

FOODORA is a modular-monolith food delivery platform built with Java 21, Spring Boot, PostgreSQL, and React/TypeScript.

## Current foundation

- Spring Boot backend with versioned food browsing API
- PostgreSQL schema managed by Flyway
- React/Vite customer discovery shell
- Docker Compose infrastructure for PostgreSQL, Redis, Kafka, and Elasticsearch

## Run locally

### Backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

### Frontend

```powershell
cd frontend
npm install
npm run dev
```

The frontend uses `VITE_API_URL` when provided and otherwise calls `http://localhost:8080`.

### Infrastructure

```powershell
docker compose up -d postgres redis kafka elasticsearch
```

The compose file uses project-specific names and volumes and does not remove existing Docker resources.

## API

- `GET /api/v1/foods`
- `GET /api/v1/foods/{id}`
- `GET /actuator/health`

## Verification

```powershell
cd backend
.\mvnw.cmd test

cd ..\frontend
npm test
npm run build
```

See [PROJECT_PROGRESS.md](PROJECT_PROGRESS.md) for the implementation status and remaining phases.
