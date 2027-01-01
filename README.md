# 🛡️ DPRES – Disaster Preparedness and Response Education System

### Building Disaster Awareness, Preparedness & Response Skills Through Digital Education

\<p align="center">   \<strong>A Role-Based Disaster Education Platform for Schools and Colleges\</strong> \</p>

\<p align="center">   \<a href="[https://disaster-preparedness-and-response-g7vu.onrender.com](https://disaster-preparedness-and-response-g7vu.onrender.com)">🌐 Live Application\</a> •   \<a href="[https://github.com/Hariezwar/Disaster-Preparedness-and-Response-Education-System-for-Schools-and-College](https://github.com/Hariezwar/Disaster-Preparedness-and-Response-Education-System-for-Schools-and-College)">💻 GitHub Repository\</a> \</p>

---

## 📌 Project Overview

The **Disaster Preparedness and Response Education System (DPRES)** is a web-based educational platform designed to improve disaster awareness and preparedness among students, teachers, and educational institutions.

The system provides structured disaster education, first-aid awareness, scenario-based assessments, mock drill management, emergency contact information, preparedness checklists, and an AI-powered learning assistant.

DPRES aims to make disaster education more accessible, interactive, and practical through a centralized digital platform.

## 🎯 Objectives

- Improve disaster awareness and preparedness among students.
- Provide reliable educational resources about different types of disasters.
- Develop practical decision-making skills through scenario-based quizzes.
- Support teachers in managing assessments and mock drills.
- Enable administrators to manage users, institutions, and educational content.
- Promote accessible learning through English and Tamil language support.

## ✨ Key Features

### 👨‍🎓 1. Student Portal

- Personalized student dashboard.
- Disaster education library covering multiple disaster categories.
- Before, during, and after disaster safety guidelines.
- First-aid educational resources.
- Scenario-based quizzes with automatic evaluation.
- Quiz history and performance tracking.
- Mock drill information.
- Emergency contact information.
- Interactive preparedness checklist.
- AI-powered disaster learning assistant.
- English and Tamil language support.

### 👩‍🏫 2. Teacher Portal

- Teacher dashboard with performance statistics.
- Create, edit, and manage quizzes.
- Configure quiz duration, difficulty, and passing percentage.
- Monitor student quiz attempts and performance.
- Track student progress.
- Schedule and manage mock drills.
- Record drill observations and participation details.

### 🛡️ 3. Administrator Portal

- Centralized administrative dashboard.
- Student, teacher, and administrator management.
- Institution management and activation controls.
- Disaster educational content management.
- Quiz and mock drill management.
- Emergency contact management.
- Student performance monitoring.
- CSV and PDF report generation.

## 🧩 Major Modules

| Module                 | Description                                     |
| ---------------------- | ----------------------------------------------- |
| Disaster Library       | Educational resources and safety guidelines     |
| First-Aid Education    | Basic first-aid awareness and guidance          |
| Quiz & Assessments     | Scenario-based assessments and evaluation       |
| Mock Drills            | Scheduling and recording preparedness drills    |
| Emergency Contacts     | Important emergency helpline information        |
| Preparedness Checklist | Track disaster preparedness activities          |
| AI Learning Assistant  | Educational disaster-related question answering |
| Analytics & Reports    | Performance monitoring and report generation    |

## 🛠️ Technology Stack

**Frontend**

- HTML5
- CSS3
- JavaScript
- Bootstrap 5.3
- Bootstrap Icons
- Chart.js

**Backend**

- Java
- Spring Boot 3.4.3
- Spring Security
- Spring Data JPA
- Hibernate
- RESTful APIs

**Database**

- H2 Database (local development)
- MySQL 8 (production database support)

**Security**

- JWT Authentication
- BCrypt Password Encryption
- Role-Based Access Control

**Build & Deployment**

- Maven
- Git and GitHub
- Render

## 🏗️ System Architecture

DPRES follows a layered architecture:

1. **Presentation Layer:** Responsive web interface for students, teachers, and administrators.
2. **Application Layer:** Spring Boot REST APIs handling application operations and business logic.
3. **Security Layer:** JWT-based authentication and role-based authorization.
4. **Data Access Layer:** Spring Data JPA and Hibernate for database operations.
5. **Database Layer:** Stores user information, educational content, assessments, drill records, and other application data.

## 📂 Project Structure

```text
DPRES/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/dpres/
│   │   │   │   ├── controller/
│   │   │   │   ├── entity/
│   │   │   │   ├── repository/
│   │   │   │   ├── service/
│   │   │   │   ├── config/
│   │   │   │   └── security/
│   │   │   │
│   │   │   └── resources/
│   │   │       ├── static/
│   │   │       │   ├── css/
│   │   │       │   ├── js/
│   │   │       │   ├── index.html
│   │   │       │   ├── login.html
│   │   │       │   ├── register.html
│   │   │       │   └── dashboard.html
│   │   │       │
│   │   │       ├── application.properties
│   │   │       └── application-prod.properties
│   │   │
│   │   └── test/
│   │
│   ├── pom.xml
│   └── mvnw
│
├── database/
│   └── schema.sql
│
├── docs/
│   ├── ARCHITECTURE.md
│   ├── ER_DIAGRAM.md
│   └── QA_REPORT.md
│
├── Dockerfile
├── Procfile
└── README.md
```

## ⚙️ Installation and Setup

### Prerequisites

- Java Development Kit (JDK 21 or compatible project version)
- Maven
- Git
- IDE such as IntelliJ IDEA, Eclipse, or Antigravity

### 1. Clone the Repository

```bash
git clone https://github.com/Hariezwar/Disaster-Preparedness-and-Response-Education-System-for-Schools-and-College.git
```

### 2. Navigate to the Project

```bash
cd Disaster-Preparedness-and-Response-Education-System-for-Schools-and-College
```

### 3. Run the Application

Navigate to the backend directory:

```bash
cd backend
```

Run the application using Maven Wrapper:

**Windows:**

```bash
mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run
```

### 4. Access the Application

```text
http://localhost:8080
```

**Note:** The default local configuration uses H2. For production MySQL deployment, configure the database connection and required environment variables.

## 🧪 Testing and Quality Assurance

The project includes integration tests using Spring Boot Test and MockMvc.

The reported test suite successfully passed **5 out of 5 integration tests**, covering:

- Public disaster education resource accessibility.
- Student access restrictions.
- Teacher authorization and administrative access restrictions.
- Administrator access to institutions and reports.
- AI learning assistant response functionality.

Additional functional verification was performed on the deployed Student, Teacher, and Administrator portals.

## 🚀 Live Deployment

**Application:** [DPRES – Live Website](https://disaster-preparedness-and-response-g7vu.onrender.com)

**Source Code:** [GitHub Repository](https://github.com/Hariezwar/Disaster-Preparedness-and-Response-Education-System-for-Schools-and-College)

The application is deployed using Render.

Production deployment requires the appropriate database configuration and secure environment variables.

## 📸 Application Screenshots

Add your actual application screenshots in the following sections to demonstrate the working interface.

### 1. Landing Page

`![DPRES Landing Page](screenshots/landing-page.png)`

### 2. Student Portal

`![Student Dashboard](screenshots/student-dashboard.png)`

### 3. Disaster Education Library

`![Disaster Library](screenshots/disaster-library.png)`

### 4. Quiz and Assessments

`![Quiz Module](screenshots/quiz-module.png)`

### 5. Teacher Portal

`![Teacher Dashboard](screenshots/teacher-dashboard.png)`

### 6. Administrator Portal

`![Admin Dashboard](screenshots/admin-dashboard.png)`

### 7. Reports and Analytics

`![Reports and Analytics](screenshots/reports-analytics.png)`

## 🔐 Security and Access Control

- Secure authentication using JWT.
- Password hashing using BCrypt.
- Role-based authorization for Student, Teacher, and Administrator.
- Protected administrative and teacher operations.
- Institution-scoped access to relevant student and academic information.

## 🌱 Future Enhancements

- Progressive Web App support for improved mobile accessibility.
- Offline access to essential disaster education resources.
- Additional regional language support.
- Expanded disaster preparedness learning resources.
- Enhanced institutional analytics and reporting.

## 🎓 Academic Project

**Project Title:** Disaster Preparedness and Response Education System for Schools and Colleges (DPRES)

**Project Type:** Full Stack Web Application

**Domain:** Disaster Management, Education Technology and Web Development

**Developed By:** Hariezwar U

**GitHub:** [Hariezwar](https://github.com/Hariezwar)

---

\<p align="center">
&#x20; \<strong>Preparedness Today, Safety Tomorrow. 🌍\</strong>
\</p>

\<p align="center">
&#x20; \<em>Empowering educational institutions through disaster awareness and digital learning.\</em>
\</p>
