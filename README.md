# ZIVORA - Fashion E-commerce

ZIVORA is a full-stack fashion storefront built with React and Spring Boot. The current application demonstrates product browsing, customer authentication, a browser-persisted cart, Cash on Delivery checkout, and customer order history.

## Technology stack

- **Frontend:** HTML5, CSS3, JavaScript, React 19, JSX, Vite 6
- **Backend:** Java 25, Spring Boot 4.1.1, Spring MVC
- **Security:** Spring Security, JWT (JJWT), BCrypt
- **Persistence:** Spring Data JPA, Hibernate, MySQL
- **Build and tests:** Maven Wrapper, JUnit, Mockito, Spring Boot Test, MockMvc

## Current feature scope

- Browse and filter a sample product catalog.
- Sign up and sign in; passwords are hashed with BCrypt and successful authentication returns a JWT.
- Keep cart contents in the browser's `localStorage`.
- Submit Cash on Delivery orders and view order history.
- Restrict order retrieval to the authenticated customer.

The sample catalog is currently defined in the Java service rather than loaded from the database. Cart persistence is browser-local, and online payment, seller management, and other domain models are not connected to complete user workflows yet.

## Prerequisites

- JDK 25
- Node.js and npm
- MySQL 8 or compatible server

Create the local database before running the backend:

```sql
CREATE DATABASE zivora01;
```

Configure these environment variables in PowerShell. Use your own local MySQL credentials and a private JWT signing key of at least 32 bytes; do not commit real credentials.

```powershell
$env:ZIVORA_DB_URL = "jdbc:mysql://localhost:3306/zivora01"
$env:ZIVORA_DB_USERNAME = "root"
$env:ZIVORA_DB_PASSWORD = "<your local MySQL password>"
$env:ZIVORA_JWT_SECRET = "<private random signing key, at least 32 bytes>"
```

## Build and test

Run the backend tests from the project root:

```powershell
.\mvnw.cmd test
```

Install frontend dependencies and build the React app:

```powershell
Set-Location frontend
npm ci
npm run build
```

The Vite build writes static assets to `src/main/resources/static`, where Spring Boot can serve them.

## Run locally

In one terminal, from the project root, start the Spring Boot backend:

```powershell
.\mvnw.cmd spring-boot:run
```

In a second terminal, start the Vite development server:

```powershell
Set-Location frontend
npm run dev
```

Open the local URL printed by Vite. Its configuration proxies `/api` and `/auth` requests to the backend on port 8080.

## API overview

| Method | Route | Purpose |
|---|---|---|
| `GET` | `/api/status` | Backend status message |
| `GET` | `/api/products` | Product catalog |
| `GET` | `/api/products/{id}` | Product details |
| `POST` | `/auth/signup` | Create a customer account |
| `POST` | `/auth/login` | Authenticate a customer |
| `POST` | `/api/orders` | Place an authenticated COD order |
| `GET` | `/api/orders` | List the authenticated customer's orders |
| `GET` | `/api/orders/{orderNumber}` | Read an owned order |

## Test evidence

The backend test suite has been run locally with Java 25.0.2 and MySQL 8.0.45: 8 tests passed with no failures. The Vite production build also completed successfully. These checks do not replace browser end-to-end testing.
