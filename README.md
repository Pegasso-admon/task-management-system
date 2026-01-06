# Task Management System

A professional task management system built with Spring Boot following Hexagonal Architecture (Clean Architecture) principles.

## Features

- ✅ **Hexagonal Architecture** - Clean separation of concerns with domain, application, and infrastructure layers
- ✅ **JWT Authentication** - Secure stateless authentication with role-based access control
- ✅ **RESTful API** - Complete CRUD operations for projects and tasks
- ✅ **Database Migrations** - Flyway for version-controlled database schema
- ✅ **API Documentation** - Interactive Swagger/OpenAPI documentation
- ✅ **Docker Support** - Containerized deployment with Docker Compose
- ✅ **Modern Frontend** - React + Vite + TailwindCSS application for interacting with the system
- ✅ **Comprehensive Testing** - Unit and integration tests

## Business Rules Implemented

1. **Project Activation**: A project can only be activated if it has at least one active task.
2. **Ownership**: Only the project owner can modify the project or its tasks.
3. **Immutable History**: Completed tasks cannot be modified.
4. **Soft Delete**: All data deletions are logical (soft delete).
5. **Audit Trail**: Key actions (activation, completion) generate audit logs.
6. **Notifications**: Key actions trigger system notifications.

## Technology Stack

- **Java 21**
- **Spring Boot 3.2.1**
- **Spring Security** with JWT
- **Spring Data JPA** with Hibernate
- **PostgreSQL** (production) / H2 (testing)
- **Flyway** for database migrations
- **Springdoc OpenAPI** for API documentation
- **Lombok** for reducing boilerplate
- **Maven** for dependency management
- **Docker & Docker Compose**

## Prerequisites

- Java 21 or higher
- Maven 3.9+
- Docker and Docker Compose (for containerized deployment)
- PostgreSQL 15+ (if running locally without Docker)

## Quick Start Guide

Follow these steps to get the project running in minutes:

### 1. Prerequisites
Ensure you have **Docker** and **Docker Compose** installed on your system.

### 2. Clone and Setup
Open your terminal and run:

```bash
# Clone the repository (if you haven't already)
git clone <repository-url>
cd task-management-system

# Build and start the services
sudo docker-compose up -d --build
```

### 3. Verification
Wait for a moment (approx. 30-60 seconds) for all services to start. Then verify access:

- **Frontend Application**: [http://localhost:3000](http://localhost:3000)
- **Backend API**: [http://localhost:8080](http://localhost:8080)
- **API Documentation**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### 4. Login Credentials
Use the pre-configured Dev account to explore all features:
- **Username**: `devops`
- **Password**: `SuperSecretPassword123`

> **Technical Note**: The database runs on port **5433** to prevent conflicts with any local PostgreSQL instance you might have running on the default port 5432.
> If running the application locally (without Docker app), ensure `application.yml` points to the correct port (5433 if connecting to container DB, or 5432 if using local service).

### Running Locally

1. Start PostgreSQL database
2. Update `application.yml` with your database credentials
3. Run the application:

```bash
./mvnw spring-boot:run
```

## API Documentation

Once the application is running, access the Swagger UI at:

```
http://localhost:8080/swagger-ui.html
```

## Authentication

### Register a New User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe",
    "email": "john@example.com",
    "password": "securePassword123"
  }'
```

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe",
    "password": "securePassword123"
  }'
```

The response will include a JWT token. Use this token in the `Authorization` header for subsequent requests:

```bash
Authorization: Bearer <your-jwt-token>
```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user

### Projects
- `GET /api/projects` - List all projects
- `GET /api/projects/{id}` - Get project by ID
- `POST /api/projects` - Create new project
- `PUT /api/projects/{id}` - Update project
- `DELETE /api/projects/{id}` - Delete project
- `POST /api/projects/{id}/activate` - Activate project
- `POST /api/projects/{id}/draft` - Revert project to draft (Owner only)

### Tasks
- `GET /api/tasks` - List all tasks
- `GET /api/tasks/{id}` - Get task by ID
- `POST /api/tasks` - Create new task
- `PUT /api/tasks/{id}` - Update task
- `DELETE /api/tasks/{id}` - Delete task
- `POST /api/tasks/{id}/complete` - Complete task

## Database

The application uses Flyway for database migrations. Migrations are located in `src/main/resources/db/migration/`.

### Seed Data

The application includes seed data with:
- **DevOps User (Recommended)**: `devops` / `SuperSecretPassword123`
- **Admin User**: `admin` / `password` (Note: Default seed password might be incompatible)
- **Sample Data**: 2 projects ("Website Redesign", "Mobile App") with various tasks.

## Testing

Run all tests:

```bash
./mvnw test
```

Run integration tests:

```bash
./mvnw verify
```

## Architecture

This project follows the Hexagonal Architecture pattern:

```
├── domain/                 # Business logic and entities
│   ├── model/             # Domain models (User, Project, Task)
│   ├── port/              # Interfaces (in/out ports)
│   └── exception/         # Domain exceptions
├── application/           # Use cases and application services
│   ├── service/           # Service implementations
│   └── dto/               # Application DTOs
├── infrastructure/        # External adapters
│   ├── adapter/
│   │   ├── in/web/       # REST controllers
│   │   └── out/          # Persistence, security adapters
│   └── config/           # Spring configuration
└── shared/               # Shared utilities
    └── security/         # JWT and security utilities
```

## Configuration

Key configuration properties in `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/taskdb
    username: taskuser
    password: taskpass
  
jwt:
  secret: ${JWT_SECRET}
  expiration: 86400000  # 24 hours
```

## Environment Variables

- `JWT_SECRET` - Secret key for JWT token signing
- `JWT_EXPIRATION` - Token expiration time in milliseconds
- `SPRING_DATASOURCE_URL` - Database connection URL
- `SPRING_DATASOURCE_USERNAME` - Database username
- `SPRING_DATASOURCE_PASSWORD` - Database password

## Development

### Running with Dev Profile

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

This enables:
- H2 console at `/h2-console`
- Detailed SQL logging
- Debug logging

## License

This project is licensed under the MIT License.

## Author

Developed as part of a Spring Boot + Hexagonal Architecture assessment.

## Repair helper script

- **File:** `scripts/repair_docker_compose.sh`
- **Purpose:** Interactive helper to diagnose and fix common `docker-compose` issues where Compose references images or container metadata that no longer exist (errors like `KeyError: 'ContainerConfig'`). The script can optionally create a backup of the Postgres volume before making destructive changes.
- **Usage:**
  - Make the script executable and run it with sudo:
    ```bash
    chmod +x scripts/repair_docker_compose.sh
    sudo bash scripts/repair_docker_compose.sh
    ```
- **What it does:**
  - Lists containers and images, looks for the problematic image SHA, offers to back up the `postgres_data` volume to `docker_backups/`, and interactively removes problematic containers/images with your confirmation.
- **Precautions:**
  - The script writes backups to `docker_backups/` as `.tar.gz`. Do NOT commit backup files to git.
  - Add the following to your `.gitignore` if not present:
    ```gitignore
    docker_backups/*.tar.gz
    ```
  - The script asks for confirmation before deleting anything.
