# ArtsyBySam API

Spring Boot backend for the ArtsyBySam website.

## Architecture
- Spring Boot: REST API and business logic.
- Google Apps Script: server-side integration with Google Drive and Google Sheets.
- Google Drive: image storage.
- Cloudflare Worker: frontend-facing gateway (planned integration).

## Local development
Requirements: Java 17+ and Maven.

```bash
mvn spring-boot:run
```

The API runs on http://localhost:8080.

## Configuration
Set the Apps Script Web App URL outside source control:

```bash
export GOOGLE_SCRIPT_URL="https://script.google.com/macros/s/YOUR_DEPLOYMENT_ID/exec"
```

In IntelliJ, add `GOOGLE_SCRIPT_URL` under the Run Configuration's **Environment variables** field.

Do not commit API tokens, passwords, or other secrets.

## Read APIs
All endpoints below call the configured Google Apps Script Web App:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Backend health check |
| GET | `/api/folders` | Lists gallery folders |
| GET | `/api/images?folderId={folderId}` | Lists images in a folder |
| GET | `/api/settings` | Reads website settings |
| GET | `/api/google-script/test` | Checks the Apps Script default GET endpoint |

## Local testing

Start the application, then run:

```bash
curl http://localhost:8080/api/health
curl http://localhost:8080/api/folders
curl "http://localhost:8080/api/images?folderId=YOUR_FOLDER_ID"
curl http://localhost:8080/api/settings
```

The `folderId` must be the ID of a gallery folder returned by `/api/folders`.
