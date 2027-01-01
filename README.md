# 🛡️ DPRES – Disaster Preparedness and Response Education System for Schools and Colleges

> A full-stack, role-based digital educational platform built with **Java, Spring Boot, Spring Security (JWT), Spring Data JPA, MySQL / H2, Bootstrap 5.3, Chart.js, and Vanilla JavaScript** to empower schools and colleges with disaster awareness, emergency response training, timed assessments, and mock drill management.

---

## 1. Project Objectives
- Educate students, teachers, and staff on **Before, During, and After** safety protocols for natural and human-made disasters.
- Provide scenario-based timed assessments with automatic backend evaluation and permanent answer reviews.
- Enable teachers and administrators to schedule mock drills, record evacuation observations, and monitor student preparedness.
- Export institution-wide preparedness reports in **CSV** and **PDF** formats.

## 2. Key Features & Modules
- **Student Module**:
  - **Dashboard Overview**: Learning points, streak, preparedness %, Chart.js progress chart, recommended modules, upcoming drills, and achievements.
  - **Disaster Library**: 7+ disasters (Earthquake, Flood, Cyclone, Tsunami, Fire, Landslide, Chemical/Industrial) with search, category filters, English/Tamil switching, and YouTube embeds.
  - **First-Aid Education**: 5 verified first-aid guides with medical disclaimers.
  - **Quizzes & Assessments**: Category-filtered scenario quizzes, server-side countdown timer, backend scoring, and permanent answer review.
  - **Mock Drills & Emergency Contacts**: Upcoming/completed drills and click-to-call (`tel:`) verified helplines.
  - **Preparedness Checklist & AI Learning Assistant**: Persistent checklist with filters and verified NDMA/IMD Q&A chatbot.
- **Teacher Module**:
  - Teaching KPIs, Chart.js activity chart, Quiz Create/Edit/Delete, Mock Drill scheduling & observation recording, and institution-scoped Student Progress monitoring.
- **Administrator Module**:
  - Platform analytics, User management (Create, Search, Toggle Active with self-deactivation guard), Institution management, Disaster content CRUD, Emergency contact CRUD, and CSV/PDF report exports.

## 3. Technology Stack
- **Frontend**: HTML5, CSS3, Vanilla JavaScript (ES6+), Bootstrap 5.3, Bootstrap Icons, Chart.js 4.4.3
- **Backend**: Java 21/24, Spring Boot 3.4.3, Spring Security 6 (JWT + BCrypt), Spring Data JPA, OpenPDF 2.0.3
- **Database**: MySQL 8.0 (Production) / H2 MySQL-Compatibility Mode (Zero-Setup Local)

## 4. Project Folder Structure
```text
├── backend/
│   ├── pom.xml, mvnw, mvnw.cmd
│   └── src/
│       ├── main/java/com/dpres/   # config, controller, entity, exception, repository, security, service
│       ├── main/resources/        # application*.properties & static/ (HTML, CSS, JS)
│       └── test/java/com/dpres/   # DpresIntegrationTests.java
├── database/schema.sql            # MySQL 8.0 DDL
├── docs/                          # ARCHITECTURE.md, ER_DIAGRAM.md, QA_REPORT.md, etc.
├── Procfile                       # Cloud deployment entrypoint
└── README.md
```

## 5. Installation & Local Execution
### Zero-Setup Local Mode (H2)
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
Open **http://localhost:8080** in your browser.

### MySQL 8.0 Mode
1. Execute `database/schema.sql` in MySQL 8.0.
2. Run:
```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=mysql
```

## 6. Demo Credentials
| Role | Email | Password |
|---|---|---|
| **Student** | `student@dpres.edu` | `Student@123` |
| **Teacher** | `teacher@dpres.edu` | `Teacher@123` |
| **Admin** | `admin@dpres.edu` | `Admin@123` |

## 7. Testing
Run the automated Spring Boot `MockMvc` integration & security test suite:
```powershell
cd backend
.\mvnw.cmd clean test
```

## 8. Screenshots (Placeholders)
- `[Placeholder: Landing Page - Hero & Disaster Modules]`
- `[Placeholder: Student Dashboard - KPIs & Progress Chart]`
- `[Placeholder: Timed Quiz Engine & Answer Review]`
- `[Placeholder: Teacher & Admin Management Dashboards]`

## 9. Deployment Instructions
Configure environment variables (`PORT`, `DATABASE_URL`, `DB_USER`, `DB_PASS`, `JWT_SECRET`) and deploy using `Procfile` with `--spring.profiles.active=prod`.

## 10. Future Enhancements & Conclusion
- Real-time IMD/NDMA webhook alerts and multi-language expansion (Hindi, Telugu, Malayalam).
- DPRES provides a complete, database-driven disaster preparedness education platform ready for academic demonstration.
