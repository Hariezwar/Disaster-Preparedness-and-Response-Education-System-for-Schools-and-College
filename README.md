# 🛡️DPRES – Disaster Preparedness and Response Education System

### Building Disaster Awareness, Preparedness & Response Skills Through Digital Education

\<p align="center">   \*\*A Role-Based Disaster Education Platform for Schools and Colleges\*\* \</p>

\<p align="center">   🌐 \*\*[Live Application]\([https://disaster-preparedness-and-response-g7vu.onrender.com)\*\*](https://disaster-preparedness-and-response-g7vu.onrender.com\)**)     💻 \*\*[GitHub Repository]\([https://github.com/Hariezwar/Disaster-Preparedness-and-Response-Education-System-for-Schools-and-College)\*\*](https://github.com/Hariezwar/Disaster-Preparedness-and-Response-Education-System-for-Schools-and-College\)**) \</p>

---

## 📌 Project Overview

The **Disaster Preparedness and Response Education System (DPRES)** is a web-based educational platform designed to improve disaster awareness and preparedness among students, teachers, and educational institutions.

The system provides structured disaster education, first-aid awareness, scenario-based assessments, mock drill management, emergency contact information, preparedness checklists, and an AI-powered learning assistant.

DPRES aims to make disaster education more accessible, interactive, and practical through a centralized digital platform.

## 🎯 Objectives

- Improve disaster awareness and preparedness among students.
- Provide educational resources about different types of disasters.
- Develop practical decision-making skills through scenario-based quizzes.
- Support teachers in managing assessments and mock drills.
- Enable administrators to manage users, institutions, and educational content.
- Promote accessible learning through English and Tamil language support.

## ✨ Key Features

### 👨‍🎓 Student Portal

- Personalized student dashboard.
- Disaster education library with safety guidelines.
- Before, during, and after disaster instructions.
- First-aid educational resources.
- Scenario-based quizzes with automatic evaluation.
- Quiz history and performance tracking.
- Mock drill information.
- Emergency contact information.
- Preparedness checklist.
- AI-powered disaster learning assistant.
- English and Tamil language support.

### 👩‍🏫 Teacher Portal

- Teacher dashboard with performance statistics.
- Create, edit, and manage quizzes.
- Configure quiz duration, difficulty, and passing percentage.
- Monitor student quiz attempts and performance.
- Track student progress.
- Schedule and manage mock drills.
- Record drill observations and participation details.

### 🛡️ Administrator Portal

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
| AI Learning Assistant  | Disaster-related educational question answering |
| Analytics & Reports    | Performance monitoring and report generation    |

## 🛠️ Technology Stack

| Category           | Technologies                   |
| ------------------ | ------------------------------ |
| Frontend           | HTML5, CSS3, JavaScript        |
| UI Framework       | Bootstrap 5.3, Bootstrap Icons |
| Data Visualization | Chart.js                       |
| Backend            | Java, Spring Boot 3.4.3        |
| Security           | Spring Security, JWT, BCrypt   |
| ORM                | Spring Data JPA, Hibernate     |
| Database           | H2, MySQL 8 support            |
| Build Tool         | Maven                          |
| Version Control    | Git, GitHub                    |
| Deployment         | Render                         |

## 🏗️ System Architecture

DPRES follows a layered architecture:

1. **Presentation Layer:** Responsive web interface for students, teachers, and administrators.
2. **Application Layer:** Spring Boot REST APIs handling business logic.
3. **Security Layer:** JWT authentication and role-based authorization.
4. **Data Access Layer:** Spring Data JPA and Hibernate.
5. **Database Layer:** Stores user information, educational content, assessments, and drill records.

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
│   │   │       ├── application.properties
│   │   │       └── application-prod.properties
│   │   └── test/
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
- An IDE such as IntelliJ IDEA, Eclipse, or Antigravity

### 1. Clone the Repository

```bash
git clone https://github.com/Hariezwar/Disaster-Preparedness-and-Response-Education-System-for-Schools-and-College.git
```

### 2. Navigate to the Project

```bash
cd Disaster-Preparedness-and-Response-Education-System-for-Schools-and-College
```

### 3. Navigate to Backend

```bash
cd backend
```

### 4. Run the Application

**Windows:**

```bash
mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run
```

### 5. Access the Application

Open your browser:

`http://localhost:8080`

*Note: The default local configuration uses H2. Production database configuration depends on the deployment environment.*

## 🧪 Testing and Quality Assurance

The project includes integration tests using Spring Boot Test and MockMvc.

**Reported test results: 5/5 tests passed.**

Testing covered:

- Public disaster education resource accessibility.
- Student access restrictions.
- Teacher authorization and administrative access restrictions.
- Administrator access to institutions and reports.
- AI learning assistant response functionality.

The deployed Student, Teacher, and Administrator portals were also functionally verified.

## 🚀 Live Deployment

\<details>
&#x20; \<summary>\<strong>Access the live DPRES application\</strong>\</summary>

**Live Website:**
[https://disaster-preparedness-and-response-g7vu.onrender.com](https://disaster-preparedness-and-response-g7vu.onrender.com)

**GitHub Repository:**
[https://github.com/Hariezwar/Disaster-Preparedness-and-Response-Education-System-for-Schools-and-College](https://github.com/Hariezwar/Disaster-Preparedness-and-Response-Education-System-for-Schools-and-College)

The application is deployed using Render.

\</details>

## 📸 Application Screenshots

### 1. Landing Page



### 2. Student Dashboard



### 3. Disaster Education Library



### 4. Quiz and Assessments



### 5. Teacher Dashboard



### 6. Administrator Dashboard



### 7. Reports and Analytics



## 🔐 Security and Access Control

- JWT-based authentication.
- Password hashing using BCrypt.
- Role-based authorization for Student, Teacher, and Administrator.
- Protected administrative and teacher operations.
- Institution-scoped access to relevant student and academic information.

## 🌱 Future Enhancements

- Progressive Web App support.
- Offline access to essential disaster education resources.
- Additional regional language support.
- Expanded disaster preparedness learning resources.
- Enhanced institutional analytics and reporting.

## 🎓 Academic Project

| Details              | Information                                                                  |
| -------------------- | ---------------------------------------------------------------------------- |
| Project Title        | Disaster Preparedness and Response Education System for Schools and Colleges |
| Project Abbreviation | DPRES                                                                        |
| Project Type         | Full Stack Web Application                                                   |
| Domain               | Disaster Management and Educational Technology                               |
| Developed By         | Hariezwar U                                                                  |
| GitHub               | [Hariezwar](https://github.com/Hariezwar)                                    |

---

\<p align="center">

### 🌍 Preparedness Today, Safety Tomorrow.

*Empowering educational institutions through disaster awareness and digital learning.*

\</p>
