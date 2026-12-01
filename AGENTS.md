# Repository Guidelines (Java Spring Boot Backend)

## Project Structure & Module Organization

This repository (`backen/`) is the Java Spring Boot backend for 「每日菜单 / 多肉 AI」, deployed on WeChat CloudRun (微信云托管).

- Stack: Java 21, Spring Boot 3.5.16, MyBatis 3.0.5, MySQL (`mysql-connector-j` pinned to `8.0.33` for WeChat CloudRun MySQL 5.7 compatibility), Lombok, Maven (`./mvnw`).
- `src/main/java/com/tencent/wxcloudrun/`:
  - `WxCloudRunApplication.java`: application entry point.
  - `config/`: `MiniProgramIdentityFilter` (`X-WX-OPENID` extraction & `test` fallback), `ApiResponse` (`{ code, errorMsg, data }`), `ApiExceptionHandler`.
  - `controller/`: `RecipeController` (`/api/recipes`), `DailyMenuController` (`/api/menus`), legacy template `CounterController` (`/api/count`) and `IndexController`.
  - `service/`: `RecipeService`, `DailyMenuService`, `CounterService`.
  - `dao/` & `src/main/resources/mapper/`: MyBatis mappers and XML SQL definitions (`RecipesMapper`, `DailyMenusMapper`, `CountersMapper`).
  - `model/` & `dto/`: domain models (`Recipe`, `DailyMenu`, `MenuItemSnapshot`) and request/response DTOs.
  - `exception/BusinessException.java`: domain exception carrying HTTP status and user-facing message.
- `src/main/resources/`:
  - `application.yml` (defaults to `test` profile), `application-test.yml` (port `8080`, local MySQL, `local-openid`), `application-prod.yml` (port `80`, CloudRun env vars).
  - `db/migration/V2__daily_menu.sql`: schema for `recipes` and `daily_menus` (manual execution; no automatic migration runner is configured).
- `src/test/java/com/tencent/wxcloudrun/`: unit tests for controllers, services, filters, exception handling, and mapper XML.

## Build, Test, and Development Commands

- Run tests: `./mvnw test`
- Package JAR: `./mvnw clean package`
- Run locally (`test` profile, port `8080`):
  ```sh
  SPRING_PROFILES_ACTIVE=test MYSQL_USERNAME=<user> MYSQL_PASSWORD=<pass> ./mvnw spring-boot:run
  ```
- Production container build uses `Dockerfile` (`maven:3.9-eclipse-temurin-21` -> `eclipse-temurin:21-jre`, exposes port `80`).

## Coding & API Conventions

- Enforce user ownership on every query and mutation using the `openid` attribute injected by `MiniProgramIdentityFilter`; never accept `openid` from request bodies or query parameters.
- Return `ApiResponse.ok(...)` on success and throw `BusinessException(status, message)` on domain errors (`400` validation, `404` not found, `409` optimistic-lock conflict).
- Maintain optimistic locking via `revision` (recipes) and `expectedRevision` (daily menus).
- Keep `PATCH` and `POST` supported on `/{id}/status` for local Mini Program `wx.request` compatibility.
- Keep `openid` columns with `utf8mb4_bin` collation for case-sensitive OpenID matching.
- Add or update unit tests under `src/test/java/` whenever changing validation, service logic, controllers, or mapper XML.
- Keep API contracts aligned with the Mini Program frontend in `../view/`.

## Security & Configuration Tips

- Never commit real production credentials or secrets to `application-*.yml` or `settings.xml`.
- Keep `app.miniprogram.local-openid` unset in `application-prod.yml` so production always requires `X-WX-OPENID`.
