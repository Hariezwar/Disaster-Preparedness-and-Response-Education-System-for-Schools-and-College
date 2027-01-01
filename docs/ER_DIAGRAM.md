# Entity Relationship Diagram & Use Case Diagram

## 1. Entity Relationship Diagram (Mermaid)

```mermaid
erDiagram
    ROLES ||--o{ USERS : "assigned_to"
    INSTITUTIONS ||--o{ USERS : "belongs_to"
    USERS ||--o| STUDENT_PROFILES : "has"
    USERS ||--o| TEACHER_PROFILES : "has"
    DISASTER_CATEGORIES ||--o{ DISASTER_CONTENTS : "contains"
    DISASTER_CONTENTS ||--o{ SAFETY_GUIDELINES : "has"
    DISASTER_CONTENTS ||--o{ QUIZZES : "tests"
    QUIZZES ||--o{ QUIZ_QUESTIONS : "includes"
    QUIZ_QUESTIONS ||--o{ QUIZ_OPTIONS : "has"
    USERS ||--o{ QUIZ_ATTEMPTS : "takes"
    QUIZZES ||--o{ QUIZ_ATTEMPTS : "attempted_in"
    QUIZ_ATTEMPTS ||--o{ QUIZ_ANSWERS : "records"
    DISASTER_CONTENTS ||--o{ MOCK_DRILLS : "scenario"
    MOCK_DRILLS ||--o{ DRILL_RECORDS : "logs"
    USERS ||--o{ DRILL_PARTICIPANTS : "participates"
    MOCK_DRILLS ||--o{ DRILL_PARTICIPANTS : "includes"
    INSTITUTIONS ||--o{ EMERGENCY_CONTACTS : "maintains"
    USERS ||--o{ LEARNING_PROGRESS : "tracks"
    USERS ||--o{ ACHIEVEMENTS : "earns"
    USERS ||--o{ PREPAREDNESS_CHECKLISTS : "completes"
```

## 2. Use Case Diagram (Mermaid)

```mermaid
flowchart LR
    Student((Student))
    Teacher((Teacher))
    Admin((Administrator))

    subgraph Platform["Disaster Preparedness & Response Education System"]
        UC1["Register & Login"]
        UC2["Explore Disaster Library & Guidelines"]
        UC3["Learn First-Aid"]
        UC4["Attempt Quizzes & View Scores"]
        UC5["Interactive Disaster Simulation"]
        UC6["AI Disaster Assistant & Checklist"]
        UC7["Schedule & Record Mock Drills"]
        UC8["Manage Quizzes & View Student Progress"]
        UC9["Manage Users, Contacts & Evacuation Maps"]
        UC10["View Analytics & Export Reports (CSV/PDF)"]
    end

    Student --> UC1
    Student --> UC2
    Student --> UC3
    Student --> UC4
    Student --> UC5
    Student --> UC6

    Teacher --> UC1
    Teacher --> UC2
    Teacher --> UC7
    Teacher --> UC8

    Admin --> UC1
    Admin --> UC7
    Admin --> UC8
    Admin --> UC9
    Admin --> UC10
```
