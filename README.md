# OudhTrade Document Checklist API

Spring Boot 3.3 backend for the Document checklists API, using MySQL 8. The frontend is intentionally unchanged. API routes do not require login.

## Prerequisites

- Java 17
- Maven 3.9+
- MySQL 8 running locally

## Run locally

Create the database in the local MySQL service if it does not already exist:

```sql
CREATE DATABASE IF NOT EXISTS oudhtrade CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

Set the connection values in the ignored `.env` file. For local MySQL configured with the `root` account, use `DB_USER=root` and `DB_PASSWORD=root`. Load `.env` and start the backend:

```powershell
Set-Location oudhtrade-backend
Get-Content ..\.env | ForEach-Object {
  if ($_ -match '^\s*([^#=]+)=(.*)$') {
    Set-Item -Path "Env:$($matches[1].Trim())" -Value $matches[2].Trim()
  }
}
mvn spring-boot:run
```

Flyway creates the schema and inserts the seven starting checklists on the database's first migration. Its `flyway_schema_history` table records which migrations have been applied; it is expected and should not be deleted. Hibernate validates the schema; it does not create or alter tables.

Run the build and tests:

```powershell
mvn clean verify
```

The MySQL integration test uses Testcontainers and is skipped when Docker is unavailable.

## Environment variables

| Variable | Purpose | Default |
| --- | --- | --- |
| `DB_NAME` | MySQL database name | `oudhtrade` |
| `DB_USER` | Database user | `root` (local example only) |
| `DB_PASSWORD` | Database password | `root` (local example only) |
| `DB_HOST` | MySQL host used by the backend | `localhost` |
| `DB_PORT` | MySQL host port | `3306` |
| `SERVER_PORT` | Backend HTTP port | `8080` |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed frontend origins | `http://localhost:5173` |

Never commit `.env`.

## API examples

All routes are public; no login or token is used.

```powershell
Invoke-RestMethod -Uri http://localhost:8080/api/checklists
Invoke-RestMethod -Uri 'http://localhost:8080/api/checklists?country=India&roleCategory=Sellers&condition=Co-operative%20or%20producer%20company&region=All'
```

Save a draft, preview pending changes, and send them for approval:

```powershell
$id = '70000000-0000-0000-0000-000000000002'
Invoke-RestMethod -Method Put -Uri "http://localhost:8080/api/checklists/$id/draft" `
  -ContentType 'application/json' `
  -Body '{"documents":["GST certificate","PAN card","Trade licence","Board resolution"]}'
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/changes/preview
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/changes/send
Invoke-RestMethod -Uri http://localhost:8080/api/history
```

`GET /api/filters` returns filter options. `GET /api/checklists/{id}` returns one checklist. `DELETE /api/checklists/{id}/draft` discards an editable draft. `POST /api/checklists/{id}/approve` approves a submitted draft. Since there is no login, history uses `System` as the actor. Errors use `{"message":"..."}`. Health is available at `/actuator/health`; OpenAPI UI is at `/swagger-ui.html`.

## Add a Flyway migration

Add the next sequential SQL migration under `oudhtrade-backend/src/main/resources/db/migration`, using the naming form `V3__short_description.sql`. Do not edit an already applied migration; add a new version instead. Verify the change with `mvn clean verify`.
