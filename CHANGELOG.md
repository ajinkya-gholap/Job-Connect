# Changelog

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
