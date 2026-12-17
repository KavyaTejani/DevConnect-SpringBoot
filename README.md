# DevConnect: Spring Boot Lab 01

**Name:** Kavya Tejani

**Roll No:** 25bcs10690

**Group:** A

Developer and Project REST APIs with request/response DTOs, built on Spring Boot, Spring Data JPA and PostgreSQL.

## Setup

1. Create the database and user (choose your own password):
   ```sql
   CREATE USER devconnect_a WITH PASSWORD 'your_password';
   CREATE DATABASE devconnecta OWNER devconnect_a;
   ```
2. Set the password as an environment variable:
   ```bash
   export DB_PASSWORD='your_password'        # PowerShell: $env:DB_PASSWORD='your_password'
   export DB_URL='jdbc:postgresql://localhost:5432/devconnecta'   # optional
   export DB_USERNAME='devconnect_a'                              # optional
   ```
   In IntelliJ, add `DB_PASSWORD` under Run > Edit Configurations > Environment variables.
3. Start the app: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`). It runs on port 8080.
4. After the first start, insert the skills (there is no skill endpoint):
   ```bash
   psql -h localhost -U devconnect_a -d devconnecta -f db/skills.sql
   ```

## Endpoints

| Method | Path | Purpose | Success | Errors |
|---|---|---|---|---|
| GET | `/api/v1/developers` | List developers | 200 | |
| GET | `/api/v1/developers/{id}` | One developer | 200 | 404 |
| GET | `/api/v1/developers/search?skill=Java` | Developers with a skill | 200 | 400 |
| POST | `/api/v1/developers` | Create | 201 | 400, 404 (skill), 409 |
| PUT | `/api/v1/developers/{id}` | Full update | 200 | 400, 404, 409 |
| PATCH | `/api/v1/developers/{id}` | Partial update | 200 | 404, 409 |
| GET | `/api/v1/projects` | List projects | 200 | |
| GET | `/api/v1/projects/{id}` | One project | 200 | 404 |
| GET | `/api/v1/projects/search?skill=Java` | Projects using a skill | 200 | 400 |
| GET | `/api/v1/projects/developers/{id}` | Projects a developer owns or is a member of | 200 | 404 |
| POST | `/api/v1/projects` | Create | 201 | 400, 404 (owner, skill), 409 |
| PUT | `/api/v1/projects/{id}` | Full update | 200 | 400, 404, 409 |
| PATCH | `/api/v1/projects/{id}` | Partial update | 200 | 404, 409 |
| GET | `/health`, `/api/v1/status` | Health checks | 200 | |

Lists and searches with no results return `200` with `[]`. Skill search matches the whole name, ignoring case.

A duplicate is a developer with an email or phone number already in use, or a project with the same owner and exact title as another.

## Request fields

**Developer** (POST and PUT)

| Field | Type | Required | Rules |
|---|---|---|---|
| `name` | string | yes | 2 to 100 characters |
| `email` | string | yes | valid email, unique |
| `phoneNumber` | string | yes | international format such as `+919876543210`, unique |
| `bio` | string | yes | up to 255 characters (database column limit) |
| `githubUrl`, `linkedInUrl` | string | no | valid URL |
| `yearsOfExperience` | number | yes | 0 to 60 |
| `skillIds` | number array | no | IDs from the `skills` table |

**Project** (POST and PUT)

| Field | Type | Required | Rules |
|---|---|---|---|
| `projectTitle` | string | yes | not blank, unique per owner |
| `description` | string | yes | not blank, up to 255 characters |
| `ownerId` | number | yes | existing developer |
| `githubUrl` | string | no | |
| `skillIds` | number array | no | the project's tech stack |

**PUT** replaces every field above. Optional fields that are left out are cleared.

**PATCH** takes any subset of the same fields. A field that is omitted **or explicitly `null`** is left unchanged, so PATCH cannot clear a value; `"skillIds": []` does remove all skills. PATCH values are not checked against the rules in the tables.

## Response fields

**Developer:** `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (names), `activeProjectCount` (projects owned), `createdAt`, `updatedAt`. The phone number is not returned.

**Project:** `id`, `projectTitle`, `description`, `githubUrl`, `ownerId`, `ownerName`, `skills` (names), `createdAt`.

IDs and timestamps are set by the server.

## Verification

Import `postman/DevConnect.postman_collection.json` and run the whole collection in order (Collection Runner). Set the `skillId` variable to the ID of `Java` if it is not `1`.

Tick each check after you have run it:

- [ ] Create, retrieve, list, PUT and PATCH for developers and projects
- [ ] PATCH leaves untouched fields unchanged
- [ ] Skill search with a matching and a non-matching skill
- [ ] Projects by developer ID
- [ ] Unknown ID returns 404, duplicates return 409
- [ ] Data is still there after restarting the app
- [ ] Responses have no nested or recursive entities

## Known limits

- There are no endpoints for adding skills or project members. Member projects appear only if rows exist in `project_members`.
- The collection does not cover the member case. To check it, insert a row and call `/api/v1/projects/developers/{developerId}`:
  ```sql
  INSERT INTO project_members (developer_id, project_id, role, joined_at)
  VALUES (2, 1, 'CONTRIBUTOR', now());   -- use real IDs
  ```
