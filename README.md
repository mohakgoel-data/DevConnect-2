# DevConnect

**Group:** A  
Spring Boot + JPA + PostgreSQL API for managing **Developers** and **Projects**.

## Setup & Database
- **Requirements:** Java 17, PostgreSQL 18 (`localhost:5432`)
- Create database:
  ```sql
  CREATE DATABASE devconnecta;
  ```
- Copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties` (gitignored) and set your local username/password — or set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` env vars. Never commit credentials.
- Run:
  ```powershell
  .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
  ```
  Hibernate (`ddl-auto=update`) creates all tables automatically.

## Endpoints

| Method | Path | Purpose | Status |
|---|---|---|---|
| `GET` | `/health` | Health check | `200` |
| `GET` | `/api/v1/status` | App status | `200` |
| `POST` | `/api/v1/developers` | Create developer | `201`, `400`, `409` |
| `GET` | `/api/v1/developers` | List developers (`page`, `size`, `sortBy`, `order`) | `200`, `400` |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | `200`, `404` |
| `GET` | `/api/v1/developers/search` | Search by `skill` (opt `name`, `count=10`) | `200`, `400` |
| `PUT` | `/api/v1/developers/{id}` | Full update developer | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update developer | `200`, `400`, `404`, `409` |
| `POST` | `/api/v1/projects` | Create project | `201`, `400`, `404` |
| `GET` | `/api/v1/projects` | List projects (`page`, `size`, `sortBy`, `order`) | `200`, `400` |
| `GET` | `/api/v1/projects/{id}` | Get project by ID | `200`, `404` |
| `GET` | `/api/v1/projects/search` | Search by `skill` | `200`, `400` |
| `GET` | `/api/v1/projects/developers/{id}` | Projects owned by developer ID | `200`, `404` |
| `PUT` | `/api/v1/projects/{id}` | Full update project | `200`, `400`, `404` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update project | `200`, `400`, `404` |

## Request & Response Fields

- **Developer Request (`Create` / `Update` / `Patch`):** `name`, `email` (unique), `phoneNumber` (E.164, unique), `bio`, `yearsOfExperience` (0–60), optional `githubUrl`, `linkedInUrl`, `skills` (`List<String>`).
- **Developer Response (`DeveloperResponseDTO`):** `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (`List<String>`), `activeProjectCount`, `createdAt`, `updatedAt` (`phoneNumber` and entity graphs omitted).
- **Project Request (`Create` / `Update` / `Patch`):** `projectTitle`, `description`, `ownerId`, optional `githubUrl`, `techStack` (`List<String>`).
- **Project Response (`ProjectResponseDTO`):** `id`, `projectTitle`, `description`, `githubUrl`, `owner` (`{ id, name }`), `techStack` (`List<String>`), `memberCount`, `createdAt`.
- **List Responses:** wrapped in `PageResponseDTO` (`content`, `totalElements`, `totalPages`, `page`, `size`, `first`, `last`, `empty`).
- **`PUT` vs `PATCH`:** `PUT` requires all mandatory fields and clears omitted optional fields/lists (`null` / `[]`). `PATCH` preserves omitted fields, clears optional URLs/lists on explicit `null`, and rejects explicit `null` on mandatory fields with `400`.

## Checks Performed
- Built and packaged cleanly with JDK 17 (`mvnw.cmd -o -DskipTests package`).
- Verified PostgreSQL schema creation (`developers`, `projects`, `skills`, `developer_skills`, `project_tech_stack`, `project_members`).
- Verified create, get, list, `PUT`, `PATCH` (untouched fields preserved + explicit `null` rules), matching/nonmatching skill searches, projects by developer ID, unknown IDs (`404`), and duplicate email/phone conflicts (`409`).
- Verified persistence across a full JVM restart and direct `psql` inspection, and confirmed response JSON matches DTO contracts with no recursive graphs.

## Incomplete Work
- No `DELETE` endpoints for Developers or Projects.
- No controllers/services/DTOs yet for `Skill` or `ProjectMember` (entities and repositories only).
- No automated unit/integration tests beyond the starter `contextLoads()`.
- `Project` lacks `updatedAt`, `status`, and `maxTeamSize`; `DeveloperPrimaryKey` is unused; `service.Impl` keeps uppercase `Impl`.
- Upstream commit `2d83bef` still contains an old hardcoded password in git history (removed from the working tree).
