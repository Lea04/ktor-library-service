# Library Service Frontend

The frontend for the Library Service, built with **Vue 3**, **Vite**, and **Bootstrap**. It provides a user-friendly interface to manage books, categories, and customers, interacting with the Ktor-based backend API.

## Tech Stack

- **Framework:** Vue 3 (Composition API)
- **Build Tool:** Vite
- **Language:** TypeScript
- **State Management:** Pinia
- **Styling:** Bootstrap 5 & Bootstrap Icons
- **HTTP Client:** Axios
- **Internationalization:** vue-i18n
- **Routing:** Vue Router
- **Testing:** Vitest (Unit) & Playwright (E2E)

## Features

- **Book Management:** Browse, create, edit, and delete books.
- **Category Management:** Manage book categories.
- **Customer Management:** Maintain customer records.
- **Authentication:** Secure login and session management using JWT.
- **Localization:** Multi-language support (German/English) using `vue-i18n`.
- **Structured Error Handling:** Uses stable error codes (e.g., `BOOK_NOT_FOUND`) from the backend, translated via a central Axios interceptor.
- **Offline Detection:** Automatic detection of connection loss with UI notifications.
- **Performance:** Optimized through Bundle Splitting (Lazy Loading) for routes.

## Prerequisites

- **Node.js** (Version 20 or higher recommended)
- **npm** (comes with Node.js)

## Setup & Installation

1. **Navigate to the frontend directory:**
   ```bash
   cd frontend
   ```

2. **Install dependencies:**
   ```bash
   npm install
   ```

3. **Environment Configuration:**
   Create a `.env` file (or use the existing one) in the `frontend` root:
   ```env
   VITE_API_URL=http://localhost:8080/api
   ```

## Available Scripts

### Development
Start the development server with Hot Module Replacement (HMR) at [http://localhost:5173](http://localhost:5173):
```bash
npm run dev
```

### Build
Compile and minify for production:
```bash
npm run build
```

### Preview
Locally preview the production build (runs on port 3000):
```bash
npm run preview
```

### Testing
- **Unit Tests (Vitest):**
  ```bash
  npm run test:unit
  ```
- **E2E Tests (Playwright):**
  ```bash
  npm run test:e2e
  ```

### Linting
- **Check for issues:**
  ```bash
  npm run lint
  ```
- **Fix issues automatically:**
  ```bash
  npm run lint:fix
  ```

## Testing Implementation

The project includes a robust testing setup. While the primary focus of the assignment was the backend, the frontend includes exemplary tests to demonstrate architectural testability:
- **Stores:** Authentication logic verification (`auth.spec.ts`).
- **Services:** API request and error handling validation (`authService.spec.ts`).
- **Components:** UI interaction tests (`LoginView.spec.ts`).
- **Utilities:** Helper function validation (`debounce.spec.ts`).

## Planned Optimizations

- **Refresh Tokens:** Implementation of automatic token renewal to improve user session persistence.
- **Caching:** State-level caching in Pinia to reduce redundant API calls and improve navigation speed.
- **Advanced Localization:** Automated date and currency formatting based on the selected locale (e.g., DD.MM.YYYY vs. MM/DD/YYYY).

## Context: Frontend Extension

This frontend was developed as an intentional extension to the original backend-focused assignment. Its purpose is to provide an end-to-end representation of the library service, validating the RESTful API's ergonomics, data flow, and usability under realistic interaction conditions.

