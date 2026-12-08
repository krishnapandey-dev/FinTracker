# FinTracker — Modern Personal Finance Management Platform

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-blue.svg)](https://react.dev/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind-3.4-38bdf8.svg)](https://tailwindcss.com/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791.svg)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

**FinTracker** is a full-stack, enterprise-grade personal finance application built with modern software architecture principles. It empowers users to track income, expenses, set category budgets, and analyze spending trends using interactive charts and reports.

---

## 🌟 Architecture & Features

### 🚀 Backend Features (`fintracker-api`)
* **Java 21 & Spring Boot 3.3**: Leverages modern Java syntax (Records, Pattern Matching) and Spring Security 6.
* **JWT Authentication**: Implements Access & Refresh Tokens, persistent session management, and per-device revocation.
* **PostgreSQL Database**: Replaced legacy MySQL with PostgreSQL, utilizing Spring Data JPA, spatial indexing, and soft deletes.
* **Domain Driven Clean Code**: DTO pattern, MapStruct mappers, global `@RestControllerAdvice` error responses.
* **Automated Seeding & Auditing**: Default categories auto-seeded on startup; JPA auditing for `createdAt`/`updatedAt`.
* **API Documentation**: Interactive Swagger / OpenAPI documentation available out-of-the-box.
* **CSV Export**: Streamed report generation with custom date filters.

### 🎨 Frontend Features (`fintracker-client`)
* **React 18 & Vite**: Built for high performance with lightning-fast HMR and small bundle size.
* **Tailwind CSS & Glassmorphism**: Premium dark-mode UI with sleek gradients, micro-animations, and responsive cards.
* **Interactive Data Visualization**: Charts powered by **Recharts** (Income vs Expense bar chart, category donut breakdown).
* **TanStack Query (React Query)**: Automated caching, background refetching, and mutation management.
* **Form Validation**: React Hook Form with Zod schema validation.

---

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| **Backend Framework** | Java 21, Spring Boot 3.3.2 |
| **Security** | Spring Security 6, JWT (`jjwt` 0.12.6), BCrypt |
| **Database** | PostgreSQL 16, Spring Data JPA, Hibernate 6 |
| **Frontend Framework** | React 18, Vite |
| **Styling & UI** | Tailwind CSS 3.4, Lucide Icons, Framer Motion |
| **State & Fetching** | TanStack Query v5, Axios |
| **Charts** | Recharts 2.12 |
| **DevOps & Containers**| Docker, Docker Compose, Nginx |

---

## 📁 Repository Structure

```
FinTracker/
├── fintracker-api/              # Spring Boot 3 backend application
│   ├── src/main/java/com/krishna/fintracker/
│   │   ├── config/              # Security, Web, OpenAPI, MDC logging
│   │   ├── controller/          # REST Endpoints (Auth, Txn, Budget, Category, Report)
│   │   ├── dto/                 # Request/Response Records
│   │   ├── entity/              # JPA Entities (User, Transaction, Budget, Category)
│   │   ├── repository/          # Spring Data JPA Repositories
│   │   ├── security/            # JWT Service & UserDetails implementation
│   │   └── service/             # Business Logic & Implementations
│   ├── Dockerfile
│   └── pom.xml
│
├── fintracker-client/           # React 18 + Vite frontend application
│   ├── src/
│   │   ├── components/          # Reusable UI Primitives & Charts
│   │   ├── context/             # AuthContext
│   │   ├── pages/               # Dashboard, Transactions, Categories, Budgets, Reports
│   │   ├── services/            # Axios API layer
│   │   └── styles/              # Tailwind directives & CSS design tokens
│   ├── Dockerfile
│   └── vite.config.js
│
├── docker-compose.yml           # Multi-container orchestrator
└── README.md
```

---

## ⚡ Quick Start with Docker

You can launch the entire stack (PostgreSQL + Spring Boot API + React Client) with a single command:

```bash
# Clone the repository
git clone https://github.com/krishnapandey/FinTracker.git
cd FinTracker

# Start containers
docker-compose up --build
```

Access the applications at:
- 🌐 **Frontend Client**: `http://localhost:3000`
- ⚙️ **Backend API**: `http://localhost:8080`
- 📑 **Swagger API Docs**: `http://localhost:8080/swagger-ui.html`

---

## 💻 Manual Local Development

### 1. Database Setup
Ensure PostgreSQL is running locally and create the database:
```sql
CREATE DATABASE fintracker_db;
```

### 2. Run Backend (`fintracker-api`)
```bash
cd fintracker-api
./mvnw spring-boot:run
```

### 3. Run Frontend (`fintracker-client`)
```bash
cd fintracker-client
npm install
npm run dev
```
Open `http://localhost:5173` in your browser.

---

## 📜 API Documentation Summary

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `POST` | `/api/v1/auth/register` | Register new user | Public |
| `POST` | `/api/v1/auth/login` | Authenticate & obtain tokens | Public |
| `POST` | `/api/v1/auth/refresh` | Rotate refresh token | Public |
| `GET` | `/api/v1/dashboard/summary` | Get financial metrics & charts | Bearer Token |
| `GET` | `/api/v1/transactions` | Paginated transactions list | Bearer Token |
| `POST` | `/api/v1/transactions` | Create income/expense | Bearer Token |
| `GET` | `/api/v1/categories` | Custom & default categories | Bearer Token |
| `GET` | `/api/v1/budgets` | Current month category budgets | Bearer Token |
| `GET` | `/api/v1/reports/export/csv`| Download CSV report | Bearer Token |

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for details.
