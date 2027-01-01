# DPRES – Phase 6 Final Production Deployment Preparation Report

**Project:** Disaster Preparedness and Response Education System for Schools and Colleges (DPRES)  
**Date:** 2026-12-24  

---

## 1. Files Inspected & Verified
- `backend/pom.xml`
- `backend/src/main/resources/application.properties`
- `backend/src/main/resources/application-mysql.properties`
- `backend/src/main/resources/application-prod.properties`
- `Procfile`
- `database/schema.sql`
- `backend/src/main/java/com/dpres/config/SecurityConfig.java`

## 2. Production Configuration Status
- `application-prod.properties` externalizes all sensitive values via environment variables:
  - `PORT` (default `8080`)
  - `DATABASE_URL`
  - `DB_USER`
  - `DB_PASS`
  - `JWT_SECRET`
- `spring.jpa.hibernate.ddl-auto=validate` and `spring.jpa.show-sql=false` are configured for production.

## 3. MySQL 8.0 Database Readiness
- `database/schema.sql` is synchronized with all 17 JPA entities (including `institutions.active`).
- `DataInitializer.java` includes a non-destructive `ALTER TABLE institutions ADD COLUMN IF NOT EXISTS active BOOLEAN DEFAULT TRUE` migration for existing H2 databases.

## 4. Build & Test Results
- `mvnw.cmd clean test -q`: **PASSED** (5/5 tests in `DpresIntegrationTests` passed, exit code `0`).
- `mvnw.cmd clean package -DskipTests -q`: **PASSED** (`backend/target/disaster-prep-system-1.0.0.jar` built and verified).

## 5. Exact Build & Startup Commands
- **Build**: `cd backend && .\mvnw.cmd clean package -DskipTests`
- **Start (Production)**: `java -Dserver.port=$PORT -Dspring.profiles.active=prod -jar backend/target/disaster-prep-system-1.0.0.jar`

## 6. Manual Deployment Steps Required
1. Provision a managed MySQL 8.0 database on your cloud provider (e.g., Railway, Render, AWS RDS) and execute `database/schema.sql`.
2. Set environment variables (`PORT`, `DATABASE_URL`, `DB_USER`, `DB_PASS`, `JWT_SECRET`) in the hosting dashboard.
3. Deploy the repository using `Procfile`.
