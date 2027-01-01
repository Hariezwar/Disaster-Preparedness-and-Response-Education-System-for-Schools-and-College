# DPRES – Complete Teacher Module Report (Phase 2 & 2.1)

**Project:** Disaster Preparedness and Response Education System for Schools and Colleges (DPRES)  
**Updated:** 2026-12-24  
**Server URL:** `http://localhost:8080`

---

## 1. Files Modified
- `backend/src/main/java/com/dpres/controller/AnalyticsAndReportController.java`
- `backend/src/main/java/com/dpres/controller/UserController.java`
- `backend/src/main/java/com/dpres/controller/QuizController.java`
- `backend/src/main/resources/static/js/dashboard.js`
- `backend/src/main/resources/static/js/quiz.js`

---

## 2. Teacher Features Implemented
1. **Teacher Dashboard (`loadOverview` in `dashboard.js`)**:
   - Displays 4 KPIs: **Assigned Students**, **Quizzes Created**, **Avg Student Score**, and **Upcoming Drills**.
   - Renders a **Chart.js Bar Chart** of teaching & drill activity.
   - Provides **Quick Actions** and **Recent Student Quiz Attempts**.
2. **Complete Quiz Management (`quiz.js` & `QuizController.java`)**:
   - **Create**: Scenario-based quizzes with category, duration, passing %, difficulty, and 4-option MCQs (`POST /api/quizzes`).
   - **Edit**: Edit title, description, category, difficulty, duration, passing %, and add/remove/edit questions & 4 options (`GET /api/quizzes/{id}/manage`, `PUT /api/quizzes/{id}`). Preserves historical questions if students have already attempted the quiz.
   - **Delete**: Confirmation-protected deletion (`DELETE /api/quizzes/{id}`).
   - **Search & Filter**: Live search bar + disaster category filter pills.
3. **Mock Drill Management (`loadDrills` in `dashboard.js`)**:
   - Schedule new mock drills (`POST /api/drills`).
   - Record drill observations, participant counts, evacuation times, and improvement areas (`POST /api/drills/{id}/records`).
   - View drill execution logs (`GET /api/drills/{id}/records`) and cancel scheduled drills (`PUT /api/drills/{id}/status`).
4. **Student Progress Monitoring (`loadAdminPanel` in `dashboard.js`)**:
   - Searchable student progress table (`GET /api/users/students-progress`) filtered by the teacher's institution.

---

## 3. Security & Authorization
- `GET /api/analytics/teacher-summary` & `GET /api/users/students-progress`: Secured with `@PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")` and institution-scoped student filtering.
- `GET /api/quizzes/{id}/manage`, `PUT /api/quizzes/{id}`, `DELETE /api/quizzes/{id}`: Enforces creator ownership for `TEACHER` (`ADMIN` can manage any).
- Input validation for empty titles, missing questions, invalid duration (`< 1`), and invalid passing percentage (`< 1` or `> 100`).

---

## 4. Tests Executed & Results
- `POST /api/auth/login` (`teacher@dpres.edu`) -> `200 OK`
- `GET /api/analytics/teacher-summary` -> `200 OK` (`students=1, quizzes=6, avg=33.3%`)
- `GET /api/users/students-progress` -> `200 OK` (`count=1, firstStudent=Aravindh Swaminathan`)
- `POST /api/quizzes` -> `200 OK` (`Created ID: 65`)
- `PUT /api/quizzes/65` -> `200 OK` (`Quiz updated successfully.`)
- `DELETE /api/quizzes/65` -> `200 OK` (`Quiz deleted`)
