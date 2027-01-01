-- ============================================================================
-- Disaster Preparedness and Response Education System for Schools and Colleges
-- MySQL 8.0 Normalized Database Schema
-- ============================================================================

CREATE DATABASE IF NOT EXISTS disaster_prep_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE disaster_prep_db;

-- 1. Roles
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE
);

-- 2. Institutions
CREATE TABLE IF NOT EXISTS institutions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    type VARCHAR(50) NOT NULL, -- School / College
    address VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    assembly_points TEXT,
    evacuation_instructions TEXT,
    safety_team_contacts TEXT,
    accessibility_arrangements TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role_id BIGINT NOT NULL,
    institution_id BIGINT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    points INT NOT NULL DEFAULT 0,
    streak_days INT NOT NULL DEFAULT 0,
    preferred_language VARCHAR(10) NOT NULL DEFAULT 'en',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id),
    CONSTRAINT fk_users_institution FOREIGN KEY (institution_id) REFERENCES institutions(id)
);
CREATE INDEX idx_users_email ON users(email);

-- 4. Student Profiles
CREATE TABLE IF NOT EXISTS student_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    roll_number VARCHAR(50),
    department_or_grade VARCHAR(80),
    section VARCHAR(20),
    guardian_contact VARCHAR(20),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 5. Teacher Profiles
CREATE TABLE IF NOT EXISTS teacher_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    employee_id VARCHAR(50),
    department VARCHAR(80),
    designation VARCHAR(80),
    CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 6. Disaster Categories
CREATE TABLE IF NOT EXISTS disaster_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    name_ta VARCHAR(150),
    description VARCHAR(255)
);

-- 7. Disaster Contents
CREATE TABLE IF NOT EXISTS disaster_contents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    title_ta VARCHAR(200),
    slug VARCHAR(100) NOT NULL UNIQUE,
    summary TEXT,
    summary_ta TEXT,
    causes TEXT,
    warning_signs TEXT,
    possible_effects TEXT,
    preventive_measures TEXT,
    before_precautions TEXT,
    during_instructions TEXT,
    after_precautions TEXT,
    safety_tips TEXT,
    image_url VARCHAR(255),
    video_url VARCHAR(255),
    reviewed_by VARCHAR(120),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_disaster_category FOREIGN KEY (category_id) REFERENCES disaster_categories(id)
);

-- 8. Safety Guidelines
CREATE TABLE IF NOT EXISTS safety_guidelines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    disaster_id BIGINT NOT NULL,
    phase VARCHAR(20) NOT NULL, -- BEFORE, DURING, AFTER
    step_order INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    title_ta VARCHAR(200),
    description_ta TEXT,
    CONSTRAINT fk_guideline_disaster FOREIGN KEY (disaster_id) REFERENCES disaster_contents(id) ON DELETE CASCADE
);

-- 9. First-Aid Resources
CREATE TABLE IF NOT EXISTS first_aid_resources (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    title_ta VARCHAR(200),
    category VARCHAR(80) NOT NULL,
    summary VARCHAR(255),
    steps TEXT NOT NULL,
    steps_ta TEXT,
    do_not_do TEXT,
    disclaimer VARCHAR(255) NOT NULL DEFAULT 'Educational only. Does not replace professional medical assistance.',
    icon_class VARCHAR(60)
);

-- 10. Quizzes
CREATE TABLE IF NOT EXISTS quizzes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    disaster_id BIGINT,
    title VARCHAR(150) NOT NULL,
    title_ta VARCHAR(200),
    description TEXT,
    difficulty VARCHAR(30) DEFAULT 'MEDIUM',
    time_limit_minutes INT DEFAULT 10,
    created_by BIGINT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_quiz_disaster FOREIGN KEY (disaster_id) REFERENCES disaster_contents(id) ON DELETE SET NULL,
    CONSTRAINT fk_quiz_creator FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
);

-- 11. Quiz Questions
CREATE TABLE IF NOT EXISTS quiz_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    quiz_id BIGINT NOT NULL,
    question_text TEXT NOT NULL,
    question_text_ta TEXT,
    explanation TEXT,
    marks INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_question_quiz FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE
);

-- 12. Quiz Options
CREATE TABLE IF NOT EXISTS quiz_options (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    option_text VARCHAR(255) NOT NULL,
    option_text_ta VARCHAR(255),
    is_correct BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_option_question FOREIGN KEY (question_id) REFERENCES quiz_questions(id) ON DELETE CASCADE
);

-- 13. Quiz Attempts
CREATE TABLE IF NOT EXISTS quiz_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    quiz_id BIGINT NOT NULL,
    score INT NOT NULL,
    total_marks INT NOT NULL,
    percentage DOUBLE NOT NULL,
    completed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_attempt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_attempt_quiz FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE
);

-- 14. Quiz Answers
CREATE TABLE IF NOT EXISTS quiz_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_option_id BIGINT,
    is_correct BOOLEAN NOT NULL,
    CONSTRAINT fk_answer_attempt FOREIGN KEY (attempt_id) REFERENCES quiz_attempts(id) ON DELETE CASCADE,
    CONSTRAINT fk_answer_question FOREIGN KEY (question_id) REFERENCES quiz_questions(id) ON DELETE CASCADE
);

-- 15. Mock Drills
CREATE TABLE IF NOT EXISTS mock_drills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    disaster_id BIGINT,
    scheduled_at DATETIME NOT NULL,
    target_group VARCHAR(120) NOT NULL,
    description TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED', -- SCHEDULED, COMPLETED, CANCELLED
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_drill_disaster FOREIGN KEY (disaster_id) REFERENCES disaster_contents(id) ON DELETE SET NULL,
    CONSTRAINT fk_drill_creator FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
);

-- 16. Drill Participants
CREATE TABLE IF NOT EXISTS drill_participants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    drill_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    attended BOOLEAN NOT NULL DEFAULT FALSE,
    remarks VARCHAR(255),
    CONSTRAINT fk_dp_drill FOREIGN KEY (drill_id) REFERENCES mock_drills(id) ON DELETE CASCADE,
    CONSTRAINT fk_dp_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 17. Drill Records
CREATE TABLE IF NOT EXISTS drill_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    drill_id BIGINT NOT NULL,
    participants_count INT NOT NULL DEFAULT 0,
    evacuation_time_minutes DOUBLE,
    observations TEXT,
    improvement_areas TEXT,
    recorded_by BIGINT,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_record_drill FOREIGN KEY (drill_id) REFERENCES mock_drills(id) ON DELETE CASCADE
);

-- 18. Emergency Contacts
CREATE TABLE IF NOT EXISTS emergency_contacts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    institution_id BIGINT,
    name VARCHAR(120) NOT NULL,
    phone_number VARCHAR(30) NOT NULL,
    category VARCHAR(60) NOT NULL, -- NATIONAL, FIRE, AMBULANCE, POLICE, INSTITUTIONAL
    description VARCHAR(255),
    is_verified BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_contact_institution FOREIGN KEY (institution_id) REFERENCES institutions(id) ON DELETE SET NULL
);

-- 19. Announcements
CREATE TABLE IF NOT EXISTS announcements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 21. Learning Progress
CREATE TABLE IF NOT EXISTS learning_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    disaster_id BIGINT NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    last_accessed TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lp_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_lp_disaster FOREIGN KEY (disaster_id) REFERENCES disaster_contents(id) ON DELETE CASCADE,
    CONSTRAINT uq_lp_user_disaster UNIQUE (user_id, disaster_id)
);

-- 22. Achievements
CREATE TABLE IF NOT EXISTS achievements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    badge_name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    earned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ach_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 23. Preparedness Checklists
CREATE TABLE IF NOT EXISTS preparedness_checklists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category VARCHAR(80) NOT NULL,
    item_text VARCHAR(255) NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_chk_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
