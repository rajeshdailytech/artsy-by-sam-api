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

The API uses port **8080** by default.

### Configuration

Set the Apps Script Web App URL outside source control:

```bash
export GOOGLE_SCRIPT_URL="https://script.google.com/macros/s/YOUR_DEPLOYMENT_ID/exec"
```

In IntelliJ IDEA, add `GOOGLE_SCRIPT_URL` under the Run Configuration's **Environment variables** field.

To run Spring Boot on a different port, set the `SERVER_PORT` environment variable. For example:

```bash
SERVER_PORT=8087 mvn spring-boot:run
```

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

By default, the API listens on container port **8080** and is exposed on host port **8080**.

### 3. Configure a different port

Docker port mapping uses this format:

```text
HOST_PORT:CONTAINER_PORT
```

There are two common scenarios.

**A. Change only the host port**

Keep Spring Boot on its default container port 8080, but access it through host port 8087. Update the `ports` section in `compose.yaml`:

```yaml
ports:
  - "8087:8080"
```

For a manually started container, use:

```bash
docker run -d \\
  --name artsy-by-sam-api \\
  -p 8087:8080 \\
  --env-file .env \\
  artsy-by-sam-api:1.0
```

The API is then available at `http://localhost:8087`.

**B. Change the Spring Boot port inside the container**

If Spring Boot itself is configured to listen on port 8087 (for example, with `SERVER_PORT=8087`), map host port 8087 to container port 8087:

```bash
docker run -d \\
  --name artsy-by-sam-api \\
  -p 8087:8087 \\
  -e SERVER_PORT=8087 \\
  --env-file .env \\
  artsy-by-sam-api:1.0
```

For Docker Compose, add `SERVER_PORT=8087` to `.env` and change the Compose port mapping to:

```yaml
ports:
  - "8087:8087"
environment:
  GOOGLE_SCRIPT_URL: ${GOOGLE_SCRIPT_URL}
  SERVER_PORT: ${SERVER_PORT}
```

Recreate the container after changing port configuration:

```bash
docker compose down
docker compose up -d --build
```

The host port must be mapped to the port on which Spring Boot is actually listening inside the container.

### 4. Verify the container

Check container status:

```bash
docker compose ps
```

Check the application health endpoint (replace 8080 with your selected host port if needed):

```bash
curl http://localhost:8080/actuator/health
```

The expected health status is `UP` when the application has started successfully.

### 5. View application logs

```bash
docker compose logs -f artsy-by-sam-api
```

### 6. Stop the container

```bash
docker compose down
```

To rebuild after changing application code:

```bash
docker compose up -d --build
```

### 7. Build and run the image manually (optional)

Build the image:

```bash
docker build -t artsy-by-sam-api:1.0 .
```

Run it with the default port:

```bash
docker run -d \\
  --name artsy-by-sam-api \\
  -p 8080:8080 \\
  --env-file .env \\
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

Replace port 8080 with the selected host port when using a custom mapping. The `folderId` must be the ID of a gallery folder accessible through the configured Apps Script integration.

## Project contribution workflow

- Keep each feature or implementation step in a focused branch and pull request.
- Update this README whenever a commit introduces or changes setup steps, configuration, APIs, architecture, or operational commands.
- Keep examples accurate to the code in the same pull request.
- Never include real secrets, credentials, or private environment files in commits.

## Current implementation notes

- The Docker image uses Java 17, matching the project's configured Java version.
- The Spring Boot default port in `application.properties` is 8080; it can be overridden with `SERVER_PORT`.
- The Docker build and runtime commands should be executed locally before treating the container workflow as verified.
- Multi-platform image publishing and automated image publishing through GitHub Actions are planned follow-up work.
