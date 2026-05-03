# Library Service (Ktor & Vue.js)

The **Library Service** is a full-stack application with a backend built using Ktor (Kotlin) and a frontend developed with Vue (TypeScript).
It provides basic CRUD functionality for managing books, categories, and customers, and uses JWT for authentication.

> **Note on Frontend Extension:** The development of a frontend was not part of the initial assignment. I intentionally added it as an extension to provide an end-to-end representation of the service. Please note that while functional, the frontend is a bonus addition and may not be 100% polished or "perfect" in every detail.

## Project Structure

- **[frontend](/frontend)**: Vue 3 application with Vite and Bootstrap.
- **[backend](/backend)**: Ktor server with PostgreSQL integration and JWT authentication.
- **[manual-tests](/backend/manual-tests)**: API test scripts.

## Prerequisites

- **Java 21** (check with `java -version`)
- **Docker & Docker Compose** (for the database and backend container)
- **Git** (to clone the repository)
- **IDE:** IntelliJ IDEA is recommended (especially for running the `.http` test scripts)

## Features

Here is an overview of the main features of this project:

| Name | Description |
|------|--------------|
| **Swagger UI** | Interactive API documentation for easy testing. |
| **ktlint** | Automated Kotlin linting and formatting for consistent code style. |
| **CRUD API** | Full management of books, categories, and customers. |
| **Validation** | Automatic validation of input data (e.g., emails). |
| **Exposed SQL** | Type-safe database access with Kotlin. |
| **HTTP Tests** | Integrated test scripts with automatic token management. |
| [CORS](https://start.ktor.io/p/io.ktor/server-cors) | Pre-configured to allow connections from Vue.js (Port 5173). |
| [Status Pages](https://start.ktor.io/p/io.ktor/server-status-pages) | Central exception handling for clean error messages. |
| **Error Codes** | Stable communication between Backend and Frontend via unique codes (e.g., `BOOK_NOT_FOUND`). |
| **Localization** | Multi-language support (German/English) in the frontend. |


## Quick Start

There are two ways to start the project:

### Option A: Everything in Docker (Recommended)
This starts the database, the backend, and the frontend in isolated containers. Ideal for the first start or to simulate the production environment.

1. **Start:**
   ```bash
   docker-compose up -d --build
   ```
2. **Access:**
   - **Frontend:** `http://localhost:80`
   - **Backend API:** `http://localhost:8080`
   - **Swagger UI:** `http://localhost:8080/swagger`
   - **Database:** `localhost:5432`

### Option B: Hybrid (Database in Docker, Backend/Frontend local)
This is the best option for active development, as you can change the code and restart immediately without rebuilding the containers.

1. **Start Database:**
   ```bash
   docker-compose up -d postgres
   ```

2. **Run Backend locally:**
   
   **PowerShell (Windows):**
   ```powershell
   $env:JDBC_URL="jdbc:postgresql://localhost:5432/library_db"; $env:DB_USER="ktor_user"; $env:DB_PASSWORD="ktor_password"; $env:JWT_SECRET="change-secret-key-here"; $env:JWT_ISSUER="http://localhost:8080"; $env:JWT_AUDIENCE="http://localhost:8080"; ./gradlew :backend:run
   ```

   **Bash (Linux/macOS):**
   ```bash
   JDBC_URL=jdbc:postgresql://localhost:5432/library_db \
   DB_USER=ktor_user \
   DB_PASSWORD=ktor_password \
   JWT_SECRET=change-secret-key-here \
   JWT_ISSUER=http://localhost:8080 \
   JWT_AUDIENCE=http://localhost:8080 \
   ./gradlew :backend:run
   ```

3. **Run Frontend locally:**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Access at: `http://localhost:5173`



## Quality & Linting

To maintain code quality, the backend uses **ktlint**. You can run these commands from the root:

- **Check Style:** `./gradlew :backend:ktlintCheck`
- **Format Code:** `./gradlew :backend:ktlintFormat`

## Access & Credentials
(normally secret I know)
### Database
- **User:** `ktor_user`
- **Password:** `ktor_password`
- **Database:** `library_db`
- **Port:** `5432`

### Default Admin user
- **Email:** `admin@library.com`
- **Password:** `admin`

## Documentation & Useful Links

The project features a full **OpenAPI Specification**, providing a standardized description of all endpoints.

### How to Access
Once the server is running, you can access the documentation here:
- **Interactive Swagger UI**: [http://localhost:8080/swagger](http://localhost:8080/swagger) 
- **OpenAPI Spec (YAML)**: [http://localhost:8080/openapi](http://localhost:8080/openapi)

### Internal Resources
- **[API Testing](/backend/manual-tests)**: Manual HTTP test scripts.
- **[Backend README](/backend/README.md)**: Technical details about the Ktor server.
- **[Frontend README](/frontend/README.md)**: Technical details about the Vue application.

### API Endpoints (when running)
- **[Swagger UI](http://localhost:8080/swagger)**: Interactive API documentation.
- **[OpenAPI Spec](http://localhost:8080/openapi)**: Raw API definition.

### External Resources
- **[Ktor Documentation](https://ktor.io/docs/home.html)**: Official documentation for the Ktor framework.
- **[Exposed Framework](https://github.com/JetBrains/Exposed)**: Documentation for the SQL library used in this project.
- **[PostgreSQL Docs](https://www.postgresql.org/docs/)**: Reference for the database system.

