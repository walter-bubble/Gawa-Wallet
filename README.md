# Gawa Wallet API

Gawa  is an automated income-splitting smart wallet backend built with **Java 25**, **Spring Boot**, and **PostgreSQL**. When money is deposited via **M-Pesa** or **PayPal**, the core waterfall engine automatically divides the funds across prioritized expense buckets (**Rent**, **Transport**, **Groceries**, **Fees**, **Savings**) using double-entry bookkeeping, pessimistic row locking, and idempotency guards.

---

## Key Features & Engineering Highlights

* **Priority-Waterfall Splitting Engine:** Automatically routes incoming deposits into active expense buckets ordered by priority (`1, 2, 3...`), supporting both `FIXED_AMOUNT` targets (e.g., KES 4,000 Rent) and `PERCENTAGE` allocations (e.g., 10% Savings), while moving leftover surplus to `unallocated_balance`.
* **Double-Entry Audit Ledger:** Every deposit, bucket split, withdrawal, and failed-payout reversal writes balanced, immutable rows to `ledger_entries` using `NUMERIC(19, 2)` and `BigDecimal` (`RoundingMode.HALF_EVEN`).
* **Concurrency & Double-Spend Protection:** Uses PostgreSQL `PESSIMISTIC_WRITE` row locks (`SELECT ... FOR UPDATE`) on wallets during deposits and withdrawals so simultaneous transactions never corrupt balances.
* **Two-Phase Payouts with Compensating Reversals:** Decouples database ledger deductions (`TransactionTemplate`) from external `PaymentKit` network calls so row locks are never held during third-party HTTP requests; automatically executes a compensating `REVERSAL` credit if a payout fails.
* **Webhook Idempotency:** Enforces unique external transaction references (`external_ref`) on `deposit_transactions` so duplicate M-Pesa Daraja or PayPal callbacks never credit a wallet twice.
* **Live USD/KES FX Conversion:** Integrates real-time USD-to-KES exchange rate caching with automatic scheduled refreshes and fallback protection for PayPal deposits and payouts.
* **Domain-Based RBAC:** Resolves `USER` vs. `ADMIN` roles dynamically from email domains during registration and secures endpoints via JWT authentication (`security-starter`).

---

## Tech Stack

* **Language & Runtime:** Java 25 (Oracle JDK 25)
* **Framework:** Spring Boot (Spring Web, Spring Data JPA, Spring Security, Jakarta Validation)
* **Database & Migrations:** PostgreSQL, Flyway (`V1__init.sql`)
* **Custom Modular Toolkits:**
  * `security-starter`: Auto-configured JWT authentication, BCrypt password hashing, and standardized `ApiResponse` wrappers.
  * `PaymentKit`: Unified M-Pesa (STK Push / B2C) and PayPal payment execution.
* **Build Tool:** Apache Maven 3.9+

---

## Project Structure

* `config/` — Externalized `@ConfigurationProperties` for email domains and currency settings
* `controller/` — Thin REST controllers (`RegistrationController`, `WalletController`, `BucketController`, `DepositController`, `AdminController`)
* `dto/request/` — Java `record` DTOs with Jakarta Bean Validation
* `dto/response/` — Proxy-safe response `record` DTOs
* `enums/` — Domain enums (`BucketCategory`, `AllocationMode`, `ResetPolicy`, `PaymentSource`, `Role`, `LedgerEntryType`)
* `model/` — JPA Entities mapped to Flyway schema (`AppUser`, `Wallet`, `ExpenseBucket`, `DepositTransaction`, `LedgerEntry`)
* `repository/` — Spring Data JPA repositories with pessimistic lock and aggregation queries
* `security/` — `UserDetailsService` and `AuthenticatedUserProvider`
* `service/` — Core business logic (`WaterfallSplittingService`, `BucketWithdrawalService`, `BucketManagementService`, `ExchangeRateService`, `AdminService`)

---

## API Endpoints Overview

### Authentication & Onboarding

| **Method** | **Endpoint** | **Access** | **Description** |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Public | Register a new account (assigns `USER` or `ADMIN` by email domain and provisions wallet). |
| `POST` | `/api/auth/login` | Public | Authenticate and receive a JWT access token (`security-starter`). |

### Wallet & Expense Buckets (`ROLE_USER`)

| **Method** | **Endpoint** | **Access** | **Description** |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/wallet` | `USER` | Get master balance, unallocated balance, and all active expense buckets. |
| `GET` | `/api/v1/wallet/ledger` | `USER` | Get paginated double-entry audit trail for the user's wallet. |
| `POST` | `/api/v1/buckets` | `USER` | Create a new bucket (`RENT`, `TRANSPORT`, `GROCERIES`, `FEES`, `SAVINGS`, etc.). |
| `PATCH` | `/api/v1/buckets/{bucketId}` | `USER` | Update bucket target amount, priority order, allocation mode, or lock status. |
| `POST` | `/api/v1/buckets/withdraw` | `USER` | Withdraw funds from an unlocked bucket to M-Pesa or PayPal. |

### Deposits & Platform Administration

| **Method** | **Endpoint** | **Access** | **Description** |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/deposits/process` | Authenticated / Webhook | Process an M-Pesa or PayPal deposit and auto-split across buckets. |
| `GET` | `/api/v1/admin/overview` | `ADMIN` | View total users, active wallets, pooled liquidity (KES), and processed deposits. |
| `GET` | `/api/v1/admin/wallets/active` | `ADMIN` | List all active user wallets (paginated). |
| `GET` | `/api/v1/admin/ledger` | `ADMIN` | View global platform ledger entries (paginated). |
| `GET` | `/api/v1/admin/users` | `ADMIN` | List all registered accounts (paginated). |
| `PATCH` | `/api/v1/admin/users/{userId}/status` | `ADMIN` | Activate or suspend a user account. |

---

## Local Setup & Installation

### 1. Prerequisites
* **JDK 25** installed and configured on `PATH`
* **PostgreSQL 15+** running locally
* **Maven 3.9+** (or use the included `./mvnw` wrapper)
* Local Maven artifacts installed for `security-starter` and `PaymentKit`

### 2. Create the PostgreSQL Database
```sql
CREATE DATABASE gawa_db;
```

### 3. Configure Environment Variables
Create `src/main/resources/application-local.properties` (ignored by Git) or set environment variables:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/gawa_db
spring.datasource.username=postgres
spring.datasource.password=your_postgres_password

# Standard Base64-encoded 256-bit JWT secret
toolkit.security.jwt.secret=Z2F3YV93YWxsZXRfc2VjdXJlX2p3dF9zZWNyZXRfa2V5XzIwMjZfdjE=

# Domain-based RBAC & FX settings
gawa.security.domains.admin-domain=@gawa.co.ke
app.currency.fallback-usd-to-kes-rate=129.00
```

### 4. Run the Application
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```
Flyway will automatically apply `V1__init.sql` on startup and validate all JPA entity mappings.

---

## Example: Automated Waterfall Split

**Setup:**
1. **Rent** — Priority `1`, Fixed `KES 4,000.00`, Target `KES 4,000.00`
2. **Transport** — Priority `2`, Fixed `KES 300.00`, Target `KES 300.00`
3. **Savings** — Priority `3`, Percentage `10%`, No cap

**Deposit:** `KES 5,000.00` via `MPESA` (`externalRef: QKH892J10L`)

**Resulting Split:**
* **Rent:** `+KES 4,000.00` *(Target met)*
* **Transport:** `+KES 300.00` *(Target met)*
* **Savings:** `+KES 500.00` *(10% of 5,000)*
* **Unallocated Balance:** `+KES 200.00` *(Remaining surplus)*

---

## Roadmap

* Automated month-end savings sweep scheduler (`@Scheduled`) for `MONTHLY_SWEEP` buckets
* Direct `PaymentKit` M-Pesa Daraja C2B/STK Push & PayPal webhook signature verification
* JUnit 5 + Testcontainers concurrency and idempotency test suite
* React + Vite frontend dashboard

---

## License

This project is licensed under the MIT License.
