# ArtsyBySam API

Spring Boot backend for the ArtsyBySam website.

## Architecture
- React frontend: planned for Vercel hosting.
- Spring Boot: REST API and business logic.
- Google Apps Script: server-side integration with Google Drive and Google Sheets.
- Google Drive: image storage.

## Local development
Requirements: Java 17+ and Maven.

    mvn spring-boot:run

The API runs on http://localhost:8080.

## Configuration
Set the Apps Script Web App URL outside source control:

    export GOOGLE_SCRIPT_URL="https://script.google.com/macros/s/YOUR_DEPLOYMENT_ID/exec"

Do not commit API tokens, passwords, or other secrets.

## Initial API
- GET /api/health — backend health check.
- GET /api/google-script/test — calls the configured Apps Script Web App default GET endpoint.

The Apps Script response contract will be aligned with the existing deployment in the next integration step.