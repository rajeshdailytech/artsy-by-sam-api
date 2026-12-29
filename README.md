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

The API uses port **8087** by default, as configured in `application.properties`.

### JSON processing compatibility

The Google Apps Script service and `GoogleScriptController` use Jackson 3's `tools.jackson.databind.JsonNode`, matching Spring Boot 4's default JSON stack. Keep all application `JsonNode` imports on `tools.jackson.databind`; do not use Jackson 2's `com.fasterxml.jackson.databind.JsonNode` in controllers or services. Do not add Jackson 2's `com.fasterxml.jackson.databind.JsonNode` as a substitute: the Boot 4 `RestClient` converter cannot deserialize that Jackson 2 abstract type from its Jackson 3 response converter. Keep the JSON model type and HTTP message-conversion stack on Jackson 3.

### Spring REST client dependency

The API calls Google Apps Script using Spring Framework's `RestClient`. With Spring Boot 4, the auto-configured `RestClient.Builder` is provided by the dedicated `spring-boot-starter-restclient`; it is not supplied by `spring-boot-starter-web` alone. Keep the REST client starter in the main (runtime) dependencies, not test scope, because `GoogleAppsScriptService` injects its builder when the application starts.

### Spring MVC test dependencies

Spring Boot 4 modularizes test support by technology. In addition to `spring-boot-starter-test`, the project declares `spring-boot-starter-webmvc-test` in test scope for MockMvc and MVC test auto-configuration. The `@AutoConfigureMockMvc` import uses `org.springframework.boot.webmvc.test.autoconfigure` in Spring Boot 4.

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


## Centralized application configuration

The API is a Spring Cloud Config Client. At startup it requests configuration for `artsy-by-sam-api` from the separately deployed Config Server, which reads the private Git repository `rajeshdailytech/artsy-by-sam-config`.

### Configuration flow

```text
Private Git config repository
          |
          v
Spring Cloud Config Server (Render)
          | HTTP Basic
          v
Artsy By Sam API (Render)
          |
          v
React frontend (Vercel) -> API endpoints
```

React does not call Config Server. The Config Server is not in the normal gallery request path.

### API environment variables

Configure these in Render Dashboard -> `artsy-by-sam-api` -> Environment:

| Variable | Required | Description |
| --- | --- | --- |
| `CONFIG_SERVER_URL` | Yes for centralized config | Base URL of the deployed Config Server |
| `CONFIG_SERVER_USERNAME` | Yes for authenticated Config Server | Must match the Config Server username |
| `CONFIG_SERVER_PASSWORD` | Yes for authenticated Config Server | Must match the Config Server password |
| `CONFIG_SERVER_LABEL` | No | Git branch/tag/commit; defaults to `main` |

The Config Server itself requires `CONFIG_GIT_URI`, `CONFIG_GIT_LABEL`, `CONFIG_GIT_USERNAME`, `CONFIG_GIT_PASSWORD`, `CONFIG_SERVER_USERNAME`, and `CONFIG_SERVER_PASSWORD` in its own deployment environment. Use a fine-grained, read-only Git credential restricted to the private config repository. Keep credentials in deployment environment settings, never in Git.

### Startup and fallback behavior

The API uses `optional:configserver:${CONFIG_SERVER_URL:http://localhost:8888}`. If Config Server is unavailable, startup continues using local fallback values in `application.properties`. This avoids making gallery API availability depend on Config Server being awake or reachable. When reachable, remote configuration overrides local defaults.

The API retrieves configuration at startup. A Git change does not instantly change a running API or rebuild Caffeine caches. For this first phase, restart or redeploy the API after changing centrally managed settings. A later controlled refresh feature must rebuild the cache manager safely; simply adding `@RefreshScope` to an unrelated bean is insufficient.

### Local development

Run Config Server separately with its required environment variables, then start the API:

```bash
CONFIG_SERVER_URL=http://localhost:8888 \
CONFIG_SERVER_USERNAME=your-local-username \
CONFIG_SERVER_PASSWORD=your-local-password \
GOOGLE_SCRIPT_URL=your-apps-script-url \
mvn spring-boot:run
```

For API-only development without a local Config Server, leave `CONFIG_SERVER_URL` unset. The optional import falls back to local properties.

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

The API listens on container port **8087** and is exposed on host port **8087** by the current Compose configuration.

### 3. Configure a different port

Docker port mapping uses this format:

```text
HOST_PORT:CONTAINER_PORT
```

There are two common scenarios.

**A. Change only the host port**

If you want to expose host port 8080 while Spring Boot listens on container port 8087, update the `ports` section in `compose.yaml`:

```yaml
ports:
  - "8080:8087"
```

For a manually started container, use:

```bash
docker run -d \
  --name artsy-by-sam-api \
  -p 8087:8080 \
  --env-file .env \
  artsy-by-sam-api:1.0
```

The API is then available at `http://localhost:8080`.

**B. Change the Spring Boot port inside the container**

The current application configuration already listens on port 8087. Map host port 8087 to container port 8087:

```bash
docker run -d \
  --name artsy-by-sam-api \
  -p 8087:8087 \
  -e SERVER_PORT=8087 \
  --env-file .env \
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
curl http://localhost:8087/actuator/health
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


## Interactive API documentation (OpenAPI / Swagger UI)

The API uses SpringDoc OpenAPI to generate an OpenAPI 3 specification from the Spring MVC controllers and their annotations. Swagger UI provides an interactive page where you can inspect endpoints, view parameters and responses, and execute requests against your running API.

Start the API, then open:

- **Swagger UI:** [http://localhost:8087/swagger-ui.html](http://localhost:8087/swagger-ui.html)
- **OpenAPI JSON:** [http://localhost:8087/v3/api-docs](http://localhost:8087/v3/api-docs)
- **OpenAPI YAML:** [http://localhost:8087/v3/api-docs.yaml](http://localhost:8087/v3/api-docs.yaml)

If you use another host port, replace `8087` with that port.

### APIs documented

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | Application health |
| GET | `/api/google-script/test` | Test configured Apps Script connection |
| GET | `/api/folders` | List gallery folders |
| GET | `/api/images?folderId={folderId}` | List media in a Drive folder |
| GET | `/api/settings` | Read website settings |

The folder and settings/media response bodies are supplied by the existing Apps Script integration. Their exact JSON fields depend on the Apps Script response; the OpenAPI schema therefore documents them as generic JSON objects instead of inventing a response structure.

### Test an endpoint in Swagger UI

1. Start the API and open Swagger UI.
2. Expand an endpoint, for example **GET /api/images**.
3. Select **Try it out**.
4. Enter a real, publicly accessible Google Drive folder ID in `folderId`.
5. Select **Execute** and inspect the response code and body.

The Apps Script Web App URL must be configured through `GOOGLE_SCRIPT_URL`. Calls that depend on Apps Script will fail if this setting is empty or the upstream script is unavailable. The health endpoint does not require Google Drive configuration.

Swagger UI is intended for development/testing. Before production, restrict or disable the interactive documentation if the API should not be publicly discoverable.

## Read APIs

The following application endpoints are currently available. For interactive request testing, use Swagger UI:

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
curl http://localhost:8087/api/health
curl http://localhost:8087/api/folders
curl "http://localhost:8087/api/images?folderId=YOUR_FOLDER_ID"
curl http://localhost:8087/api/settings
```

Replace port 8087 with the selected host port when using a custom mapping. The `folderId` must be the ID of a gallery folder accessible through the configured Apps Script integration.

## Render deployment

The Spring Boot API is deployed on Render as a Docker-based web service.

### Production URL

- **API health check:** https://artsy-by-sam-api.onrender.com/api/health

The health endpoint can be used as the Render health-check path. A successful response indicates that the Spring Boot API process is running.

### Render service configuration

The repository includes a multi-stage `Dockerfile` that builds the application with Maven and runs the packaged Spring Boot JAR on Java 17.

When creating or updating the Render web service:

1. Connect the GitHub repository `rajeshdailytech/artsy-by-sam-api`.
2. Select **Docker** as the runtime/environment so Render builds from the repository's `Dockerfile`.
3. Set the service's health-check path to `/api/health`.
4. Add the required environment variable in **Render Dashboard → your web service → Environment**:

   | Variable | Value |
   |---|---|
   | `GOOGLE_SCRIPT_URL` | Your deployed Google Apps Script Web App URL ending in `/exec` |

5. Save the environment changes and deploy the latest commit.

Do not put the actual Apps Script deployment URL, credentials, or other secrets in this README or commit them to Git. Configure them only in Render's Environment settings.

### Verify the production deployment

Open the health endpoint:

```bash
curl https://artsy-by-sam-api.onrender.com/api/health
```

Expected response:

```json
{
  "application": "artsy-by-sam-api",
  "status": "UP"
}
```

If the service does not start or an endpoint that depends on Google Apps Script fails, review the service's **Logs** in the Render Dashboard and confirm that `GOOGLE_SCRIPT_URL` is configured correctly.

### Deploying future changes

By default, Render can deploy new commits pushed to the configured branch when automatic deploys are enabled. For a manual deployment, open the service in the Render Dashboard and use **Manual Deploy → Deploy latest commit**. Check the deployment logs and then verify `/api/health` after deployment.


## Code quality and test coverage (JaCoCo + SonarQube)

The project uses **JaCoCo** to collect test coverage and **SonarQube Community Build** to inspect code quality. This workflow runs locally; it does not require GitHub Actions, a cloud runner, or a public SonarQube server.

### Prerequisites

- Java 17
- Maven 3.9+
- A running SonarQube Community Build instance (for example, `http://localhost:9000`)
- A SonarQube user token with permission to analyze this project

### Generate the JaCoCo coverage report

The JaCoCo Maven plugin is configured in `pom.xml`. Run the full Maven verification lifecycle from the repository root:

```bash
mvn clean verify
```

This compiles the application, runs the tests, and creates the JaCoCo XML and HTML reports:

- **XML:** `target/site/jacoco/jacoco.xml` (imported by SonarQube)
- **HTML:** `target/site/jacoco/index.html` (open in a browser to inspect coverage by package and class)

Coverage reflects the code exercised by the tests that actually ran. If there are no tests for a class, that class will have no covered lines.

### Analyze the project with local SonarQube

1. Start your local SonarQube server and make sure it is reachable at `http://localhost:9000`.
2. In SonarQube, create or select the project with key `artsy-by-sam-api`.
3. Generate a user or project analysis token in **My Account → Security** (or the project analysis token option if available).
4. Set the token in your terminal. Do not paste the token into a command committed to Git or into this README:

```bash
export SONAR_TOKEN="YOUR_SONAR_TOKEN"
```

5. Run the Maven build, tests, coverage report, and SonarQube analysis:

```bash
mvn clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
  -Dsonar.projectKey=artsy-by-sam-api \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.token="$SONAR_TOKEN" \
  -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
```

Open the project dashboard:

`http://localhost:9000/dashboard?id=artsy-by-sam-api`

The **Coverage** measure is populated from the JaCoCo XML report. Bugs, vulnerabilities, code smells, and Quality Gate status are separate SonarQube analysis results; a successful Maven build alone does not prove that SonarQube analysis completed. Look for `ANALYSIS SUCCESSFUL` in the Maven output and verify the analysis date in the dashboard.

### Notes

- SonarQube analyzes the checked-out source code on the machine where the Maven command runs. For this local setup, the Mac and SonarQube server must be running during analysis.
- `localhost` is only reachable from the same machine (or the same network namespace). A GitHub-hosted Actions runner cannot reach a SonarQube instance running on your Mac through `http://localhost:9000`.
- JaCoCo reports coverage for code exercised by automated tests; it does not generate tests or guarantee correctness.
- Never commit SonarQube tokens, passwords, or other credentials. If a token is exposed, revoke it and generate a replacement.

## Project contribution workflow

- Keep each feature or implementation step in a focused branch and pull request.
- Update this README whenever a commit introduces or changes setup steps, configuration, APIs, architecture, or operational commands.
- Keep examples accurate to the code in the same pull request.
- Never include real secrets, credentials, or private environment files in commits.

## Current implementation notes

- The Docker image uses Java 17, matching the project's configured Java version.
- The Spring Boot default port in `application.properties` is 8087; it can be overridden with `SERVER_PORT`.
- The Docker build and runtime commands should be executed locally before treating the container workflow as verified.
- Multi-platform image publishing and automated image publishing through GitHub Actions are planned follow-up work.


### OpenAPI schema compatibility note

Dynamic JSON responses from the Apps Script integration are documented with a generic `@Schema(type = "object")` declaration. Avoid setting `additionalProperties` to a boolean in the Swagger annotation; the annotation's Java type is not boolean in the OpenAPI version used by this project.


## Production API CORS

The API allows browser-based requests to `/api/**` only from explicitly configured frontend origins. The production Vercel site is the default allowed origin:

`https://artsy-by-sam-web.vercel.app`

### Render configuration

The default is suitable for the production Vercel deployment. To override it or allow additional trusted frontend deployments, set `CORS_ALLOWED_ORIGINS` in **Render Dashboard → artsy-by-sam-api → Environment** to a comma-separated list of exact origins:

```text
CORS_ALLOWED_ORIGINS=https://artsy-by-sam-web.vercel.app,https://your-preview-domain.example
```

Use origins only (scheme + host + optional port); do not include URL paths or a trailing slash. Keep this list limited to trusted frontend deployments. The application applies this policy centrally to `/api/**`, allows standard API methods and request headers, does not allow cookies/credentialed cross-origin requests, and caches preflight results for one hour.

CORS is a browser access policy, not API authentication or authorization. Do not treat it as a substitute for protecting future administrative or write endpoints.

### Verify the production CORS response

After the Render deployment completes, run:

```bash
curl -i -X OPTIONS \
  -H "Origin: https://artsy-by-sam-web.vercel.app" \
  -H "Access-Control-Request-Method: GET" \
  https://artsy-by-sam-api.onrender.com/api/folders
```

The response should include:

```http
Access-Control-Allow-Origin: https://artsy-by-sam-web.vercel.app
Access-Control-Allow-Methods: GET,POST,PUT,PATCH,DELETE,OPTIONS
```

A normal GET can also be checked with:

```bash
curl -i \
  -H "Origin: https://artsy-by-sam-web.vercel.app" \
  https://artsy-by-sam-api.onrender.com/api/folders
```


## Gallery metadata caching

The API caches successful metadata responses from Google Apps Script in a bounded,
in-memory **Caffeine** cache. This reduces repeated upstream calls and helps avoid
Google Apps Script / Drive rate limits. Image and video bytes are not cached by the
API; the frontend continues to load the existing media URLs directly.

| Data | Cache name | Default TTL | Cache key |
|---|---|---:|---|
| Gallery folders | `galleryFolders` | 5 minutes | One shared entry |
| Folder media | `galleryImages` | 2 minutes | `folderId` |
| Website settings | `gallerySettings` | 10 minutes | One shared entry |

Only successful service results are cached. Upstream exceptions are propagated and
are not stored as successful cache entries. Concurrent requests for the same key
share the cache load to reduce duplicate Apps Script requests.

### Configure cache TTLs

The defaults are stored in the private Config Server Git repository and can also be overridden with environment variables in Render or a local environment. Values are in seconds and must be greater than zero.

| Environment variable | Default | Purpose |
|---|---:|---|
| `GALLERY_FOLDERS_CACHE_TTL_SECONDS` | `300` | Folder-list freshness window |
| `GALLERY_IMAGES_CACHE_TTL_SECONDS` | `120` | Per-folder media freshness window |
| `GALLERY_SETTINGS_CACHE_TTL_SECONDS` | `600` | Website-settings freshness window |
| `GALLERY_CACHE_MAXIMUM_SIZE` | `500` | Maximum entries in each cache |

For example, set `GALLERY_IMAGES_CACHE_TTL_SECONDS=60` to refresh folder media
more frequently. A new image added to Drive becomes visible after the relevant
folder cache expires; no frontend or backend redeployment is required.

### Operational notes

- This is an in-memory cache local to each running API instance. It is cleared when
  the instance restarts or is redeployed, and separate instances do not share entries.
- Keep one API instance for the current low-cost deployment. If the service is later
  scaled horizontally, consider a shared cache only if measured traffic requires it.
- Cache expiry is time-based, not a push notification from Google Drive. The default
  maximum delay before a new media item appears is approximately two minutes after
  the folder's cached response was created.
- The cache stores JSON metadata only, not image files, thumbnails, or media bytes.
- Cache TTLs are supplied by Config Server at API startup when reachable; local application properties remain the fallback.
- To verify behavior, request the same endpoint repeatedly and inspect upstream
  Apps Script logs; within the TTL, repeated requests should be served from memory.


## Nested Google Drive folder response contract

The `GET /api/folders` endpoint returns the JSON produced by the configured Google Apps Script `action=folders` operation without reshaping it. To support recursive folder navigation in the React frontend, Apps Script should return a flat array of folder objects using this contract:

| Field | Required | Description |
| --- | --- | --- |
| `id` | Yes | Google Drive folder ID |
| `name` | Yes | Display name |
| `parentId` | No | Immediate parent folder ID; omit or use `null` for top-level folders |

Example response:

```json
[
  { "id": "home-folder-id", "name": "Home" },
  { "id": "weddings-folder-id", "name": "Weddings", "parentId": "home-folder-id" },
  { "id": "traditional-folder-id", "name": "Traditional", "parentId": "weddings-folder-id" }
]
```

The frontend uses `parentId` to build the breadcrumb and show only immediate child folders at each navigation level. The existing `GET /api/images?folderId=...` endpoint remains responsible for listing media in the selected folder. The API does not recursively aggregate media, rename Drive folders, or infer parent relationships from folder names.

Legacy Apps Script responses containing only `id` and `name` remain valid and are treated as top-level folders. The Apps Script implementation must be updated separately to emit `parentId`; this API repository does not contain the Apps Script source.
