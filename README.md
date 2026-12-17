# Online Exam Management System

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.3-6DB33F?logo=springboot&logoColor=white) ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-4169E1?logo=postgresql&logoColor=white) ![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white) ![License](https://img.shields.io/badge/License-MIT-blue)

A full-stack web application for managing the online examination lifecycle, from user registration and course enrollment to exam creation, timed participation, grading, and results. Built with Java, Spring Boot, and PostgreSQL, it provides a RESTful backend and a bilingual web interface for administrators, teachers, and students.

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Domain Model](#domain-model)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Examination Workflow](#examination-workflow)
- [Security and Validation](#security-and-validation)
- [Testing](#testing)
- [Troubleshooting](#troubleshooting)
- [License](#license)

## Features

### Administrator

- Review, approve, reject, and update registered users.
- Create, update, and manage courses.
- Assign teachers to courses and manage student enrollment.
- Manage the administrator password through the administrative API.

### Teacher

- Access assigned courses and manage course-specific question banks.
- Create multiple-choice and essay questions.
- Create, update, and delete exams, subject to application rules.
- Add or remove exam questions and configure their point values.
- View exam participants and submitted essay answers.
- Grade essay answers manually.

### Student

- Register and access the system after account approval.
- View enrolled courses and available exams.
- Start timed exam attempts, retrieve questions, and save answers.
- Retrieve saved answers and attempt status.
- Submit an exam and retrieve its result when available.

### Platform capabilities

- Role-based access control with three distinct user roles.
- Automatic expiration of overdue exam attempts using Spring Scheduling.
- Automatic multiple-choice grading and manual essay grading.
- Server-side time and exam-content access checks.
- English and Persian interface with LTR and RTL layouts.
- Separate frontend demo mode for exploring the interface.
- Interactive Swagger UI and OpenAPI documentation.
- Docker Compose deployment with a persistent PostgreSQL volume.

## Technology Stack

| Layer | Technologies |
| --- | --- |
| Language | Java 21 |
| Backend | Spring Boot 4.1.3, Spring MVC |
| Security | Spring Security, HTTP Basic Authentication |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Validation | Jakarta Bean Validation |
| API documentation | Springdoc OpenAPI, Swagger UI |
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| Build | Apache Maven, Lombok |
| Testing | Spring Boot test modules, JUnit |
| Deployment | Docker, Docker Compose |

## Architecture

The application follows a layered architecture. Controllers expose REST endpoints, services implement business rules and transaction boundaries, repositories handle persistence, and DTOs and mappers separate API representations from database entities.

```mermaid
flowchart TD
    UI[Browser / Bilingual Web UI] --> API[REST Controllers]
    API --> SEC[Role and Access Checks]
    SEC --> SVC[Service Layer]
    JOB[Scheduled Exam Expiration] --> SVC
    SVC --> REP[Spring Data JPA Repositories]
    REP --> DB[(PostgreSQL)]
```

Spring Security filters requests before protected controllers are reached; service-level checks additionally enforce domain-specific access rules. The diagram groups these checks for readability.

### Project structure

```text
online-exam-management/
├── Dockerfile
├── compose.yaml
├── .dockerignore
├── pom.xml
├── LICENSE
├── README.md
└── src/
    ├── main/
    │   ├── java/com/exammanagement/onlineexam/
    │   │   ├── config/
    │   │   ├── controller/
    │   │   ├── dto/
    │   │   ├── entity/
    │   │   ├── exception/
    │   │   ├── mapper/
    │   │   ├── repository/
    │   │   ├── security/
    │   │   ├── service/
    │   │   │   └── impl/
    │   │   └── OnlineExamManagementApplication.java
    │   └── resources/
    │       ├── application.properties
    │       └── static/
    │           ├── index.html
    │           ├── style.css
    │           ├── app.js
    │           ├── api.js
    │           ├── demo.js
    │           ├── i18n.js
    │           └── study.svg
    └── test/
        └── java/
```

The frontend is served by Spring Boot; a separate Node.js build or frontend server is not required.

## Domain Model

| Entity | Responsibility |
| --- | --- |
| `User` | Account identity, role, and approval status |
| `Course` | Course information and teacher assignment |
| `CourseEnrollment` | Student membership in a course |
| `Question` | Course question-bank entry |
| `QuestionOption` | Multiple-choice answer option |
| `Exam` | Examination configuration |
| `ExamQuestion` | Association between an exam and a question, including points |
| `ExamAttempt` | Student participation and attempt lifecycle |
| `ExamAnswer` | Saved response and grading information |

Supported question types: `MULTIPLE_CHOICE`, `ESSAY`.

Account statuses: `PENDING`, `APPROVED`, `REJECTED`.

Attempt statuses: `IN_PROGRESS`, `SUBMITTED`, `EXPIRED`.

## Getting Started

Clone the repository and open its root directory in a terminal:

```bash
git clone https://github.com/A1Reza/online-exam-management.git
cd online-exam-management
```

### Option 1: Docker Compose (recommended for local deployment)

**Prerequisites:** Docker Engine or Docker Desktop with Docker Compose v2.

Ensure the database credentials configured in `compose.yaml` match the application's datasource configuration. If your Compose configuration references environment variables, supply their values before starting. Use the existing application administrator initialization settings; Docker does not require changing the account logic.

```bash
docker compose config -q
docker compose up -d --build
docker compose ps
```

Inspect startup logs:

```bash
docker compose logs -f app
```

Open the application at <http://localhost:8080> (or the host port configured in Compose).

Stop the services:

```bash
docker compose down
```

The PostgreSQL named volume preserves data across normal container restarts and recreation. A fresh volume starts with a separate database; existing local PostgreSQL data is not migrated automatically.

> **Warning:** `docker compose down -v` deletes Compose-managed named volumes, including the database volume.

### Option 2: Run locally with Maven or IntelliJ IDEA

**Prerequisites:** JDK 21, Maven (or the project's Maven Wrapper), and a running PostgreSQL instance.

1. Create a PostgreSQL database named `online_exam_management`.
2. Check the datasource URL, username, and password in `src/main/resources/application.properties`. Supply any environment variables referenced by your configuration.
3. Import `pom.xml` as a Maven project in IntelliJ IDEA and select JDK 21.
4. Run `OnlineExamManagementApplication`, or use the terminal command below.

```bash
mvn spring-boot:run
```

To package and run the application:

```bash
mvn clean package
java -jar target/online-exam-management-0.0.1-SNAPSHOT.jar
```

Hibernate is configured to update the database schema. The application initializes its administrator according to the existing `AdminInitializer` configuration. Use the configured credentials rather than publishing passwords in this README.

## API Documentation

| Resource | Default local URL |
| --- | --- |
| Web application | <http://localhost:8080/> |
| Swagger UI | <http://localhost:8080/swagger-ui.html> |
| OpenAPI JSON | <http://localhost:8080/v3/api-docs> |

The API uses JSON request and response bodies where applicable. Protected endpoints require HTTP Basic authentication. In Swagger UI, select **Authorize** and enter the credentials of an approved account with the appropriate role.

### API overview

The backend contains 20 REST controllers exposing 42 mapped operations. The following table highlights representative routes rather than duplicating the complete OpenAPI specification.

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | `/api/auth/register` | Register an account |
| GET | `/api/admin/users` | List users |
| PATCH | `/api/admin/users/{id}/approve` | Approve a user |
| PATCH | `/api/admin/users/{id}/reject` | Reject a user |
| GET | `/api/admin/courses` | List courses |
| POST | `/api/admin/courses` | Create a course |
| GET | `/api/teacher/courses` | List assigned courses |
| GET | `/api/teacher/courses/{courseId}/questions` | List course questions |
| GET | `/api/teacher/courses/{courseId}/exams` | List course exams |
| POST | `/api/teacher/courses/{courseId}/exams` | Create an exam |
| GET | `/api/student/courses` | List enrolled courses |
| GET | `/api/student/courses/{courseId}/exams` | List available exams |
| POST | `/api/student/courses/{courseId}/exams/{examId}/attempts` | Start an attempt |
| GET | `/api/student/attempts/{attemptId}/questions` | Retrieve attempt questions |
| PUT | `/api/student/attempts/{attemptId}/questions/{questionId}/answer` | Save an answer |
| GET | `/api/student/attempts/{attemptId}/status` | Retrieve attempt status |
| POST | `/api/student/attempts/{attemptId}/submit` | Submit an attempt |
| GET | `/api/student/attempts/{attemptId}/result` | Retrieve an exam result |

Example authenticated request (curl prompts for the password):

```bash
curl -u admin http://localhost:8080/api/admin/users
```

## Examination Workflow

1. A user registers and an administrator reviews the account.
2. The administrator creates a course, assigns a teacher, and enrolls students.
3. The teacher creates questions and configures an exam with point values.
4. An eligible student starts an attempt and saves answers during the permitted time.
5. The student submits the attempt, or the server expires it when the deadline passes.
6. Multiple-choice answers are graded automatically; essay answers are graded by the teacher.
7. The student retrieves the result according to the application's result-availability rules.

```mermaid
stateDiagram-v2
    [*] --> IN_PROGRESS
    IN_PROGRESS --> SUBMITTED: Student submits
    IN_PROGRESS --> EXPIRED: Deadline passes
    SUBMITTED --> [*]
    EXPIRED --> [*]
```

### Automatic expiration

`ExamExpirationServiceImpl` runs as a scheduled Spring service. It retrieves overdue in-progress attempts in batches of up to 50, locks the selected records, finalizes missing answers, and marks the attempts as expired within a transaction. This process does not depend on a student's browser remaining connected.

The default fixed delay between scheduler executions is 10 seconds, configurable through `app.exam.expiration-check-delay-ms`. Request-time checks also enforce attempt deadlines.

## Security and Validation

- Stateless HTTP Basic authentication through Spring Security.
- Role-specific API namespaces for administrators, teachers, and students.
- Password encoding and account approval checks.
- Service-level checks for course membership, ownership, and exam access.
- Request validation using Jakarta Bean Validation.
- Transactional persistence and centralized exception handling.
- Exam-content protection and server-side deadline enforcement.

This configuration is intended for local development and demonstration. HTTP Basic authentication should be used over HTTPS when deployed beyond localhost. Do not publish real credentials or expose the database publicly. These deployment recommendations do not require changing the existing application logic for local use.

## Testing

Run the available Maven tests with:

```bash
mvn test
```

For tests that load the application context, ensure the configured PostgreSQL instance is available. The project includes application-context and database user-details service tests. Swagger UI can also be used to exercise the complete API manually.

Suggested end-to-end verification:

- Register and approve teacher and student accounts.
- Create a course, assign its teacher, and enroll a student.
- Create an exam containing both supported question types.
- Start an attempt, save answers, and submit it.
- Verify automatic grading, manual essay grading, and result retrieval.
- Allow another attempt to expire and verify its final status.
- Verify unauthorized role access is rejected and both UI languages work.

This checklist describes recommended verification, not a claim that all tests have passed.

## Troubleshooting

| Issue | What to check |
| --- | --- |
| Database connection failure | PostgreSQL readiness, database name, datasource credentials, and Compose service hostname |
| Port 8080 already in use | Stop the conflicting process or change the host port mapping |
| HTTP 401 | Credentials and account approval status |
| HTTP 403 | Account role and resource access permissions |
| Container fails to start | `docker compose logs app` and `docker compose logs db` |
| Unexpected empty database | Confirm the correct PostgreSQL instance and named volume are in use |

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.

---

## Author

**Reza Asadipour**

- GitHub: [@A1Reza](https://github.com/A1Reza)
- Repository: [Online Exam Management System](https://github.com/A1Reza/online-exam-management)

---

Developed with Java and Spring Boot as a full-stack examination management application.
