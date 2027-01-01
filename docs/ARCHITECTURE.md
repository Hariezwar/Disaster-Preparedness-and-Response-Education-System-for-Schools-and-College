# System Architecture — Disaster Preparedness and Response Education System for Schools and Colleges

## 1. Overview
The **Disaster Preparedness and Response Education System for Schools and Colleges** is a full-stack, role-based web application designed to educate students, teachers, and administrators on disaster awareness, emergency response, first aid, mock drills, and institutional safety.

## 2. Technology Stack
- **Frontend**: HTML5, CSS3, Vanilla JavaScript (ES6+), Bootstrap 5.3, Chart.js 4.x, Bootstrap Icons
- **Backend**: Java 21/24, Spring Boot 3.4.x, Spring Security 6 (JWT + BCrypt), Spring Data JPA (Hibernate), Bean Validation
- **Database**: MySQL 8.0 (with H2 MySQL-compatibility mode available for zero-setup local testing)
- **Build Tool**: Apache Maven (with Maven Wrapper `mvnw` / `mvnw.cmd`)

## 3. Folder Structure
```text
├── backend/
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   └── src/main/
│       ├── java/com/dpres/
│       │   ├── config/          # Security, CORS, JWT, OpenAPI/Static config
│       │   ├── controller/      # REST API controllers
│       │   ├── dto/             # Request/Response DTOs
│       │   ├── entity/          # JPA Entities
│       │   ├── exception/       # Global exception handler
│       │   ├── repository/      # Spring Data JPA repositories
│       │   ├── security/        # JwtUtil, JwtFilter, CustomUserDetailsService
│       │   └── service/         # Business logic & data seeding
│       └── resources/
│           ├── application.properties
│           ├── application-mysql.properties
│           └── static/          # Served frontend (HTML, CSS, JS)
├── database/
│   ├── schema.sql               # Complete MySQL 8.0 DDL
│   └── seed.sql                 # Sample demonstration data
├── docs/
│   ├── ARCHITECTURE.md
│   ├── ER_DIAGRAM.md
│   ├── API_TESTING.md
│   └── ROADMAP.md
└── README.md
```

## 4. Security Architecture
- **Authentication**: Stateless JWT (`Authorization: Bearer <token>`) issued on `/api/auth/login`.
- **Password Hashing**: `BCryptPasswordEncoder` (strength 10).
- **Role-Based Access Control (RBAC)**:
  - `ROLE_STUDENT`: Learning modules, quizzes, simulations, checklists, emergency contacts, evacuation maps, AI assistant.
  - `ROLE_TEACHER`: All student capabilities + quiz/question management, mock drill scheduling & recording, student progress & assessment results.
  - `ROLE_ADMIN`: Full system access + user management, disaster content CRUD, emergency contacts CRUD, evacuation map uploads, analytics & PDF/CSV reports.
- **Input Validation**: Jakarta Bean Validation (`@NotBlank`, `@Email`, `@Size`) + parameterized JPA queries (SQL injection protection).

## 5. Core Modules
1. **User Management & Auth** (`/api/auth/**`, `/api/users/**`)
2. **Disaster Awareness & Learning** (`/api/disasters/**`)
3. **Emergency Response Guidelines** (Before / During / After structured per disaster)
4. **First-Aid Education** (`/api/first-aid/**`)
5. **Quiz & Assessment Engine** (`/api/quizzes/**`)
6. **Mock Drill Management** (`/api/drills/**`)
7. **Emergency Contacts Directory** (`/api/contacts/**`)
8. **Institutional Safety & Evacuation** (`/api/evacuation/**`)
9. **Admin Dashboard & Analytics** (`/api/analytics/**`, `/api/reports/**`)
10. **Innovative Features**: AI-Based Disaster Learning Assistant (`/api/assistant/ask`), Interactive Disaster Simulation (`/api/simulations/**`), Multilingual (English & Tamil), Gamification (Points, Badges, Streaks), Preparedness Checklist (`/api/checklists/**`).
