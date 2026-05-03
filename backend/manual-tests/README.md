# Manual API Testing with .http files

This directory contains `.http` files for testing the API endpoints using the **IntelliJ HTTP Client**.

## How to use

1. **Start the Backend**: Ensure the Ktor server is running. 
2. **Authentication & Variables**:
   - Every test file (e.g., `books/bookTests.http`) now contains a **Login as Admin** request at the top.
   - Execute this login request first.
   - The `auth_token` is automatically saved as a global variable.
3. **Execute Requests**:
   - You can now run any other request in that file. They all use `{{auth_token}}` automatically.

## Test Files

- `auth/`: Login and token generation.
- `books/`: CRUD operations for books.
- `categories/`: CRUD operations for categories.
- `customers/`: CRUD operations for customers.
