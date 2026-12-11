# Changelog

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
