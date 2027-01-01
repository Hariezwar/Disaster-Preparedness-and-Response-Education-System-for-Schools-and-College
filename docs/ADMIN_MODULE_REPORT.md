# DPRES – Updated Administrator Module & Project Structure Report (Phase 3 & 3.1)

**Project:** Disaster Preparedness and Response Education System for Schools and Colleges (DPRES)  
**Updated:** 2026-12-24  
**Server URL:** `http://localhost:8080`

---

## 1. Admin Module Project Structure

### Backend (`backend/src/main/java/com/dpres/`)
- **Entities**:
  - `Institution.java` – Includes `active` flag for institution activation/deactivation.
  - `User.java`, `Role.java`, `DisasterContent.java`, `DisasterCategory.java`, `Quiz.java`, `QuizAttempt.java`, `MockDrill.java`, `DrillRecord.java`, `EmergencyContact.java`.
- **Controllers**:
  - `AnalyticsAndReportController.java` – Admin KPI summary (`GET /api/analytics/summary`), CSV export (`GET /api/reports/export/csv`), PDF export (`GET /api/reports/export/pdf`).
  - `InstitutionController.java` – Institution CRUD (`GET /api/institutions`, `POST /api/institutions`, `PUT /api/institutions/{id}`, `PUT /api/institutions/{id}/toggle-status`).
  - `UserController.java` – User listing (`GET /api/users`), Admin user creation (`POST /api/users`), account activation/deactivation with self-deactivation guard (`PUT /api/users/{id}/toggle-status`), Student progress (`GET /api/users/students-progress`).
  - `DisasterController.java` – Disaster content CRUD (`POST /api/disasters`, `PUT /api/disasters/{id}`, `DELETE /api/disasters/{id}`).
  - `QuizController.java` – Full quiz management (`POST /api/quizzes`, `GET /api/quizzes/{id}/manage`, `PUT /api/quizzes/{id}`, `DELETE /api/quizzes/{id}`, `GET /api/quizzes/all-attempts`).
  - `MockDrillController.java` – Drill scheduling, status updates, and observation records (`GET/POST /api/drills`, `PUT /api/drills/{id}/status`, `GET/POST /api/drills/{id}/records`).
  - `EmergencyAndEvacuationController.java` – Emergency contact CRUD (`GET/POST/PUT/DELETE /api/contacts`).
- **Security**:
  - `SecurityConfig.java` + `JwtAuthenticationFilter.java` + `JwtUtil.java` – Stateless JWT authentication with `@PreAuthorize("hasRole('ADMIN')")` on all Admin-only endpoints.

### Frontend (`backend/src/main/resources/static/`)
- `dashboard.html` – Unified role-aware dashboard shell (`#navAdminPanel` visible for `ADMIN` and `TEACHER`).
- `js/dashboard.js`:
  - `loadOverview()` (`user.role === 'ADMIN'`): KPI cards + Chart.js bar chart + Quick Actions.
  - `loadAdminPanel()`: Export Reports (CSV/PDF), Institution Management, Student Progress Monitoring, and User Management (Create, Search, Toggle Status).
  - `loadDrills()` & `loadContacts()`: Full Admin management controls.
- `js/quiz.js`: Full Quiz Create, Edit, Delete, Search, and Category Filter controls.
