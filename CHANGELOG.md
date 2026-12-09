# Changelog

## 2026-12-09

### Added
- `GET /api/v1/system/info` endpoint returning the app name, version, status (`UP`) and current server time.
- Layered backend structure under `com.jobconnect`: `controller`, `service` and `dto` packages.
- `SystemInfoService` reads `spring.application.name` and `app.version` from `application.properties`.
- Unit test `SystemInfoServiceTest` for the system info service.

### Changed
- Moved the backend base package from `jobconnect_backend` to `com.jobconnect`.
- Added `app.version=0.1.0` to `application.properties`.
