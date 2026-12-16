# Deploy to PROD

Team 4 · FODFIN Java 2026 final project

| Part | Where | URL |
|---|---|---|
| Backend | AWS, ECS Express Mode (Fargate), HTTPS out of the box | `https://…ecs.<region>.on.aws`, shown by the workflow |
| Frontend | GitHub Pages | https://matthieums.github.io/switchfully-final-project/ |

Both deployments start **by hand** (Actions tab → *Run workflow*). Nothing deploys on a push.

## What this pull request adds

- `.github/workflows/deploy-backend.yml`: builds the Docker image, pushes it to Amazon ECR, and creates or updates the ECS Express service `fodfin-team4`. ECS gives it a public **HTTPS** URL; no domain or certificate needed.
- `.github/workflows/deploy-frontend.yml`: builds the Angular app for `/switchfully-final-project/` with the URL of the PROD backend and publishes it on GitHub Pages.
- `backend/Dockerfile` + `.dockerignore`: a self-contained image of the Spring Boot app.
- `WebSecurityConfig.corsConfigurationSource()` reads the allowed origins from `app.cors.allowed-origins` (default still `http://localhost:4200`).
- `auth.service.ts`: the Keycloak redirect URLs use the base URL of the app (`document.baseURI`) instead of `window.location.origin`. On GitHub Pages the app lives in `/switchfully-final-project/`. Locally nothing changes.
- The services contain `http://localhost:8080` many times. The frontend workflow replaces it with `BACKEND_URL` at build time. Cleaner (later): one `environment.ts` with the URL of the API.

## One-time setup (a repository admin, about 10 minutes)

### 1. Environment `prod` with its secrets

*Settings → Environments → New environment* → name: `prod`. Then *Add environment secret* for each line:

| Secret | Required | Value |
|---|---|---|
| `AWS_ACCESS_KEY_ID` | yes | Given by your coach |
| `AWS_SECRET_ACCESS_KEY` | yes | Given by your coach |
| `AWS_SESSION_TOKEN` | only for temporary keys | Given by your coach |
| `DB_URL` | yes | JDBC URL of the PROD database |
| `DB_USERNAME` | yes | Database user |
| `DB_PASSWORD` | yes | Database password |
| `BACKEND_CLIENT_SECRET` | if used | Secret of the client `lms-backend` in the realm `endproject-team4` |

The application secrets are the same names as in your local `.env`. Use the **PROD** database: the backend runs Flyway on start-up. The database must accept connections from the internet (AWS).

Optional *variables* in the same environment:

| Variable | Default |
|---|---|
| `AWS_REGION` | `eu-west-3` (Paris) |
| `APP_CORS_ALLOWED_ORIGINS` | `https://matthieums.github.io` (the GitHub Pages origin of the frontend, used for CORS) |

### 2. GitHub Pages

*Settings → Pages → Build and deployment → Source*: **GitHub Actions**.

> This repository is private: GitHub Pages works because the owner has GitHub Pro. The published site itself is public (anyone with the URL can open it); the code stays private.

### 3. Keycloak

In realm `endproject-team4`, client `lms-frontend` (ask a Switchfully coach if you have no admin rights there), add:

| Field | Value |
|---|---|
| Valid redirect URIs | `https://matthieums.github.io/switchfully-final-project/*` |
| Valid post logout redirect URIs | `https://matthieums.github.io/switchfully-final-project/*` |
| Web origins | `https://matthieums.github.io` |

## Deploy

1. **Backend**: *Actions → Deploy backend (PROD) → Run workflow* (branch `main`). The first run takes about 10 minutes (ECS creates the load balancer and certificate). The run summary shows the URL of the backend.
2. **Once**: *Settings → Secrets and variables → Actions → Variables → New repository variable*: `BACKEND_URL` = that URL, without a trailing `/`. The URL does not change on later deployments.
3. **Frontend**: *Actions → Deploy frontend (PROD) → Run workflow*.
4. Open https://matthieums.github.io/switchfully-final-project/

Check the backend alone: `<BACKEND_URL>/v3/api-docs` must answer 200 (this is the health check of the load balancer), and `<BACKEND_URL>/swagger-ui/index.html` shows the API.

## When something goes wrong

| Symptom | Cause, fix |
|---|---|
| Workflow stops on *Secret … is missing* | Add that secret to the environment `prod` (not as a repository secret). |
| Backend deployment never becomes healthy | The app does not start or `/v3/api-docs` does not answer 200. Most often: database unreachable or wrong secret. Ask your coach for the logs (CloudWatch). |
| Browser console: *blocked by CORS policy* | `APP_CORS_ALLOWED_ORIGINS` does not match the origin `https://matthieums.github.io`. Redeploy the backend after a fix. |
| Keycloak says *Invalid parameter: redirect_uri* | Step 3 is missing. |
| Blank page or 404 on the frontend | Pages source is not *GitHub Actions*, or the repository is private on a free plan. |
| Frontend calls `localhost:8080` | The variable `BACKEND_URL` was empty when the frontend was built: set it and run the frontend workflow again. |

## MCP

The backend is also an MCP server (Spring AI, transport *Streamable HTTP*): `<BACKEND_URL>/mcp`. How to connect Claude, Copilot and other assistants is on the overview page of the FODFIN Java 2026 final projects.

## Read the logs on AWS (GitHub Codespace)

No AWS CLI on your laptop needed: this repository has a codespace with the AWS CLI and a script that shows the logs of the backend on AWS.

1. Once, a **repository admin** adds the access key of the team as **repository Codespaces secrets**: *Settings → Secrets and variables → Codespaces → New repository secret*, names `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY`. Use the same values as the secrets of the GitHub environment `prod`: GitHub never shows a saved secret again, so take them from where the team keeps the key, or ask the trainer. From then on every codespace of this repository gets them, for every team member.
2. *Code → Codespaces → Create codespace on main*. It is ready in about a minute.
3. In its terminal:

   | Command | Shows |
   |---|---|
   | `bash .devcontainer/aws-logs.sh` | the last hour, then follows new lines (`Ctrl+C` to stop) |
   | `bash .devcontainer/aws-logs.sh 30m` | the same, from 30 minutes ago (`2h`, `1d`, ...) |
   | `bash .devcontainer/aws-logs.sh errors 1d` | only lines with `ERROR` or `Exception` |
   | `bash .devcontainer/aws-logs.sh stopped` | why the last containers stopped: crash, failed health check, out of memory |

The key can only read the logs of this backend. When *Deploy backend (PROD)* rolls back, start with `stopped`, then `errors`: look for `APPLICATION FAILED TO START`. Stop the codespace when you are done (*Code → Codespaces → … → Stop*): it uses your free Codespaces hours.

## After the demos

Your coach removes all AWS resources with one script. The database and Keycloak are not on AWS and are not touched.
