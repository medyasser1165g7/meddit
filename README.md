# Meddit

Meddit is a Spring Boot blog and community app. Articles publish immediately, are publicly readable, and support comments and a personal saved list.

## Run from IntelliJ IDEA

1. Install a JDK 21 and open the repository's `pom.xml` as a Maven project.
2. Set the project SDK and Maven runner JRE to JDK 21 (File → Project Structure → Project SDK).
3. In `src/main/java/com/arthur/meddit/MedditApplication.java`, run `MedditApplication`.
4. Open [http://localhost:8080](http://localhost:8080). The complete UI is served by Spring from `src/main/resources/static/index.html`; no separate frontend server or build is needed.

The default database is an H2 file at `./data/meddit`, created automatically and retained across restarts. Generated database files are ignored by Git. For PostgreSQL, set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in the IntelliJ run configuration's environment variables; for example, use a PostgreSQL JDBC URL such as `jdbc:postgresql://localhost:5432/meddit`. Hibernate creates or updates the schema on startup.

## Using Meddit

Browse and search the public feed without an account. Create an account or sign in with email and password to publish, edit, or delete your stories, comment, remove your own comments, and save stories. All stories are published as soon as they are created. The UI holds credentials in page memory only; signing out or reloading clears them.

## API and authentication

Registration is the only auth endpoint: `POST /api/auth/register` with `{ "username": "...", "email": "...", "password": "..." }`. Passwords are stored as BCrypt hashes. There is no login endpoint or server-side session: authenticated API requests use stateless HTTP Basic, and the UI verifies credentials against `GET /api/me`.

Public endpoints:

- `GET /api/articles?page=0&size=10&q=search` — newest-first paginated feed; list items omit article content.
- `GET /api/articles/{id}` and `GET /api/articles/{id}/comments`.

Authenticated endpoints:

- `POST /api/articles`, `GET /api/me/articles`, `PUT /api/articles/{id}`, `DELETE /api/articles/{id}`.
- `POST /api/articles/{id}/comments`, `DELETE /api/comments/{id}`.
- `POST` / `DELETE /api/articles/{id}/save`, `GET /api/me/saved`, and `GET /api/me`.

API responses use DTOs and errors share a JSON shape with timestamp, status, error, message, and path. Validation failures return 400, unauthenticated requests 401, forbidden actions 403, missing resources 404, and duplicate registration 409.

Run the test suite from a terminal with `bash mvnw test`.
