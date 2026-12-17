# Online Exam Management System

[![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](pom.xml) [![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.3-6DB33F?logo=springboot&logoColor=white)](pom.xml) [![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white)](#configuration) [![Docker Compose](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)](#quick-start) [![Swagger UI](https://img.shields.io/badge/Swagger-UI-85EA2D?logo=swagger&logoColor=85EA2D)](#api-documentation) [![MIT License](https://img.shields.io/badge/License-MIT-blue)](LICENSE)

Run timed exams in **English or Persian**. Teachers build exams from course question banks, students save answers as they work, and administrators manage access. The server enforces deadlines even when a student closes the browser.

[Quick start](#quick-start) · [First exam](#run-your-first-exam) · [Swagger & API](#api-documentation) · [Grading](#deadlines-and-grading) · [Architecture](#architecture) · [Testing](#testing) · [Troubleshooting](#troubleshooting)

## Quick start

Install Git and Docker Desktop or Docker Engine with Compose v2. Docker builds the Java application and serves the frontend from the same JAR.

```bash
git clone https://github.com/A1Reza/online-exam-management.git
cd online-exam-management
```

Create a file named `.env` beside `compose.yaml`. Choose a unique local database password and replace the example value before starting.

```dotenv
DB_PASSWORD=replace_with_a_local_database_password
APP_PORT=8080
```

Keep `.env` out of Git. The database password belongs to PostgreSQL. The web application manages its own user accounts.

```bash
docker compose config -q
docker compose up -d --build
docker compose ps
docker compose logs -f app
```

Wait for Spring Boot to finish starting. Press **Ctrl+C** to exit the log viewer. The containers keep running.

| Open locally | What to do |
| --- | --- |
| [Web application](http://localhost:8080/) | Choose a role and sign in, or select **Explore demo** to try the interface with simulated data. |
| [Swagger UI](http://localhost:8080/swagger-ui.html) | Inspect request schemas and send requests to the running backend. |
| [OpenAPI JSON](http://localhost:8080/v3/api-docs) | Import the API definition into a client or inspect it directly. |

If you change `APP_PORT`, use that port in the links above. The language switch changes both the interface text and the reading direction.

## Run your first exam

Use real accounts for this walkthrough. Demo mode is useful for exploring dashboards, but it does not verify database persistence.

| Step | Role | Action |
| --- | --- | --- |
| 1 | Teacher and student | Register one account for each role. Both start as `PENDING`. |
| 2 | Administrator | Sign in with the administrator account initialized on first startup. Approve both accounts, create a course, assign the teacher and enroll the student. |
| 3 | Teacher | Add one multiple-choice question and one essay to the course bank. Create a timed exam, attach both questions and assign 2 and 3 points respectively. |
| 4 | Student | Start the exam, answer both questions and wait for the save confirmation. Submit the attempt. |
| 5 | Teacher | Open the participant list, review the essay and award 2 out of 3 points. |
| 6 | Student | Reopen the attempt to view the result. A correct multiple-choice answer brings the total to **4 out of 5 (80%)**. |

**Before anyone starts**, check the questions and point values. The first attempt locks the exam against changes to its question assignments. For a second run, use another eligible student or a new exam.

## API documentation

[![Open local Swagger UI](https://img.shields.io/badge/Open%20local%20Swagger%20UI-85EA2D?logo=swagger&logoColor=black)](http://localhost:8080/swagger-ui.html)

The application exposes **42 operations across 20 REST controllers**. Registration is public. Protected requests use stateless HTTP Basic authentication. In Swagger UI, choose **Authorize** and enter credentials for an approved account with the appropriate role.

### Follow a student attempt

Start by listing the student's courses. Replace `student_username` with an approved username. curl prompts for the password.

```bash
curl -u student_username http://localhost:8080/api/student/courses
```

Use the returned course ID to list exams. Starting an exam begins the timer immediately. Keep the `id` from the start response as `attemptId`.

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/student/courses/{courseId}/exams` | Find an exam |
| POST | `/api/student/courses/{courseId}/exams/{examId}/attempts` | Start the clock and return the attempt |
| GET | `/api/student/attempts/{attemptId}/status` | Check state and remaining time |
| GET | `/api/student/attempts/{attemptId}/questions` | Read questions and option IDs |
| PUT | `/api/student/attempts/{attemptId}/questions/{questionId}/answer` | Save or replace one response |
| GET | `/api/student/attempts/{attemptId}/answers` | Recover saved responses |
| POST | `/api/student/attempts/{attemptId}/submit` | Finalize the attempt |
| GET | `/api/student/attempts/{attemptId}/result` | Retrieve points and percentage after grading |

For the answer endpoint, send `Content-Type: application/json` and use the body for the question type. Replace `41` with an option ID from that question.

**Multiple choice**

```json
{ "selectedOptionId": 41 }
```

**Essay**

```json
{ "essayAnswer": "A transaction groups changes so they can be committed or rolled back together." }
```

The student answer route takes a `questionId`. The teacher grading route takes an `examQuestionId`, which identifies the question's assignment to that exam.

<details>
<summary>Registration, administration and teaching endpoints</summary>

| Method | Path | Action |
| --- | --- | --- |
| POST | `/api/auth/register` | Register a student or teacher |
| GET | `/api/admin/users` | Review accounts |
| PATCH | `/api/admin/users/{id}/approve` | Approve an account |
| PATCH | `/api/admin/users/{id}/reject` | Reject an account |
| POST | `/api/admin/courses` | Create a course |
| PATCH | `/api/admin/courses/{id}/teacher` | Assign a teacher |
| POST | `/api/admin/courses/{id}/students` | Enroll a student |
| GET | `/api/teacher/courses` | List assigned courses |
| GET | `/api/teacher/courses/{courseId}/questions` | Browse the question bank |
| POST | `/api/teacher/courses/{courseId}/exams` | Create an exam |
| POST | `/api/teacher/courses/{courseId}/exams/{examId}/questions` | Attach a question |
| GET | `/api/teacher/courses/{courseId}/exams/{examId}/participants` | Review participation |
| GET | `/api/teacher/courses/{courseId}/exams/{examId}/attempts/{attemptId}/essay-answers` | Read essays |
| PUT | `/api/teacher/courses/{courseId}/exams/{examId}/attempts/{attemptId}/essay-answers/{examQuestionId}/grade` | Award essay points |

</details>

## Deadlines and grading

```mermaid
stateDiagram-v2
    [*] --> IN_PROGRESS : Start exam
    IN_PROGRESS --> SUBMITTED : Submit before deadline
    IN_PROGRESS --> EXPIRED : Server detects deadline
    SUBMITTED --> [*]
    EXPIRED --> [*]
```

- **Timekeeping.** The server records `startedAt` and `expiresAt` in UTC. Requests check the deadline, so the interval between scheduler runs grants no extra answering time.
- **Disconnected students.** The scheduler locks up to 50 overdue attempts per transaction, creates missing answer records and marks attempts `EXPIRED`. It waits 10 seconds after each run by default.
- **Scoring.** Finalization awards full points for a correct multiple-choice answer and zero for an incorrect or missing selection. The assigned teacher grades essays.
- **Availability.** A submitted or expired attempt can still have ungraded answers. The result endpoint returns `409 Conflict` while grading is incomplete. Once all grades are valid, it returns the percentage rounded to two decimal places using `HALF_UP`.

## Architecture

```mermaid
flowchart TD
    UI["Browser or Swagger UI"] --> Security["Spring Security"]
    Security --> Controllers["REST controllers"]
    Controllers --> Services["Transactional services"]
    Scheduler["Expiration scheduler"] --> Services
    Services --> Repos["Spring Data JPA"]
    Repos --> DB[("PostgreSQL")]
```

Spring Security checks roles before protected requests reach controllers. Services check course assignments, enrollment and attempt ownership. DTOs and mappers define what clients receive. The scheduler calls the same answer finalization service used by the exam workflow.

| Layer | Implementation |
| --- | --- |
| Browser | HTML, CSS and vanilla JavaScript with English LTR and Persian RTL layouts |
| Server | Java 21, Spring Boot 4.1.3, Spring MVC, Spring Security and Jakarta Validation |
| Persistence | PostgreSQL, Hibernate and Spring Data JPA |
| API tooling | Springdoc OpenAPI 3.2.1 and Swagger UI |
| Build and runtime | Maven, Lombok, multi-stage Docker build and Docker Compose |

### Domain model

A course owns a question bank. `ExamQuestion` assigns a question and its point value to a specific exam. `ExamAttempt` tracks one student's participation, while `ExamAnswer` stores the response and awarded points.

```mermaid
erDiagram
    USER ||--o{ COURSE_ENROLLMENT : joins
    COURSE ||--o{ COURSE_ENROLLMENT : includes
    COURSE ||--o{ QUESTION : contains
    QUESTION ||--o{ QUESTION_OPTION : offers
    COURSE ||--o{ EXAM : defines
    EXAM ||--o{ EXAM_QUESTION : includes
    QUESTION ||--o{ EXAM_QUESTION : supplies
    USER ||--o{ EXAM_ATTEMPT : starts
    EXAM ||--o{ EXAM_ATTEMPT : receives
    EXAM_ATTEMPT ||--o{ EXAM_ANSWER : contains
```

### Source guide

| Location | Responsibility |
| --- | --- |
| [Backend](src/main/java/com/exammanagement/onlineexam/) | Application entry point, configuration, security, DTOs and mappers |
| [Controllers](src/main/java/com/exammanagement/onlineexam/controller/) | Role-specific API routes |
| [Services](src/main/java/com/exammanagement/onlineexam/service/impl/) | Access rules, exam lifecycle, grading and results |
| [Entities](src/main/java/com/exammanagement/onlineexam/entity/) | Persistence model and status enums |
| [Frontend](src/main/resources/static/) | Views, styles, API calls, demo data and translations |
| [HTTP scenarios](http-requests/) | Numbered IntelliJ HTTP Client requests |

## Configuration

| Setting | Default or purpose |
| --- | --- |
| `APP_PORT` | Local web port, default `8080` |
| `DB_PASSWORD` | Required by Compose for PostgreSQL and the application's datasource |
| Database and role | `online_exam_management` and `exam` in Compose |
| From the app container | `jdbc:postgresql://db:5432/online_exam_management` |
| From IntelliJ or pgAdmin | `localhost:5433` for the Docker database |
| `app.exam.expiration-check-delay-ms` | Fixed delay between scheduler runs, default `10000` |

Compose waits for PostgreSQL's health check before starting the application. The named volume `postgres_data` keeps data across container recreation. A new volume starts with a separate database. It does not import an existing local installation.

```bash
# Inspect tables
docker compose exec db psql -U exam -d online_exam_management -c "\dt"

# Rebuild after source changes
docker compose up -d --build

# Stop and remove containers while keeping the database volume
docker compose down
```

> [!WARNING]
> Adding `-v` to `docker compose down` deletes the database volume. Changing `DB_PASSWORD` in `.env` alone does not reset a database role already initialized in that volume.

### Run without Docker

Install JDK 21, Maven and PostgreSQL. Create the database once in a PostgreSQL session with permission to create databases.

```sql
CREATE DATABASE online_exam_management;
```

Check [application.properties](src/main/resources/application.properties) against your local PostgreSQL connection. Use `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` to override it when needed. Hibernate updates tables in the existing database.

Run `mvn spring-boot:run` from the project root, or import `pom.xml` into IntelliJ IDEA, select JDK 21 and run `OnlineExamManagementApplication`. The frontend is served automatically. Stop the Docker app first if it already occupies port 8080.

## Testing

Use a separate test database. Spring context tests connect to PostgreSQL and the HTTP scenarios create or modify records. Run the Maven tests and package checks from the repository root.

```bash
mvn clean verify
```

The Java tests cover application startup and database-backed user lookup. The HTTP Client scenarios run separately against a live application. Configure local credentials and IDs before sending requests. Keep private environment files out of commits.

| Scenario | Expected behavior |
| --- | --- |
| [Automatic expiration](http-requests/42-exam-auto-expiration.http) | An unattended attempt expires and further edits are rejected. |
| [Unanswered questions](http-requests/43-exam-unanswered-finalization.http) | Missing answers receive records during finalization. |
| [Content protection](http-requests/44-exam-content-protection.http) | Starting an attempt prevents changes to exam assignments. |
| [Final regression](http-requests/51-final-project-regression.http) | Check the complete workflow through grading and results. |

## Troubleshooting

| Symptom | First check |
| --- | --- |
| Compose reports a missing password | Save `.env` beside `compose.yaml` and set a nonempty `DB_PASSWORD`. |
| Application cannot reach PostgreSQL | Check `docker compose logs db` and confirm the container uses `db:5432`. |
| Dashboard shows sample data | Return to sign-in and use an approved account instead of **Explore demo**. |
| Attempt is missing in another browser | The UI stores attempt IDs locally. Use the original browser or query the status endpoint with the saved ID. |
| Result request returns 409 | Check the response message, attempt status and any outstanding essay grades. |
| Access denied | Check account approval, selected role, course membership and ownership of the requested resource. |

## Contributing

Include the affected role, steps to reproduce the behavior and the checks you ran in your pull request. For UI changes, check both reading directions.

## Author and license

**[Reza Asadipour](https://github.com/A1Reza)** · [Repository](https://github.com/A1Reza/online-exam-management) · [MIT License](LICENSE)
