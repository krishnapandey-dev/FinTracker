# FinTracker — Technical Architecture & Project Documentation

---

## 1. Executive Summary

**FinTracker** is an enterprise-grade, full-stack personal finance management system designed for tracking transactions, analyzing spending behaviors, setting monthly category budgets, and generating financial reports. 

Built with **Java 21**, **Spring Boot 3.3**, **PostgreSQL 16**, **React 18**, **Vite 5**, and **Tailwind CSS 3.4**, FinTracker follows clean architecture principles, modern security standards (JWT access + refresh token rotation), and reactive UI patterns.

---

## 2. System Architecture

### 2.1 High-Level Architecture Diagram

```
 +-----------------------------------------------------------------------+
 |                            User Browser                               |
 |      (React 18 + Vite + Tailwind CSS + Recharts + TanStack Query)     |
 +-----------------------------------+-----------------------------------+
                                     |
                                     | HTTPS / REST (JSON)
                                     v
 +-----------------------------------+-----------------------------------+
 |                         Nginx Reverse Proxy                           |
 |               (Port 3000 -> Single Page Application)                  |
 +-----------------------------------+-----------------------------------+
                                     |
                                     | Proxy to /api/v1/*
                                     v
 +-----------------------------------+-----------------------------------+
 |                   Spring Boot 3.3 API Server                          |
 |                           (Port 8080)                                 |
 |                                                                       |
 |  [MdcFilter] -> [JwtAuthFilter] -> [SecurityFilterChain]             |
 |        |                                                              |
 |        +---> [Controllers] -> [Service Layer] -> [Spring Data JPA]    |
 +-------------------+-----------------------------------+---------------+
                     |                                   |
                     v                                   v
 +-------------------+---------------+   +---------------+---------------+
 |           PostgreSQL 16           |   |       SMTP Email Server       |
 |    (Users, Txns, Budgets, etc.)   |   |   (Verification & Reset Mail) |
 +-----------------------------------+   +-------------------------------+
```

---

## 3. Backend Specification (`fintracker-api`)

### 3.1 Technology Stack
* **Language**: Java 21 LTS (Records, Pattern Matching, Sealed Classes)
* **Framework**: Spring Boot 3.3.2
* **Security**: Spring Security 6.3 + JJWT (`io.jsonwebtoken` 0.12.6)
* **Database**: PostgreSQL 16 (Development fallback: H2 in-memory DB)
* **ORM**: Spring Data JPA / Hibernate 6.5
* **Documentation**: Springdoc OpenAPI 2.6 (`/swagger-ui.html`)
* **Utilities**: Lombok 1.18.36, MapStruct 1.5.5, Apache Commons CSV 1.11

---

### 3.2 Database Schema & ER Diagram

```
 +----------------------+       1:N       +--------------------------+
 |        USERS         | <-------------> |       TRANSACTIONS       |
 +----------------------+                 +--------------------------+
 | id (PK, Sequence)    |                 | id (PK, Sequence)        |
 | user_id (UUID, UK)   |                 | transaction_id (UUID, UK)|
 | first_name           |                 | user_id (FK -> USERS)    |
 | last_name            |                 | category_id (FK -> CATS) |
 | email (UK)           |                 | type (INCOME/EXPENSE)    |
 | encrypted_password   |                 | amount (DECIMAL 15,2)    |
 | email_verif_status   |                 | date (DATE)              |
 | created_at, updated  |                 | description, notes       |
 +----------+-----------+                 | deleted (BOOLEAN)        |
            |                             +--------------------------+
            | 1:N
            +---------------------------> +--------------------------+
            |                             |        CATEGORIES        |
            |                             +--------------------------+
            |                             | id (PK, Sequence)        |
            |                             | category_id (UUID, UK)   |
            |                             | name, color, icon        |
            |                             | is_default (BOOLEAN)     |
            |                             +--------------------------+
            | 1:N
            +---------------------------> +--------------------------+
                                          |         BUDGETS          |
                                          +--------------------------+
                                          | id (PK, Sequence)        |
                                          | budget_id (UUID, UK)     |
                                          | limit_amount (DECIMAL)   |
                                          | month, year              |
                                          +--------------------------+
```

---

### 3.3 Security & Authentication Architecture

1. **Stateless JWT Flow**:
   * **Access Token**: Short-lived (15 minutes). Signed with HMAC-SHA384/512.
   * **Refresh Token**: Long-lived (7 days). Stored in `refresh_tokens` database table to enable session revocation and token rotation.
2. **Password Hashing**: BCrypt with strength factor 12.
3. **MDC Tracing**: Every request is assigned a 8-character `X-Request-ID` logged across all Spring components.

---

### 3.4 API Endpoints Reference

#### Authentication (`/api/v1/auth`)
| Method | Path | Description | Auth |
|---|---|---|---|
| `POST` | `/register` | Register new user account | Public |
| `POST` | `/login` | Authenticate & get Access/Refresh tokens | Public |
| `POST` | `/refresh` | Rotate access token via refresh token | Public |
| `GET`  | `/email-verification` | Verify email address token | Public |
| `POST` | `/forgot-password` | Send password reset email | Public |
| `POST` | `/reset-password` | Reset password using token | Public |
| `GET`  | `/me` | Get current user profile | Bearer |
| `POST` | `/logout` | Revoke session refresh tokens | Bearer |

#### Transactions (`/api/v1/transactions`)
| Method | Path | Description | Auth |
|---|---|---|---|
| `POST` | `/` | Create transaction (INCOME/EXPENSE/TRANSFER) | Bearer |
| `GET`  | `/` | Get paginated transactions list | Bearer |
| `GET`  | `/{transactionId}` | Get single transaction details | Bearer |
| `PUT`  | `/{transactionId}` | Update transaction | Bearer |
| `DELETE`| `/{transactionId}`| Soft-delete transaction | Bearer |

#### Dashboard & Analytics (`/api/v1/dashboard`)
| Method | Path | Description | Auth |
|---|---|---|---|
| `GET`  | `/summary` | Get aggregated totals, trends & breakdowns | Bearer |

#### Categories & Budgets
| Method | Path | Description | Auth |
|---|---|---|---|
| `GET`  | `/api/v1/categories/defaults` | Get 15 auto-seeded default categories | Public |
| `GET`  | `/api/v1/categories` | Get user custom + default categories | Bearer |
| `GET`  | `/api/v1/budgets` | Get current month category budgets | Bearer |
| `POST` | `/api/v1/budgets` | Set monthly category limit | Bearer |

#### Reports (`/api/v1/reports`)
| Method | Path | Description | Auth |
|---|---|---|---|
| `GET`  | `/export/csv` | Stream CSV report for date range | Bearer |

---

## 4. Frontend Specification (`fintracker-client`)

### 4.1 Technology Stack
* **Core**: React 18, Vite 5
* **Styling**: Tailwind CSS 3.4, CSS Variables, Lucide Icons, Framer Motion
* **State & Fetching**: TanStack Query (React Query v5), Axios
* **Form Validation**: React Hook Form, Zod
* **Charts**: Recharts 2.12

---

### 4.2 UI Design System & Theme
* **Color Tokens**:
  * Background: Slate Dark (`#0f172a`, `#1e293b`)
  * Primary Accent: Electric Indigo (`#6366f1` $\rightarrow$ `#8b5cf6`)
  * Income Accent: Emerald (`#10b981`)
  * Expense Accent: Rose (`#f43f5e`)
  * Savings Accent: Amber (`#f59e0b`)
* **Design Features**: Glassmorphism cards (`backdrop-blur`), smooth spring animations, skeleton loading placeholders, responsive sidebar drawer.

---

## 5. Deployment & Containerization

### 5.1 Docker Compose Deployment
FinTracker includes a multi-service `docker-compose.yml`:

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:16-alpine
    container_name: fintracker-postgres
    ports: ["5432:5432"]

  api:
    build: ./fintracker-api
    container_name: fintracker-api
    ports: ["8080:8080"]

  client:
    build: ./fintracker-client
    container_name: fintracker-client
    ports: ["3000:80"]
```

Run with:
```bash
docker-compose up --build
```

---

## 6. License & Ownership
* **Application Name**: FinTracker
* **Author**: Krishna Pandey
* **License**: MIT License
