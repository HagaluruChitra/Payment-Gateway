# Payment Gateway

A full-stack merchant payment gateway platform with a Spring Boot REST API, React dashboard, MySQL persistence, JWT authentication, API-key authorization, payment idempotency, transaction tracking, refunds, webhooks, and audit logs.

## Architecture

```text
React Dashboard -> Spring Boot REST API -> Spring Data JPA -> MySQL
                         |
                    JWT + API Keys
```

The repository is organized by application layer:

- `backend/Db/` - relational database schema
- `backend/src/main/java/` - Spring Boot API, domain, security, and business logic
- `backend/src/test/` - backend tests
- `frontend/src/` - React dashboard and API clients
- Root Docker files - local full-stack deployment

## Features

- Merchant registration, login, profile, and account status management
- JWT-based stateless authentication with BCrypt password hashing
- Test and production API-key generation, rotation, activation, and revocation
- Idempotent payment creation with API-key validation
- Payment search, retrieval, status transitions, and cancellation
- Gateway transaction lifecycle tracking
- Full and partial refund validation with refund limits
- Webhook and audit-log records
- Swagger/OpenAPI documentation
- Dashboard metrics, charts, filtering, pagination, and operational views

## Technology Stack

### Backend

- Java 17 and Spring Boot 3.5.6
- Spring MVC, Spring Data JPA, Hibernate, and Spring Security
- MySQL 8 with H2 test support
- JJWT, BCrypt, Jakarta Validation, Lombok, and Springdoc OpenAPI

### Frontend

- React 19 and Vite
- React Router, Axios, React Hook Form, React Hot Toast
- Tailwind CSS, Lucide React, and Recharts

### Deployment

- Docker Compose
- MySQL 8
- Multi-stage Maven and Node builds
- Nginx Alpine for the production frontend

## Run With Docker

Prerequisite: Docker Desktop.

```powershell
docker compose up --build -d
```

Services:

- Frontend: `http://localhost:3000`
- Backend API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- MySQL: `localhost:3306`

Copy `.env.example` to `.env` and replace development secrets before using the application outside a local environment.

## Run Locally

### Backend

```powershell
cd backend
./mvnw.cmd test
./mvnw.cmd spring-boot:run
```

### Frontend

```powershell
cd frontend
npm ci
npm run dev
```

## Project History

The local history is organized into implementation milestones:

1. Database schema, entities, and repositories
2. Merchant API and authentication
3. JWT security and API-key lifecycle
4. Payments, transactions, refunds, webhooks, and validation
5. React dashboard and operational views
6. Dockerized full-stack deployment

See [CONTRIBUTING.md](CONTRIBUTING.md) for the commit convention and [CHANGELOG.md](CHANGELOG.md) for the milestone record.

## Security Note

Do not commit real passwords, JWT secrets, API keys, or production environment files. Use environment variables and a managed secrets solution for deployment.