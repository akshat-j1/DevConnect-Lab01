# DevConnect — Spring Boot Lab 01

**Group A** · Developer and Project APIs using request/response DTOs, service-layer mapping, and PostgreSQL/JPA persistence.

## Local setup

Requirements: Java 17 or newer, PostgreSQL, and an available port 8080. Verified with Java 25 and PostgreSQL 17. Use the included Maven wrapper.

1. Start PostgreSQL. Connect as a local database administrator (`psql -d postgres`) and run once:

   ```sql
   CREATE ROLE devconnect_a WITH LOGIN;
   \password devconnect_a
   CREATE DATABASE devconnecta OWNER devconnect_a;
   \q
   ```

   Choose your own password at the prompt. If the user/database already exist, reuse them.

2. Create `.env.local` in the repository root with your local credentials:

   ```bash
   DB_USERNAME=devconnect_a
   DB_PASSWORD='your-local-password'
   # Optional; this is the default:
   DB_URL=jdbc:postgresql://localhost:5432/devconnecta
   ```

   This file is ignored by Git. Keep credentials out of tracked files. The runner reads shell syntax, so quote the password.

3. Run `bash scripts/run-local.sh`. Hibernate creates/updates tables; `ddl-auto=update` preserves records across restarts. Check `GET http://localhost:8080/health`. Stop with Ctrl+C and use the same command to restart.

4. Skills must exist before their IDs can be assigned. After the first startup, use another terminal to connect with `psql -h localhost -U devconnect_a -d devconnecta` and add review skills:

   ```sql
   INSERT INTO skills (name, category) VALUES ('Java', 'Language'), ('Spring Boot', 'Framework')
   RETURNING skill_id, name;
   ```

   Record the returned IDs; never assume they start at 1. Skill-management endpoints are outside this lab.

## Endpoints

Base URL: `http://localhost:8080`. Send JSON bodies with `Content-Type: application/json`.

| Method | Path | Operation |
|---|---|---|
| POST | `/api/v1/developers` | Create developer |
| GET | `/api/v1/developers` | List developers |
| GET | `/api/v1/developers/{id}` | Get developer |
| PUT | `/api/v1/developers/{id}` | Replace developer |
| PATCH | `/api/v1/developers/{id}` | Partially update developer |
| GET | `/api/v1/developers/search?skill=Java` | Search developer skills |
| POST | `/api/v1/projects` | Create project |
| GET | `/api/v1/projects` | List projects |
| GET | `/api/v1/projects/{id}` | Get project |
| PUT | `/api/v1/projects/{id}` | Replace project |
| PATCH | `/api/v1/projects/{id}` | Partially update project |
| GET | `/api/v1/projects/search?skill=Java` | Search project tech stacks |
| GET | `/api/v1/projects/developers/{id}` | Projects owned or joined by a developer |

Create returns `201`; reads/updates return `200`. Lists/searches return JSON arrays, including `[]` when empty. Unknown records or related IDs return `404`; duplicate developer email/phone or duplicate member IDs in one request return `409`. Invalid request inputs return `400`. Skill searches match a full skill name case-insensitively and do not duplicate results.

## DTO contracts

| Contract | Fields |
|---|---|
| Developer POST/PUT required | `name` (profile name), `email` (unique email), `phoneNumber` (unique international number), `bio` (profile text), `yearsOfExperience` (number, 0–60) |
| Developer POST/PUT optional | `githubUrl`, `linkedInUrl` (profile URLs), `skillIds` (existing skill IDs) |
| Developer response | `id`, `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `githubUrl`, **`linkedinUrl`** (response spelling), `skillIds`, `skills` (names), `activeProjectCount` (owned projects), `createdAt`, `updatedAt` |
| Project POST/PUT required | `projectTitle`, `description` (text), `ownerId` (existing developer ID) |
| Project POST/PUT optional | `githubUrl`, `techStackIds` (existing skill IDs), `members` (membership assignments) |
| Membership request | `developerId` (existing developer), `role` (`OWNER`, `ADMIN`, `MENTOR`, or `CONTRIBUTOR`); each developer may appear once |
| Project response | `id`, `projectTitle`, `description`, `ownerId`, `githubUrl`, `techStackIds`, `techStack` (skill names), `members` (only `developerId`, `role`, `joinedAt`), `createdAt` |

POST defaults omitted/null relationship lists to empty. PUT replaces all editable fields: required fields must be supplied; omitted/null optional URLs and lists are cleared. PATCH accepts the corresponding editable fields only: omitted fields and explicit `null` leave values unchanged; supplied lists replace existing lists, and `[]` clears them. Use PUT to clear an optional URL with `null`.

IDs and timestamps are server-controlled. Updates preserve record identity and creation time; retained memberships preserve `joinedAt`. Relationships are resolved through repositories. `ownerId` defines ownership independently of membership roles. Project titles are not unique in the starter model. Responses contain DTOs rather than recursive entity graphs.

## Verification and completion

Compilation, DTO mapping/binding, all 13 required endpoints, matching/nonmatching searches, unknown IDs, duplicate conflicts, PUT replacement, PATCH preservation/clearing, relationship rollback, and database persistence were checked using HTTP requests and PostgreSQL. Application-restart persistence was verified during the Project checks. Temporary check records were removed.

Use [API_REQUEST_CHECKLIST.md](API_REQUEST_CHECKLIST.md) as the equivalent API-client request checklist required for review. All required Developer and Project operations are implemented; no known incomplete lab work. Authentication, pagination, and global exception handling are outside the requested scope.
