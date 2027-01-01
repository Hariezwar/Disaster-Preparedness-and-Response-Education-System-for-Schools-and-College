# DPRES – Final QA, Security, Migration & Structure Report (Phase 4 & 4.1)

**Project:** Disaster Preparedness and Response Education System for Schools and Colleges (DPRES)  
**Updated:** 2026-12-24  
**Server URL:** `http://localhost:8080`

---

## 1. Project Structure
- **Frontend (`backend/src/main/resources/static/`)**:
  - `index.html`, `login.html`, `register.html`, `dashboard.html`
  - `css/styles.css` (Navy `#0B1F3A` & Teal `#0D9488` over Bootstrap 5.3)
  - `js/api.js`, `js/dashboard.js`, `js/quiz.js`
- **Backend (`backend/src/main/java/com/dpres/`)**:
  - `controller/`: `AuthController`, `UserController`, `InstitutionController`, `DisasterController`, `QuizController`, `MockDrillController`, `EmergencyAndEvacuationController`, `AnalyticsAndReportController`, `InnovationController`
  - `entity/` & `repository/`: 17 Entities, 16 Repositories
  - `security/`: `JwtUtil`, `JwtAuthenticationFilter`, `CustomUserDetailsService`, `SecurityConfig`
  - `service/`: `DataInitializer` (with non-destructive `JdbcTemplate` migration)
- **Tests (`backend/src/test/java/com/dpres/`)**:
  - `DpresIntegrationTests.java` (Spring Boot `@SpringBootTest` + `MockMvc`)
- **Database & Docs**:
  - `database/schema.sql`, `docs/ARCHITECTURE.md`, `docs/ER_DIAGRAM.md`, `docs/QA_REPORT.md`

---

## 2. Database Migration
- Added `active BOOLEAN NOT NULL DEFAULT TRUE` to `institutions` in `database/schema.sql`.
- Added non-destructive `ALTER TABLE institutions ADD COLUMN IF NOT EXISTS active BOOLEAN DEFAULT TRUE` in `DataInitializer.java` so existing H2 databases start cleanly without dropping tables or resetting data.

---

## 3. Automated Test Suite Results (`mvnw.cmd test -q`)
- **Status**: `PASSED` (Exit Code `0`, 5/5 tests passed):
  1. `publicDisastersAndFirstAidAccessible` (`200 OK`)
  2. `studentCannotAccessAdminOrTeacherEndpoints` (`403 Forbidden`)
  3. `teacherCanAccessTeacherSummaryButNotAdminInstitutions` (`200 OK` / `403 Forbidden`)
  4. `adminCanAccessInstitutionsAndReports` (`200 OK` on `/api/institutions`, `/api/analytics/summary`, `/api/reports/export/csv`, `/api/reports/export/pdf`)
  5. `aiAssistantRespondsToEarthquakeQuery` (`200 OK`)

---

## 4. Remaining Limitations
- Live MySQL 8.0 profile startup was not executed locally because MySQL Server is not installed on this machine (`application-mysql.properties` and `database/schema.sql` are ready for MySQL 8.0 deployment).
