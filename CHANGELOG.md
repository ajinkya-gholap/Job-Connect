# Changelog

## 2026-12-16

### Added
- `POST /api/v1/auth/login` endpoint. It returns a `LoginResponse` with a JWT access token, the token type (`Bearer`), its lifetime in seconds and the user's details.
- `GET /api/v1/users/me` endpoint (`UserController`, `UserService`) that returns the logged-in user. It requires a valid token.
- `JwtService` creates access tokens signed with HS256. Each token holds the user ID, role, issuer, and issue and expiry times.
- `JwtConfig` sets up the JWT encoder and decoder. The decoder checks the signature, expiry and issuer, and the `role` claim becomes a `ROLE_` authority.
- `JwtProperties` reads the `app.jwt` settings from `application.yml`: `secret` (from `JWT_SECRET` in `.env`), `issuer` (`jobconnect`) and `access-token-minutes` (15). The app won't start if the secret is missing or shorter than 32 characters.
- `GlobalExceptionHandler` handles two more errors:
  - `401` when login fails (`InvalidCredentialsException`). Unknown email, wrong password and disabled account all get the same message.
  - `404` when the user doesn't exist or is disabled (`UserNotFoundException`)
- Dependency `spring-boot-starter-security-oauth2-resource-server`.
- Unit tests: `JwtServiceTest` checks the token's claims and lifetime, and that tokens with the wrong secret or issuer are rejected. `AuthServiceTest` now also covers successful login, wrong password, unknown email and disabled account.

### Changed
- `SecurityConfig` now accepts JWT bearer tokens. Protected routes return `401` when the token is missing or invalid.
- `AuthService` checks a dummy password hash when the email is unknown, so response times don't reveal which emails are registered.

## 2026-12-14

### Added
- `POST /api/v1/auth/register` endpoint (`AuthController`). It returns `201 Created` with a `UserResponse` (id, full name, email, phone, role and `createdAt`). The response never includes the password.
- `RegisterRequest` with validation: full name required (max 100 characters), valid email (max 255), optional phone (7-20 digits, `+`, `-` or spaces), password of 8-72 characters containing a letter and a digit, and a required role.
- `RegistrationRole` enum with `CANDIDATE` and `RECRUITER`, so users can't register themselves as `ADMIN`.
- `AuthService` trims and lowercases the email, rejects duplicates, and hashes the password with BCrypt. If two requests with the same email arrive at once, the database's unique key rejects the second one and it gets the same duplicate-email error.
- `SecurityConfig`: stateless sessions with CSRF disabled. `/api/v1/auth/**`, `/api/v1/system/**`, `/actuator/health` and `/actuator/info` are public, and every other route requires authentication. Also defines the BCrypt `PasswordEncoder` bean.
- `GlobalExceptionHandler` returns errors as `application/problem+json`:
  - `400` with an `errors` map of field messages when validation fails
  - `409` when the email is already registered (`EmailAlreadyExistsException`)
  - `500` with a generic message for unexpected errors, which are logged
- Dependency `spring-boot-starter-security`.
- Unit tests `AuthServiceTest`: one checks that a new user is saved with a hashed password and normalized email, the other that a duplicate email is rejected without saving.

## 2026-12-11

### Added
- `User` JPA entity mapped to the `users` table: full name, unique email, phone, password hash, role, enabled flag, and `createdAt`/`updatedAt` timestamps set in `@PrePersist`/`@PreUpdate`.
- `Role` enum with `CANDIDATE`, `RECRUITER` and `ADMIN`, stored as a string.
- `UserRepository` with `findByEmail` and `existsByEmail`.
- Flyway database migrations (`spring-boot-starter-flyway`, `flyway-mysql`). The first migration, `V1__create_users_table.sql`, creates the `users` table with a unique email constraint and a check constraint on the role.
- `docker-compose.yml` with a MySQL 8.4 service. It reads its credentials from `.env` and has a persistent `mysql_data` volume and a healthcheck.

### Changed
- Replaced `application.properties` with `application.yml`.
- The datasource URL is now built from `DB_HOST`, `DB_PORT` and `DB_NAME`, which default to `localhost`, `3306` and `jobconnect`.
- Hibernate `ddl-auto` is set to `validate`, so the schema is managed only by Flyway. Open-in-view is disabled and the JDBC time zone is UTC.
- Actuator exposes `health` and `info`, and the health endpoint shows its components.
- `.env.example` replaces `DB_URL` with `DB_HOST`, `DB_PORT` and `DB_NAME`, and adds `DB_ROOT_PASSWORD` for the MySQL container.

## 2026-12-10

### Added
- Frontend home page (`HomePage`) that calls `GET /api/v1/system/info` and shows whether the backend is reachable, with loading, error and retry states plus a Refresh button.
- `StatusCard` component showing the app name, an `UP`/down status badge, the version and the server time.
- Frontend layers under `src/`: `services` (axios `apiClient` and `systemService`), `hooks` (`useSystemInfo`), `types` (`AppInfo`), `components`, `pages` and `styles`.
- API base URL comes from `VITE_API_BASE_URL` and falls back to `/api/v1`.
- Dependencies: `@tanstack/react-query`, `axios` and `sass` (dev).
- SCSS styling: shared design tokens (`_tokens.scss`), `global.scss` and CSS modules for each component. Inter font loaded from Google Fonts.

### Changed
- `main.tsx` wraps the app in a React Query `QueryClientProvider` (1 retry, no refetch on window focus).
- Vite dev server proxies `/api` to the Spring Boot backend at `http://localhost:8080`.
- Page title changed to `jobconnect`.

### Removed
- Vite starter template content (`App.css`, `index.css` and the demo `App.tsx` markup).

## 2026-12-09

### Added
- `GET /api/v1/system/info` endpoint returning the app name, version, status (`UP`) and current server time.
- Layered backend structure under `com.jobconnect`: `controller`, `service` and `dto` packages.
- `SystemInfoService` reads `spring.application.name` and `app.version` from `application.properties`.
- Unit test `SystemInfoServiceTest` for the system info service.

### Changed
- Moved the backend base package from `jobconnect_backend` to `com.jobconnect`.
- Added `app.version=0.1.0` to `application.properties`.
