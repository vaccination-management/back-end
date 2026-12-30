# Vaccination Management – Backend

REST API for a vaccination center (customers, staff, vaccines, stock, schedules, registrations, medical records, feedback). Frontend is a separate Next.js app (`../vaccination-management-frontend`, http://localhost:3000).

## Stack
- Java 21, Spring Boot **4.2** (Spring 7, Hibernate 7, Jackson 3), Maven wrapper (Maven 3.9.12 — IntelliJ 2024.2 cannot import Maven 3.10)
- SQL Server (`QuanLyTiemChung`) locally, PostgreSQL (Neon) in production on AWS EC2 (`deploy/aws/`); JPA `ddl-auto: update` — no migration tool. Keep JPQL and `@ColumnDefault` portable to both (e.g. boolean default `'false'`, not `0`)
- Spring Security + OAuth2 Resource Server (HS256 JWT), springdoc 3.2.1 (Swagger), Spring Mail + Thymeleaf (HTML emails), Lombok

Boot 4 renamed starters: use `spring-boot-starter-webmvc`, `spring-boot-starter-security-oauth2-resource-server`; `@AutoConfigureMockMvc` is in `org.springframework.boot.webmvc.test.autoconfigure`.

## Commands
- Build: `./mvnw -q -DskipTests compile`
- Test all: `./mvnw test` · one class: `./mvnw test -Dtest=AuthControllerTests`
- Run: `./mvnw spring-boot:run` → http://localhost:8080/swagger-ui.html
- Tests hit the real local SQL Server and need `.env`.

## Config
- `application.yml` imports `.env` from project root (`spring.config.import: optional:file:.env[.properties]`). `.env` is gitignored; never commit or print secret values.
- Required: `DB_PASSWORD`, `JWT_SECRET` (base64, ≥32 bytes). Mail: `MAIL_USERNAME`, `MAIL_PASSWORD` (Gmail App Password), `FRONTEND_URL`.
- `.env` is read as ISO-8859-1: keep Vietnamese values in `application.yml` defaults, not in `.env`.
- Seed data: `src/main/resources/db/seed_data.sql` (all passwords `123456`, BCrypt; one account per role: `admin`, `nv.lan` y tế, `nv.minh` kho, `nv.tuan` tài chính, `nv.hoa` hỗ trợ, customers `an.nguyen`…). Run once on an empty DB after the app has created the tables, with `sqlcmd ... -f 65001`; script sets `QUOTED_IDENTIFIER ON` (needed for filtered unique indexes).
- Deploy: `deploy/aws/` (EC2 t3.micro in ap-southeast-1, Docker Compose backend + Caddy HTTPS, secrets in `deploy/aws/.env` on the server, updates with `update.sh`; guide in `deploy/aws/README.md`). `render.yaml` (Render Blueprint, free plan) is the previous host. `DB_URL` overrides the SQL Server URL built from `DB_HOST`/`DB_PORT`/`DB_NAME` (e.g. `jdbc:postgresql://<host>/<db>?sslmode=require`); `PORT` sets the server port. Render free blocks SMTP ports, so a non-empty `BREVO_API_KEY` makes `EmailService` send through the Brevo HTTPS API (sender `MAIL_FROM`) instead of SMTP. Neon free suspends the database after 5 idle minutes and locks it for the month once 100 CU-hours are used, so on Render the pool closes idle connections (`DB_MIN_IDLE=0`, `DB_IDLE_TIMEOUT=60000`), reminders are sent hourly (`REMINDER_SEND_CRON`, same minute as the no-show job), and keep-alive pings use `GET /api/v1/health`, which never touches the database. PostgreSQL seed: `db/seed_data_postgres.sql` (same data as `seed_data.sql`; keep both in sync). Running against Postgres on Windows needs `-Duser.timezone=Asia/Ho_Chi_Minh` (the JVM reports `Asia/Saigon`, which Postgres rejects).
- Data changes Hibernate can't do (renames, moves, drops) go in an idempotent script in `src/main/resources/db/` (e.g. `migration_srs_foundation.sql`), run manually after starting the app once.

## Layout (`src/main/java/vaccinationmanagement`)
- `entity/` 20 ERD tables + `RefreshToken`, `PasswordResetToken`; enums in `entity/enumeration/`
- `repository/` Spring Data JPA, one per entity
- `service/` interfaces, `service/impl/` implementations, `service/support/QuerySupport` (sort whitelist, `like` pattern, blank→null)
- `controller/` REST controllers, base path `/api/v1`
- `dto/request`, `dto/response` Java records with Bean Validation (Vietnamese messages)
- `security/` `JwtService`, `RoleNames`, `SecureTokenGenerator`
- `config/` `SecurityConfig`, `JwtConfig`, `OpenApiConfig`, `MailConfig`, properties records, `RoleDataInitializer`
- `mail/` `EmailService`, events + `AuthMailListener`; templates in `resources/templates/mail/` (`layout.html` + one file per email)
- `exception/` custom exceptions + `GlobalExceptionHandler` → `ApiErrorResponse` JSON

## Conventions
- Entities and fields use Vietnamese names (`NguoiDung.hoTen`); DB tables/columns are **snake_case declared explicitly** in `@Table`/`@Column` (`PhysicalNamingStrategyStandardImpl`, so names are used verbatim).
- PKs `Long` IDENTITY. All relations `@ManyToOne(fetch = LAZY)` unidirectional (no `@OneToMany`); `NguoiDung`/`NhanVien` ↔ `TaiKhoan` is `@OneToOne`. Use `@EntityGraph` or `JOIN FETCH` when a relation is needed.
- Lombok on entities: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder` — never `@Data`.
- Never return entities from controllers; map to response records (`XxxResponse.fromEntity`).
- Method names state the resource: `createRole`, `getAccountById`, `updateAccountStatus`, `searchAccounts` — never bare `create`/`update`/`delete`/`getById`/`search` (services, controllers, custom repository queries, private helpers).
- Paged lists: `@ParameterObject @PageableDefault(...) Pageable` → return `PageResponse<T>` (never raw `Page`); whitelist allowed sort fields in the service via `QuerySupport.validateSortFields`. Max page size 100.
- Inventory: `so_luong_ton` changes only through `/stock-receipts/import|export` (lot row locked with `PESSIMISTIC_WRITE`); receipts are never edited or deleted. Import/export require an `Idempotency-Key` header (8-64 chars `[A-Za-z0-9_-]`): stored on the receipt (`ma_yeu_cau`, filtered unique) with a SHA-256 of the request (`ma_bam_yeu_cau`); same key + same body returns the original receipt with `Idempotent-Replayed: true`, same key + different body → 409. The key check runs after the lot lock so concurrent retries replay instead of duplicating. Lot status (`TinhTrangLoKho`) and vaccine stock/`TinhTrangVacXin` are computed from unexpired, non-deleted lots, never stored. Import/export is `ADMIN`/`NV_KHO` only; `NV_TAI_CHINH` reads lots and receipts (cost reconciliation) but never moves stock.
- Vaccinations: `PATCH /registrations/{id}/complete` is the flow that consumes stock for a shot (lot locked; `maLoKho` required when the vaccine has 2+ usable lots, otherwise the only usable lot; `GET /registrations/{id}/usable-lots` lists them FEFO; XUAT receipt `maYeuCau = DANG-KY-{id}`) and writes `LichSuTiemKeDon` with the lot used (`ma_lo_kho`, for recall tracing; creating `HoSoBenhAn` if missing). Registration status changes lock the registration row; slot checks and schedule update/delete lock the schedule row. `soLuong` = shots in that session (1-5, default 1): it takes that many schedule slots, and complete takes that many doses from one lot and writes one `LichSuTiemKeDon` row per shot. Active = `CHO_XAC_NHAN`/`DA_XAC_NHAN` (`TrangThaiDangKy.activeStatuses()`); `VANG_MAT` is set by `PATCH /registrations/{id}/no-show` or hourly by `RegistrationNoShowJob` once the schedule is older than `app.registration.no-show-grace-period` (24h). Changing a schedule's time/place emails its active registrations (`RegistrationNotifier`).
- Medical records: one `HoSoBenhAn` per customer (create and `/complete` lock the `NguoiDung` row before checking). `LichSuTiemKeDon.loaiBanGhi` is `TIEM` (shot) or `KE_DON` (prescription: `thoiGianTiem` = time prescribed, `thoiGianTiemTiepTheo` required). `POST /medical-records/{id}/histories` records outside/old shots and never touches stock; rows with `ma_lo_kho` came from `/complete`, so they can't change vaccine or be deleted. Next doses = per vaccine, the latest row with `thoiGianTiemTiepTheo` unless a later `TIEM` exists.
- Reminders: staff endpoints are `ADMIN`/`NV_HO_TRO`/`NV_Y_TE`. `NhacLichTiem` email defaults to the customer's account email. Sending is synchronous (not the async mail listeners) with the reminder row locked: success → `DA_GUI` + `thoiGianDaGui`, failure → `THAT_BAI` + `loiGui`. Sent reminders can't be edited or resent (409); editing a failed one resets it to `CHO_GUI`. `VaccinationReminderJob` (`app.reminder.send-cron`, every 15 min) sends due `CHO_GUI` reminders of non-deleted customers; it is disabled in tests by `src/test/resources/config/application.yml`. Automatic reminders: the same job class runs daily (`app.reminder.auto-cron`, 07:00) and creates one `tuDong` reminder per customer whose pending dose plans fall between today and `app.reminder.auto-remind-before` (3d); each reminded plan gets `LichSuTiemKeDon.thoiGianNhacTuDong` so it is reminded once (cleared when its date or vaccine is edited). Skipped if the customer already has a reminder scheduled since 3 days ago; customers without email get a `THAT_BAI` reminder for staff to call. Email content = pending doses from `NextDosePlanner` (shared with `/vaccination-histories/me/next-doses`) with prices + last 10 shots.
- Epidemics (`ThongTinDichBenh`): read is public (`GET /epidemics`, `/epidemics/{id}` in `PUBLIC_GET_ENDPOINTS`), write is `ADMIN`/`NV_Y_TE`. `diaChi` is a free-text area, filtered by substring (`?diaChi=TP.HCM`); `thoiDiemKhaoSat` is required and not in the future; the preventing vaccine is optional and stays linked even if the vaccine is later deleted.
- Customer transactions (`GiaoDichKhachHang`, cashier = `NV_TAI_CHINH`): `gia` is the invoice total; blank on create → `giaBan × soLuong` (400 if the vaccine has no price), blank on update → kept unless vaccine/quantity changed. Blank `maHoaDon` on create → `HDKH-{year}-{id:06d}`, on update → kept; invoice numbers are unique among non-deleted rows (case-insensitive). Not linked to registrations or stock. Receipts are printed by the frontend from `GET /customer-transactions/{id}`.
- Feedback: customers submit for themselves only (no staff on-behalf). Post-vaccination feedback (`PhanHoiSauTiem`) may reference one of the customer's own `TIEM` rows (`ma_chi_tiet`); then vaccine, time, place and staff are copied from that shot and request values are ignored, and staff can filter by `maLoKho` to trace reactions per lot. Without `maChiTiet`, `maVacXin` is required. Feedback to the director (`PhanHoiCapCao`) needs a non-deleted `LoaiPhanHoi`; `GET /feedback-types` is public. Feedbacks are not edited or deleted (no update API).
- Consultations (`ThacMacTuVan`): `POST /consultations` is public (in `PUBLIC_POST_ENDPOINTS`); guests must give an email, a customer token links the question to the customer (email defaults to the account email). Staff list/answer/FAQ is `ADMIN`/`NV_HO_TRO`/`NV_Y_TE`, delete is `ADMIN`. Answering (`PATCH /{id}/answer`, also used to edit an answer) sets `thoiGianTraLoi` + staff and emails the asker after commit (`ConsultationMailListener`). Only answered questions can be FAQ (409); public `GET /consultations/faq` returns `CauHoiThuongGapResponse` (question/answer only, never email or name).
- Statistics (`/statistics`, read-only): aggregates run in SQL (`group by year/month/day`, projections in the entity repositories), then `StatisticsServiceImpl` rolls days up into `nhomTheo` NGAY/THANG/NAM periods, filling empty periods with 0 (max 400 periods → 400). Date range defaults to the first day of the current month..today, `denNgay` inclusive. Revenue = customer transactions, cost = supplier transactions; shots = non-deleted `TIEM` rows; stock uses the same rules as inventory (usable = unexpired lots of non-deleted vaccines).
- **Updates record their time.** Every entity with an update API extends `entity/AuditableEntity` (`@UpdateTimestamp thoiGianCapNhat` → `thoi_gian_cap_nhat`, set automatically on insert and every update, including soft delete; `@ColumnDefault("CURRENT_TIMESTAMP")` because Hibernate makes the column NOT NULL and SQL Server needs a default to add it to non-empty tables). Never set it by hand.
- **All deletes are soft deletes.** Deletable entities have `@Column(name = "thoi_gian_xoa") LocalDateTime thoiGianXoa` + `daXoa()`; delete = set `thoiGianXoa = now()`, never `repository.delete`. Every read/list/lookup query filters `thoiGianXoa is null` (`findActiveXxxById`, search queries); associations from other tables still load deleted rows so history stays intact. Uniqueness checks that are only app-level ignore deleted rows; DB `unique` columns stay reserved by deleted rows (return a clear 409). Block a delete with `ConflictException` only for a business reason (e.g. role still assigned), checked explicitly before deleting.
- Access rules: list `ADMIN` plus the SRS staff group(s) explicitly, e.g. `hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')` (no role hierarchy configured). The per-endpoint roles are in the agreed API checklist.
- Errors: throw `BadRequestException` (400), `UnauthorizedException` (401), `ForbiddenException` (403), `ResourceNotFoundException` (404), `ConflictException` (409). User-facing messages in Vietnamese.
- **No comments or Javadoc in code/yml.** Explain decisions in the PR/chat instead.
- Swagger: `@Tag` on controller, `@Operation(summary = "...")` per endpoint, `@SecurityRequirements` (empty) on public endpoints.

## Auth
- Roles (SRS 5.1): `ADMIN`, staff `NV_Y_TE` (y tế), `NV_KHO` (kho), `NV_TAI_CHINH` (tài chính), `NV_HO_TRO` (hỗ trợ khách hàng), and `NGUOI_DUNG` (customer); constants in `RoleNames`, created at startup by `RoleDataInitializer`. Claim `roles` → `ROLE_*`, use `@PreAuthorize("hasRole('ADMIN')")`. Current account id: `JwtService.getAccountId(jwt)` with `@AuthenticationPrincipal Jwt jwt`.
- Access token 15m; refresh token = random 32 bytes, stored as SHA-256 hash, rotated on refresh, reuse revokes all sessions.
- Public endpoints are listed in `SecurityConfig.PUBLIC_POST_ENDPOINTS` and `PUBLIC_GET_ENDPOINTS` (e.g. vaccine catalog); mark them `@SecurityRequirements` in Swagger. Everything else requires a Bearer token.
- Register returns account info only (no tokens); login returns tokens + account. Register rejects duplicate username/email/phone (409).
- Staff-created customer accounts (`POST /users/{id}/account`) get a random unknown password; the customer sets it through an emailed reset link (`PasswordResetLinkIssuer`, valid `ACCOUNT_SETUP_EXPIRATION`, default 24h) on the same `/reset-password` page.
- Admin-created employees (`POST /employees`) get the temporary password the admin typed (SRS 6.2.2); if an email is given they also receive a change-password link (same issuer and expiry). The email never contains the password.
- Password change/reset revokes all refresh tokens. Emails are sent `@Async` via `@TransactionalEventListener` (after commit); SMTP failures are only logged.

## Testing
- `@SpringBootTest @AutoConfigureMockMvc`. Use `@Transactional` on test classes so data rolls back.
- Exception: flows that send email (after-commit events never fire in a rolled-back test) — no `@Transactional`, clean up rows in `@AfterEach` with `JdbcTemplate`, mock `JavaMailSender` with `@MockitoBean`.
- Test usernames start with `junit`; don't reuse seed phone numbers/emails.

## Git workflow (mandatory)
- Never commit to or push `main`. Branch from up-to-date `main`: `feature/<name>`, `fix/<name>`, `refactor/<name>` (English, kebab-case).
- Conventional Commits in English: `feat:`, `fix:`, `refactor:`, `docs:`, `test:`, `chore:`.
- No `Co-Authored-By: Claude` / "Generated with Claude Code" lines.
- **Never commit on your own.** Leave changes uncommitted for the user to review; commit only when the user says so. Push only the work branch and only when the user says so; merging into `main` happens via GitHub PR.
- If a new branch depends on an unmerged branch, branch from it and say which PR must merge first.
