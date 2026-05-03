# Backend Module

This project implements a RESTful web service for a simple online library application.  
It was developed as part of a practical assignment and focuses on clean architecture, secure authentication, and reliable data handling.

## Tech Stack
The backend is built using modern Kotlin technologies:
- **Ktor**: A lightweight, asynchronous framework for building connected systems.
- **Exposed**: A JetBrains SQL framework that provides type-safe database access (DSL & DAO).
- **PostgreSQL**: A robust relational database for persistent storage.
- **JWT (JSON Web Tokens)**: Used for secure, stateless authentication.
- **BCrypt**: Industry-standard algorithm for secure password hashing.
- **CORS**: Pre-configured to support local Vue.js development (Port 5173).


The server will start at `http://localhost:8080`.

## Architecture Decisions

### API Design: PUT vs. PATCH
While `PATCH` is the standard method for partial updates and is highly effective for reducing payload sizes in large resources, this project intentionally uses `PUT` for all update operations.
- **Trade-off Decision**: We acknowledge that `PATCH` is useful for partial updates, but chose `PUT` to keep the initial implementation simple and maintainable.
- **Complexity**: Implementing `PATCH` requires handling "optional" presence of fields, which adds significant complexity to the service and repository layers that was not required for the current scope of the Library Service.

### Error Handling & API Communication

The project uses a structured approach to communicate errors between the backend and the frontend:

- **Backend (Sealed Classes):** Internally, the service layer uses Kotlin `sealed classes` (e.g., `BookResult`) to represent all possible outcomes of an operation in a type-safe manner.
- **API (Error Codes):** These internal states are mapped in the `Routes` layer to a standardized `ErrorResponse` object. Instead of fragile text messages, the API sends stable **Error Codes** (e.g., `BOOK_NOT_FOUND`, `INVALID_PARAMETERS`).
- **Frontend (i18n):** The Vue.js frontend uses an Axios-Interceptor to catch these codes and map them to localized strings via `vue-i18n`, ensuring a consistent and multilingual user experience.

### Resilience Patterns
While not implemented in this project's current scope, implementing resilience patterns (Circuit Breaker, Retries, Timeouts) is recommended for production-grade systems to ensure stability and reliability.


### Feature-Based Architecture (Vertical Slicing) & Layering
The backend is organized primarily by **features** (e.g., books, categories, customers) rather than technical layers alone. This approach, often called **Vertical Slicing**, ensures high cohesion. Within each feature package, a clean layered structure is maintained:
- **Routes**: Handles HTTP requests, extracts parameters, and calls the appropriate service methods.
- **Services**: Contains the core logic of the application, such as validation and data normalization.
- **Repositories**: Responsible for direct interaction with the database using the Exposed framework.
- **Models**: Defines the data structure for API requests and responses (DTOs).
- **Entities**: Defines the database schema and mapping using the Exposed framework.

### Asynchronous & Non-blocking
The project is built around **Kotlin Coroutines**. By using `newSuspendedTransaction(Dispatchers.IO)`, we ensure that database operations do not block the request-handling threads.

### Error Handling
The project uses a hybrid approach to error handling:
- **Centralized Handling**: The `StatusPages` plugin catches unexpected exceptions (e.g., database connection issues, validation failures) and converts them into structured JSON responses.
- **Explicit Route Handling**: Expected business logic results (e.g., "Book not found", "Invalid Parameters") are handled directly within the route files using `when` expressions for precise control over status codes and messages.

## Build & Deployment
The backend includes a multi-stage `Dockerfile`:
1. **Build Stage**: Uses Gradle to compile the code and create a fat JAR.
2. **Run Stage**: Uses a lightweight JRE image to execute the application.

To build the image manually:
```bash
docker build -t ktor-library-backend -f backend/Dockerfile .
```

## Testing
The project ensures reliability through automated integration tests that cover the entire stack from the HTTP layer down to the database.

### Endpoint Testing (Integration Tests)
The API endpoints are currently tested using **Integration Tests**:
- **Ktor Test Engine**: Uses `testApplication` to test API routes without a real HTTP server, but with full application logic.
- **In-Memory Database**: An isolated **H2 in-memory database** is used during tests to ensure speed and independence from the production PostgreSQL instance.
- **Authentication**: Tests simulate the login flow and use JWT tokens for protected endpoints.

### Run Tests
```bash
./gradlew :backend:test
```

## Code Style & Linting
This project follows the official [Kotlin Style Guide](https://kotlinlang.org/docs/coding-conventions.html). To ensure consistency, we use **ktlint** for automated checking and formatting.

*Note: The linter is configured to avoid wildcard imports and enforces explicit naming for all imported classes and functions.*

For the executable commands, please refer to the **Quality & Linting** section in the [root README.md](../README.md).

## Useful Development Commands
All commands should be executed from the **project root** using the Gradle Wrapper.

| Task | Command | Description |
| :--- | :--- | :--- |
| **Start Server** | `$env:JDBC_URL="..."; $env:DB_USER="..."; $env:DB_PASSWORD="..."; $env:JWT_SECRET="..."; $env:JWT_ISSUER="..."; $env:JWT_AUDIENCE="..."; ./gradlew :backend:run` | Runs the Ktor backend locally with env vars. |
| **Run Tests** | `./gradlew :backend:test` | Executes all automated integration tests. |
| **Check Style** | (See root README) | Verifies code against Kotlin Style Guide. |
| **Format Code** | (See root README) | Automatically fixes code style violations. |
| **Full Build** | `./gradlew build` | Compiles and tests the entire project. |

## API Overview
All endpoints are prefixed with `/api/`. 

The backend provides a full **OpenAPI Specification**. For interactive testing, visit the **Swagger UI** while the server is running:
- **Swagger UI**: [http://localhost:8080/swagger](http://localhost:8080/swagger)
- **OpenAPI YAML**: [http://localhost:8080/openapi](http://localhost:8080/openapi)
*Note: For all update operations, we intentionally use `PUT` instead of `PATCH`. See [API Design: PUT vs. PATCH](#api-design-put-vs-patch) for details.*

### Authentication
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/login` | `POST` | No | Authenticate and receive a JWT. |

### Books
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/books` | `GET` | No | List all books (with pagination & filters). |
| `/api/books` | `POST` | Yes | Create a new book. |
| `/api/books/{id}`| `GET` | No | Get details of a single book. |
| `/api/books/{id}`| `PUT` | Yes | Update an existing book. |
| `/api/books/{id}`| `DELETE` | Yes | Remove a book. |

**Query Parameters (GET):** `page`, `size`, `title`, `author`

### Categories
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/categories`| `GET` | No | List all categories. |
| `/api/categories`| `POST` | Yes | Create a new category. |
| `/api/categories/{id}`| `GET` | No | Get details of a single category. |
| `/api/categories/{id}`| `PUT` | Yes | Update an existing category. |
| `/api/categories/{id}`| `DELETE` | Yes | Remove a category. |

**Query Parameters (GET):** `page`, `size`, `name`

### Customers
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/customers` | `GET` | Yes | List all registered customers. |
| `/api/customers` | `POST` | Yes | Register a new customer. |
| `/api/customers/{id}`| `GET` | Yes | Get details of a single customer. |
| `/api/customers/{id}`| `PUT` | Yes | Update customer information. |
| `/api/customers/{id}`| `DELETE` | Yes | Remove a customer account. |

**Query Parameters (GET):** `page`, `size`, `name`, `email`

For manual testing and examples of request bodies, refer to the `.http` files in the `manual-tests` directory.
