# Artsy By Sam API

Spring Boot backend for the Artsy By Sam website.

## Architecture

- **Spring Boot:** REST API and business logic.
- **Google Apps Script:** Server-side integration with Google Drive and Google Sheets.
- **Google Drive:** Image and video storage.
- **Cloudflare Worker:** Frontend-facing gateway.

## Requirements

- Java 17 or later
- Maven 3.9+
- Docker Desktop (for containerized execution)
- Docker Compose (included with current Docker Desktop versions)

## Local development (without Docker)

Run the application:

```bash
mvn spring-boot:run
```

The API runs at http://localhost:8080.

### Configuration

Set the Apps Script Web App URL outside source control:

```bash
export GOOGLE_SCRIPT_URL="https://script.google.com/macros/s/YOUR_DEPLOYMENT_ID/exec"
```

In IntelliJ IDEA, add `GOOGLE_SCRIPT_URL` under the Run Configuration's **Environment variables** field.

Do not commit API tokens, passwords, deployment secrets, or your local `.env` file.

## Docker setup

The repository includes a multi-stage `Dockerfile`, `.dockerignore`, and `compose.yaml`.

### 1. Configure environment

Create your local environment file from the example:

```bash
cp .env.example .env
```

Edit `.env` and provide your deployed Apps Script Web App URL:

```env
GOOGLE_SCRIPT_URL=https://script.google.com/macros/s/YOUR_DEPLOYMENT_ID/exec
```

Keep `.env` local. It is excluded from the Docker build context and must not be committed.

### 2. Build and start the container

From the repository root:

```bash
docker compose up -d --build
```

This builds the image and starts the API container in the background. The API is exposed on port 8080.

### 3. Verify the container

Check container status:

```bash
docker compose ps
```

Check the application health endpoint:

```bash
curl http://localhost:8080/actuator/health
```

The expected health status is `UP` when the application has started successfully.

### 4. View application logs

```bash
docker compose logs -f artsy-by-sam-api
```

### 5. Stop the container

```bash
docker compose down
```

To rebuild after changing application code:

```bash
docker compose up -d --build
```

### 6. Build and run the image manually (optional)

Build the image:

```bash
docker build -t artsy-by-sam-api:1.0 .
```

Run it:

```bash
docker run -d \
  --name artsy-by-sam-api \
  -p 8080:8080 \
  --env-file .env \
  artsy-by-sam-api:1.0
```

View logs and stop the container:

```bash
docker logs -f artsy-by-sam-api
docker stop artsy-by-sam-api
docker rm artsy-by-sam-api
```

## Read APIs

The following endpoints are currently available:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Backend health check |
| GET | `/api/folders` | Lists gallery folders |
| GET | `/api/images?folderId={folderId}` | Lists images in a folder |
| GET | `/api/settings` | Reads website settings |
| GET | `/api/google-script/test` | Checks the Apps Script default GET endpoint |

## Local API testing

Start the application locally or through Docker, then run:

```bash
curl http://localhost:8080/api/health
curl http://localhost:8080/api/folders
curl "http://localhost:8080/api/images?folderId=YOUR_FOLDER_ID"
curl http://localhost:8080/api/settings
```

The `folderId` must be the ID of a gallery folder accessible through the configured Apps Script integration.

## Project contribution workflow

- Keep each feature or implementation step in a focused branch and pull request.
- Update this README whenever a commit introduces or changes setup steps, configuration, APIs, architecture, or operational commands.
- Keep examples accurate to the code in the same pull request.
- Never include real secrets, credentials, or private environment files in commits.

## Current implementation notes

- The Docker image uses Java 17, matching the project's configured Java version.
- The Docker build and runtime commands should be executed locally before treating the container workflow as verified.
- Multi-platform image publishing and automated image publishing through GitHub Actions are planned follow-up work.
