# 🐳 Docker Deployment Guide — Payment Gateway Full Stack

This guide provides instructions on building, running, and managing the containerized Payment Gateway full-stack application (Spring Boot 3 Backend, React 19 Frontend, and MySQL 8 Database) using Docker and Docker Compose.

---

## 📁 Docker Configuration Structure

```
├── docker-compose.yml           # Root orchestration for all 3 services
├── .env.example                 # Environment variables template
├── DOCKER.md                    # This deployment guide
│
├── demo/                        # Spring Boot 3 Backend Directory
│   ├── Dockerfile               # Multi-stage build (Maven + Eclipse Temurin 17 JRE)
│   └── .dockerignore            # Build artifacts exclusions
│
└── frontend/                    # React 19 Frontend Directory
    ├── Dockerfile               # Multi-stage build (Node 20 + Nginx Alpine)
    ├── nginx.conf               # Nginx reverse proxy & SPA routing config
    └── .dockerignore            # node_modules and dist exclusions
```

---

## 🚀 Quick Start (One-Command Launch)

### 1. Prerequisites
Ensure you have **Docker Desktop** installed and running on your system.
* [Download Docker Desktop](https://www.docker.com/products/docker-desktop/)

### 2. Launch All Services
From the root workspace directory (`c:\Users\Hagaluru Chitra\Downloads\demo`), run:

```bash
docker compose up --build -d
```

This will:
1. Start the **MySQL 8** database container with automatic healthchecks.
2. Build the **Spring Boot 3** backend image and wait for MySQL to become healthy before starting.
3. Build the **React 19** frontend image and serve it via **Nginx**.
4. Create the isolated bridge network `payment-network` and persistent volume `mysql_data`.

---

## 🌐 Access Points

| Service | URL | Description |
| :--- | :--- | :--- |
| **React 19 Frontend Dashboard** | [`http://localhost:3000`](http://localhost:3000) | Merchant Admin UI (Dark Theme) |
| **Spring Boot REST API** | [`http://localhost:8080`](http://localhost:8080) | Backend REST Endpoints |
| **OpenAPI / Swagger UI** | [`http://localhost:8080/swagger-ui/index.html`](http://localhost:8080/swagger-ui/index.html) | Interactive API Testing & Docs |
| **OpenAPI JSON Spec** | [`http://localhost:8080/v3/api-docs`](http://localhost:8080/v3/api-docs) | Raw OpenAPI schema |
| **MySQL Database** | `localhost:3306` | MySQL server (User: `root`, Pass: `rootpassword`) |

---

## 🛠️ Common Docker Commands

### View Running Containers & Health
```bash
docker compose ps
```

### View Live Logs
```bash
# All services
docker compose logs -f

# Backend only
docker compose logs -f backend

# Frontend only
docker compose logs -f frontend

# Database only
docker compose logs -f mysql
```

### Stop All Services
```bash
docker compose down
```

### Stop All Services and Delete Volumes (Fresh Database Reset)
```bash
docker compose down -v
```

### Rebuild a Specific Service
```bash
# Rebuild backend after Java code changes
docker compose up --build -d backend

# Rebuild frontend after React code changes
docker compose up --build -d frontend
```

---

## ⚙️ Container Architecture Details

### 1. Backend Dockerfile (`demo/Dockerfile`)
* **Stage 1 (Builder)**: `maven:3.9.6-eclipse-temurin-17-alpine` downloads dependencies (`dependency:go-offline`) and compiles the executable JAR with `mvn clean package -DskipTests`.
* **Stage 2 (Runtime)**: `eclipse-temurin:17-jre-alpine` runs the JAR as a non-root `spring` user with optimized memory settings (`-Xms256m -Xmx512m`).

### 2. Frontend Dockerfile (`frontend/Dockerfile`)
* **Stage 1 (Builder)**: `node:20-alpine` runs `npm install` and compiles the Vite + Tailwind bundle to `/app/dist`.
* **Stage 2 (Server)**: `nginx:alpine` copies `/app/dist` into `/usr/share/nginx/html` and uses `nginx.conf` to handle client-side React Router navigation.

### 3. MySQL Container (`mysql:8.0`)
* Automatically mounts a persistent volume `mysql_data` so data persists across container restarts.
* Runs a healthcheck with `mysqladmin ping` ensuring Spring Boot only attempts connection once the database is fully initialized.
