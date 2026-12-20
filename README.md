# StudySync — Full-Stack Academic Productivity & Career Platform

> **Plan • Focus • Track • Achieve**  
> A full-stack student study-management, assessment, and resume-building web application built with **React + Vite** and **Spring Boot 3 + MySQL**.

![Java](https://img.shields.io/badge/Java-17%2B-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18.3-61DAFB?logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-5.4-646CFF?logo=vite&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-3.4-06B6D4?logo=tailwindcss&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)
![H2 Database](https://img.shields.io/badge/H2-Embedded%20Dev%2FTest-004088)

---

## Table of Contents

- [Overview](#overview)
- [Key Features](#key-features)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Student & Admin Modules](#student--admin-modules)
- [Quiz Center](#quiz-center)
- [CV Builder & Profile Hub](#cv-builder--profile-hub)
- [API Overview](#api-overview)
- [Installation & Setup](#installation--setup)
- [Database Configuration](#database-configuration)
- [Environment Variables & Demo Accounts](#environment-variables--demo-accounts)
- [Running Tests & Production Build](#running-tests--production-build)
- [Screenshots](#screenshots)
- [Security Notes](#security-notes)
- [Future Scope](#future-scope)
- [Author](#author)

---

## Overview

**StudySync** brings a student's academic workflow and career preparation into one unified platform. Students can organize subjects, tasks, goals, and study sessions, measure progress with analytics and CSV reports, practice core CS topics in a server-graded **Quiz Center**, maintain a complete **Student Profile Hub**, and generate placement-ready PDF resumes in the **CV Builder** with one-click auto-fill from their saved profile.

A dedicated **Admin Portal** provides role-restricted platform oversight, user role management, feedback triage, system analytics, and CSV report exports.

---

## Key Features

- **Unified Student Dashboard** — Weekly study time, pending/due-today tasks, subject count, active goals, upcoming deadlines, and recent focus sessions.
- **Task, Subject, Calendar & Goal Management** — Full CRUD workflows with priority, status transitions, due dates, progress tracking (0–100%), and per-user data ownership.
- **Focus Study Timer & Session History** — Start, pause, resume, and stop tracked study sessions linked to subjects, persisted to the database.
- **Analytics, Reports & Achievements** — Date/subject-filtered study analytics, unlocked milestone achievements, and downloadable CSV reports.
- **Notifications & Feedback** — User-owned unread notification center (`mark read` / `mark all read`) and student feedback submission with admin review.
- **Server-Graded Quiz Center** — Subject-categorized CS quizzes, countdown timer, draft answer autosave, server-side scoring, and detailed post-attempt explanations.
- **Profile Hub & Smart CV Builder** — Tabbed student profile with completion tracking, one-click **Auto-Fill from Profile**, live resume preview across three templates, draft persistence, duplication, and server-side **OpenPDF** export.
- **Role-Based Admin Portal** — Protected `/api/admin/**` endpoints enforcing `ROLE_ADMIN`, overview metrics, user role management (with last-admin protection), platform-wide data views, and CSV exports.
- **Flexible Database Support** — MySQL 8.0 for normal/production operation, embedded file-backed H2 profile for quick local development, and in-memory H2 (MySQL compatibility mode) for automated tests.

---

## Technology Stack

### Frontend
- **React 18.3** & **React Router DOM 6** — Single-page application with dedicated student and admin layouts
- **Vite 5.4** — Fast development server with `/api` proxy to Spring Boot and optimized production bundling
- **Tailwind CSS 3.4** — Custom blue–purple StudySync theme and reusable UI component library (`Button`, `Input`, `Select`, `Card`, `Badge`, `Modal`, `Toast`, `LoadingSpinner`, `EmptyState`, `ConfirmDialog`, `StatCard`, `ProgressBar`)
- **Lucide React** — Consistent icon system

### Backend
- **Java 17+** & **Spring Boot 3.3.4**
- **Spring Web** — RESTful JSON API with unified `ApiResponse<T>` envelope
- **Spring Data JPA / Hibernate** — Relational persistence and repository layer
- **Spring Security** — Stateless security filter chain, bearer-token authentication filter, role-based access control (`ROLE_ADMIN`), and **BCrypt** password hashing
- **Jakarta Bean Validation** — Server-side request DTO validation
- **OpenPDF 1.3.40** — Server-side PDF resume generation
- **Maven Wrapper (`mvnw` / `mvnw.cmd`)** — Reproducible builds without requiring a global Maven install

### Database & Testing
- **MySQL 8.0** (`mysql-connector-j`) — Primary relational database
- **H2 Database** — Embedded local dev profile (`h2`) and automated test database (`MODE=MySQL`)
- **JUnit 5 & Spring Boot Test / MockMvc** — Integration and service test suites covering academic APIs, admin authorization, insights, notifications, profiles, quizzes, resumes, and PDF export

---

## System Architecture

```mermaid
flowchart LR
    Browser["React + Vite SPA\n(localhost:5173)"] -->|"/api/* (Bearer Token)"| Security["Spring Security\nStateless Filter Chain"]
    Security --> Controllers["REST Controllers\n(19 Controllers)"]
    Controllers --> Services["Business Services\n(Ownership & Scoring)"]
    Services --> JPA["Spring Data JPA\n/ Hibernate"]
    Services --> PDF["OpenPDF Engine\n(Resume PDF Export)"]
    JPA --> MySQL["MySQL 8.0\n(Default Profile)"]
    JPA --> H2["H2 Database\n(Dev & Test Profiles)"]
```

### Repository Structure

```text
StudySync/
├── .env.example                    # Safe environment variable template (placeholders only)
├── .gitignore                      # Excludes build artifacts, secrets, DB files, logs, IDEs
├── README.md                       # Project documentation
├── launch.ps1                      # Portable PowerShell frontend launcher
├── launch_both.ps1                 # Portable PowerShell full-stack launcher
├── run.bat                         # Windows batch launcher (MySQL or H2 fallback)
├── start-studysync.bat             # Windows launcher with health-check polling
├── StartStudySync.bat              # Convenience wrapper for start-studysync.bat
├── backend/
│   ├── pom.xml                     # Maven configuration & dependencies
│   ├── mvnw / mvnw.cmd             # Maven Wrapper scripts
│   ├── studysync.env.example       # Backend local env template (placeholders only)
│   └── src/
│       ├── main/java/com/studysync/
│       │   ├── config/             # CorsConfig, DataInitializer
│       │   ├── controller/         # REST API controllers & exception handler
│       │   ├── dto/                # Request/response DTOs
│       │   ├── exception/          # Access-denied domain exceptions
│       │   ├── model/              # JPA entities
│       │   ├── repository/         # Spring Data repositories
│       │   ├── security/           # SecurityConfiguration & BearerTokenAuthenticationFilter
│       │   └── service/            # Core business logic & OpenPDF service
│       ├── main/resources/
│       │   ├── application.properties      # Default MySQL profile (env-driven)
│       │   └── application-h2.properties   # Embedded H2 local profile
│       └── test/
│           ├── java/com/studysync/ # 10 JUnit/MockMvc test classes
│           └── resources/application.properties
└── frontend/
    ├── index.html
    ├── package.json
    ├── vite.config.js              # Dev server & /api proxy to localhost:8080
    ├── tailwind.config.js
    ├── postcss.config.js
    ├── public/assets/              # Logos & auth illustrations
    └── src/
        ├── components/             # cv/, layout/, ui/
        ├── context/                # ToastContext
        ├── data/                   # CV templates & quiz metadata
        ├── pages/                  # auth/, student/, admin/
        ├── routes/                 # AppRoutes
        ├── services/               # REST API client modules
        └── styles/                 # Global Tailwind styles
```

---

## Student & Admin Modules

### Student Portal (`/dashboard`, etc.)
| Module | Route | Capabilities |
| :--- | :--- | :--- |
| **Dashboard** | `/dashboard` | Weekly focus summary, task counters, upcoming tasks, recent sessions |
| **Study Timer** | `/study-timer` | Subject-linked focus timer with start, pause, resume, and stop |
| **Tasks** | `/tasks` | Create, edit, prioritize, change status, and delete tasks |
| **Subjects** | `/subjects` | Manage study subjects with descriptions and color tags |
| **Study Sessions** | `/study-sessions` | Review completed study session logs and durations |
| **Calendar** | `/calendar` | View deadlines and study sessions in a calendar layout |
| **Goals** | `/goals` | Track academic goals with progress sliders and completion |
| **Quiz Center** | `/quiz` | Timed assessments, answer saving, results review, and attempt history |
| **CV Builder** | `/cv-builder` | Profile-powered resume editor, 3 templates, live preview, PDF export |
| **Analytics** | `/analytics` | Date-range and subject-filtered study analytics |
| **Reports** | `/reports` | Generate summary reports and export CSV downloads |
| **Achievements** | `/achievements` | Evaluate and display unlocked study milestones |
| **Profile Hub** | `/profile` | Complete 8-tab student profile with completion meter |
| **Settings** | `/settings` | Daily study goal and week-start preferences |
| **Feedback** | `/feedback` | Submit platform feedback and track review status |

### Admin Portal (`/admin/**`)
All admin endpoints enforce `ROLE_ADMIN` server-side via Spring Security and `AdminAuthorizationService`:
- **Overview** (`/admin`) — Aggregate counts for users, students, tasks, subjects, sessions, goals, quiz attempts, feedback, achievements, and settings.
- **User Management** (`/admin/users`) — View users and update roles (`STUDENT` / `ADMIN`) with protection against demoting the last administrator.
- **Data Management** (`/admin/study-sessions`, `/admin/tasks`, `/admin/subjects`, `/admin/goals`, `/admin/achievements`, `/admin/settings`) — Inspect platform-wide records.
- **Analytics & Reports** (`/admin/analytics`, `/admin/reports`) — Platform engagement metrics and CSV report exports (`users`, `tasks`, `subjects`, `sessions`, `goals`, `achievements`, `settings`, `quiz-attempts`, `summary`).
- **Feedback & Support** (`/admin/feedback`, `/admin/support`) — Review and update status of student-submitted feedback.
- **System Logs** (`/admin/system-logs`) — Admin system monitoring view.

---

## Quiz Center

The Quiz Center is fully backend-driven and ownership-enforced:
- **Sample Question Bank**: Includes 5 pre-seeded CS reference quizzes (*Data Structures & Algorithms*, *Operating Systems*, *Database Management Systems*, *Computer Networks*, and *Discrete Mathematics*) controlled by `STUDYSYNC_SEED_QUIZZES_ENABLED`.
- **Anti-Leak Attempt API**: Starting a quiz (`POST /api/quizzes/{id}/start`) strips `isCorrect` flags and `explanation` text before returning questions to the client.
- **Live Draft Saving**: Students can save individual answers during an attempt (`POST /api/quizzes/attempts/{attemptId}/save-answer`).
- **Server-Side Grading**: Final scores, correct/incorrect/unanswered counts, and explanations are computed exclusively on the server upon submission.
- **History & Stats**: Dedicated pages for attempt history (`/quiz/history`), cumulative quiz metrics, and detailed question-by-question reviews (`/quiz/results/:attemptId`).

---

## CV Builder & Profile Hub

### Student Profile Hub (`/profile`)
Organizes student career data into 8 structured tabs persisted in MySQL/H2 with a live completion percentage bar:
1. **Personal Information** — Full name, headline, email, phone, location, avatar URL, career objective, and summary
2. **Education** — Multiple degree entries with institution, branch, dates, CGPA/percentage, and coursework
3. **Skills** — Categorized technical skills (languages, frameworks, databases, developer tools) and soft skills
4. **Projects** — Title, description, problem statement, tech stack, role, GitHub/live links, dates, and contributions
5. **Experience** — Internships and roles with organization, duration, responsibilities, and contributions
6. **Certifications** — Certification name, issuer, issue date, credential ID, and verification URL
7. **Achievements** — Awards, hackathons, honors, and activities
8. **Professional Links** — LinkedIn, GitHub, portfolio, and custom links

### Smart CV Builder (`/cv-builder`)
- **One-Click Auto-Fill**: Fetches `/api/profile` and maps all 8 sections into the resume editor, displaying populated vs. missing sections and asking confirmation before overwriting existing edits.
- **Resume Snapshots**: Each saved resume is stored independently in the database, so later profile edits never silently overwrite saved resumes.
- **Three Templates**:
  1. **Modern Blue** — Vibrant blue/cyan accents and balanced layout
  2. **Minimal Professional** — Clean, ATS-friendly monochrome typography
  3. **Student / Fresher** — Purple-accented layout highlighting education and capstone projects
- **Live Preview & Actions**: Real-time preview while editing, save/update drafts, duplicate existing resumes, delete resumes, and download formatted PDFs generated server-side with **OpenPDF** (`GET /api/resumes/{id}/pdf`).

---

## API Overview

| Domain | Base Path | Key Endpoints |
| :--- | :--- | :--- |
| Health & Info | `/api` | `GET /health`, `GET /info` |
| Auth | `/api/auth` | `POST /login`, `GET /me` |
| Dashboard | `/api/dashboard` | `GET /` |
| Subjects | `/api/subjects` | `GET`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| Tasks | `/api/tasks` | `GET`, `POST`, `PUT /{id}`, `PATCH /{id}/status`, `DELETE /{id}` |
| Study Sessions | `/api/study-sessions` | `GET`, `POST /start`, `POST /{id}/pause`, `POST /{id}/resume`, `POST /{id}/stop` |
| Goals | `/api/goals` | `GET`, `POST`, `PUT /{id}`, `PATCH /{id}/progress`, `PATCH /{id}/complete`, `DELETE /{id}` |
| Quiz Center | `/api/quizzes` | `GET`, `GET /{id}`, `POST /{id}/start`, `POST /attempts/{id}/save-answer`, `POST /attempts/{id}/submit`, `GET /attempts/{id}/results`, `GET /history`, `GET /stats` |
| Profile | `/api/profile` | `GET`, `PUT` |
| Resumes | `/api/resumes` | `GET`, `GET /from-profile`, `GET /{id}`, `POST`, `PUT /{id}`, `POST /{id}/duplicate`, `DELETE /{id}`, `GET /{id}/pdf` |
| Analytics & Reports | `/api/analytics`, `/api/reports` | `GET /analytics`, `GET /reports/data`, `GET /reports/export` (CSV) |
| Achievements | `/api/achievements` | `GET` |
| Notifications | `/api/notifications` | `GET`, `GET /unread-count`, `PATCH /{id}/read`, `PATCH /read-all` |
| Settings & Feedback | `/api/settings`, `/api/feedback` | `GET /settings`, `PUT /settings`, `GET /feedback`, `POST /feedback` |
| Admin (`ROLE_ADMIN`) | `/api/admin` | `GET /overview`, `GET /users`, `PATCH /users/{id}/role`, `GET /tasks`, `GET /subjects`, `GET /study-sessions`, `GET /goals`, `GET /analytics`, `GET /achievements`, `GET /settings`, `GET /quiz-attempts`, `GET /reports/export` |

---

## Installation & Setup

### Prerequisites
- **Java JDK 17+** (recommended: JDK 17 or 21)
- **Node.js 18+** & **npm**
- **MySQL 8.0** *(optional — you can use the embedded H2 profile for quick local evaluation)*

### 1. Clone the Repository
```bash
git clone https://github.com/<your-username>/StudySync.git
cd StudySync
```

### 2. Configure Environment Variables
Copy the example template and provide your own local credentials:

**Windows (PowerShell):**
```powershell
Copy-Item backend/studysync.env.example backend/studysync.env
```
**macOS / Linux:**
```bash
cp .env.example .env
```

Edit the file with your database credentials (never commit real `.env` files to Git).

### 3. Run the Backend (Spring Boot)

**With MySQL (default profile):**
```bash
cd backend
export SPRING_DATASOURCE_USERNAME=studysync_user
export SPRING_DATASOURCE_PASSWORD=your_secure_password
./mvnw spring-boot:run
```
On Windows PowerShell:
```powershell
cd backend
$env:SPRING_DATASOURCE_USERNAME="studysync_user"
$env:SPRING_DATASOURCE_PASSWORD="your_secure_password"
.\mvnw.cmd spring-boot:run
```

**With Embedded H2 (no MySQL required):**
```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```
Backend API runs at `http://localhost:8080` (`GET http://localhost:8080/api/health`).

### 4. Run the Frontend (React + Vite)
```bash
cd frontend
npm install
npm run dev
```
Frontend runs at `http://localhost:5173`. Vite automatically proxies `/api` requests to `http://localhost:8080`.

### 5. Optional Windows One-Click Launchers
After creating `backend/studysync.env` (for MySQL) or skipping it (to auto-use local H2):
- Run `start-studysync.bat` (recommended — polls health endpoints before opening the browser)
- Or run `launch_both.ps1` in PowerShell

---

## Database Configuration

### Option 1: MySQL 8.0 (Recommended)
Create a dedicated database user with least privilege instead of using `root`:

```sql
CREATE DATABASE IF NOT EXISTS studysync_db;
CREATE USER IF NOT EXISTS 'studysync_user'@'localhost' IDENTIFIED BY 'replace_with_strong_password';
GRANT ALL PRIVILEGES ON studysync_db.* TO 'studysync_user'@'localhost';
FLUSH PRIVILEGES;
```

Configure the backend with:
```env
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/studysync_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
SPRING_DATASOURCE_USERNAME=studysync_user
SPRING_DATASOURCE_PASSWORD=replace_with_strong_password
```

### Option 2: Embedded H2 Profile (`h2`)
- File-backed H2 running in MySQL compatibility mode (`jdbc:h2:file:./data/studysync_db;DB_CLOSE_DELAY=-1;MODE=MySQL`).
- Local database files in `backend/data/` are automatically excluded by `.gitignore`.

### Option 3: Test Profile (`src/test/resources/application.properties`)
- Uses an isolated in-memory H2 database (`jdbc:h2:mem:studysync_test;...;MODE=MySQL`) with `ddl-auto=create-drop`, so running tests never modifies your real database.

---

## Environment Variables & Demo Accounts

| Variable | Default | Description |
| :--- | :--- | :--- |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://localhost:3306/studysync_db?...` | MySQL JDBC connection URL |
| `SPRING_DATASOURCE_USERNAME` | *(empty — required for MySQL)* | Database username |
| `SPRING_DATASOURCE_PASSWORD` | *(empty — required for MySQL)* | Database password |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` | Schema mode (use `validate` in production) |
| `STUDYSYNC_CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173` | Comma-separated allowed origins |
| `STUDYSYNC_SEED_QUIZZES_ENABLED` | `true` | Seeds the 5 sample CS reference quizzes |
| `STUDYSYNC_DEMO_DATA_ENABLED` | `false` | Enables local demo user/profile/resume seeding (**blocked** in `prod`/`production` profiles) |
| `STUDYSYNC_DEMO_STUDENT_EMAIL` | *(empty)* | Demo student email (only used if demo seeding is enabled) |
| `STUDYSYNC_DEMO_STUDENT_PASSWORD` | *(empty)* | Demo student password (only used if demo seeding is enabled) |
| `STUDYSYNC_DEMO_ADMIN_EMAIL` | *(empty)* | Demo admin email (only used if demo seeding is enabled) |
| `STUDYSYNC_DEMO_ADMIN_PASSWORD` | *(empty)* | Demo admin password (only used if demo seeding is enabled) |

> **Production Safety:** Demo accounts and demo passwords are **not hardcoded** in the codebase and are **disabled by default**. `DataInitializer` also explicitly blocks demo seeding whenever the `prod` or `production` Spring profile is active.

---

## Running Tests & Production Build

### Backend Tests (JUnit 5 + Spring Boot MockMvc)
```bash
cd backend
./mvnw test          # macOS / Linux
.\mvnw.cmd test      # Windows
```

### Frontend Production Build
```bash
cd frontend
npm run build
```
Output is generated in `frontend/dist/`.

---

## Screenshots

> Add your screenshots to `docs/screenshots/` and replace the placeholders below before sharing with recruiters.

| View | Screenshot |
| :--- | :--- |
| **Login Page** | `docs/screenshots/login.png` *(add screenshot)* |
| **Student Dashboard** | `docs/screenshots/dashboard.png` *(add screenshot)* |
| **Quiz Center & Results** | `docs/screenshots/quiz-center.png` *(add screenshot)* |
| **Student Profile Hub** | `docs/screenshots/profile-hub.png` *(add screenshot)* |
| **CV Builder (Auto-Fill & Live Preview)** | `docs/screenshots/cv-builder.png` *(add screenshot)* |
| **Admin Portal Overview** | `docs/screenshots/admin-portal.png` *(add screenshot)* |

---

## Security Notes

- Passwords are hashed using **BCrypt** via Spring Security (`BCryptPasswordEncoder`).
- Protected endpoints enforce user ownership on the server using the authenticated bearer token resolved by `BearerTokenAuthenticationFilter` / `AuthService`.
- Admin endpoints (`/api/admin/**`, `/api/feedback/admin/**`) enforce `ROLE_ADMIN`.
- No database credentials, hardcoded demo passwords, or machine-specific paths are committed to source control.
- **Known Architectural Limitation:** Session tokens are currently random UUID bearer tokens stored in an in-memory `ConcurrentHashMap` (tokens reset on backend restart). For multi-instance or production deployments, upgrading to signed JWTs (or Redis-backed sessions) is listed under Future Scope.

---

## Future Scope

- Migrate opaque in-memory bearer tokens to signed **JWT access & refresh tokens** (or Redis-backed sessions)
- Implement backend endpoints for **User Registration (`/api/auth/register`)**, **Forgot/Reset Password**, and **OAuth2 (Google / Microsoft)** sign-in
- Add **Flyway** or **Liquibase** database migrations for versioned production schemas (`ddl-auto=validate`)
- Add CI/CD workflows (GitHub Actions) running `mvn test` and `npm run build` on every pull request
- Dockerize the stack (`Dockerfile` + `docker-compose.yml` for frontend, backend, and MySQL)
- Expand CV Builder with section-level selective refresh, reorderable sections, and additional ATS templates
- Add automated frontend unit/component tests (Vitest + React Testing Library)

---

## Author

**Riya Shrivastava** *(update with your full name as you want it displayed)*
- GitHub: `https://github.com/<your-username>`
- LinkedIn: `https://linkedin.com/in/<your-linkedin>`
- Email: `<your-email@example.com>`

---

<p align="center">
  If you find StudySync helpful, consider giving the repository a star!
</p>
